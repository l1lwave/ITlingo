package com.itlingo.content;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

@Entity
@Table(name = "questions")
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "topic_id", nullable = false)
    private Topic topic;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String prompt;

    @Column(name = "prompt_ru", columnDefinition = "TEXT")
    private String promptRu;

    @Column(name = "correct_index", nullable = false)
    private int correctIndex;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "explanation_ru", columnDefinition = "TEXT")
    private String explanationRu;

    // Same table, join column and order column as the former List<String> mapping, so existing rows
    // (question_id, position, option_text) stay valid; option_text_ru is added as a nullable column.
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "question_options", joinColumns = @JoinColumn(name = "question_id"))
    @OrderColumn(name = "position")
    private List<QuestionOption> options = new ArrayList<>();

    // ADR 0007. All three columns are nullable so rows created before them stay valid with ddl-auto update;
    // a null type means CHOICE (see getType()). The enums are stored as plain VARCHAR: by default Hibernate 6
    // creates a native MySQL ENUM column, which ddl-auto update never alters, so adding a type later would
    // make inserts fail.
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "type", length = 16)
    private QuestionType type;

    /** TRANSLATE and WORD_BANK only. */
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "direction", length = 8)
    private TranslationDirection direction;

    /** LISTEN and TRANSCRIBE only: the English passage the client reads aloud. */
    @Column(name = "audio_text", columnDefinition = "TEXT")
    private String audioText;

    // TRANSLATE, WORD_BANK and TRANSCRIBE: accepted answers in a separate table. Lazy because only grading
    // needs them;
    // they must never be sent to clients.
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "question_answers", joinColumns = @JoinColumn(name = "question_id"))
    @OrderColumn(name = "position")
    @Column(name = "text", nullable = false, length = MAX_ANSWER_LENGTH)
    private List<String> acceptedAnswers = new ArrayList<>();

    // ADR 0008, WORD_BANK only: the tiles in stored order, first the words of the first accepted answer in
    // sentence order, then the decoys (correct = false). A separate table (not a delimited text column) so
    // tiles may contain any character and the decoy flag stays a typed column; ddl-auto update creates it.
    // Lazy: only WORD_BANK views read it, and the getter does not touch it for other types.
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "question_bank_words", joinColumns = @JoinColumn(name = "question_id"))
    @OrderColumn(name = "position")
    private List<BankWord> bankWords = new ArrayList<>();

    // ADR 0008, MATCH only: the pairs in stored order. The pairing is the answer and never leaves the server.
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "question_pairs", joinColumns = @JoinColumn(name = "question_id"))
    @OrderColumn(name = "position")
    private List<QuestionPair> pairs = new ArrayList<>();

    // ADR 0008: secret seed of the WORD_BANK / MATCH shuffle (see ExerciseShuffle), set by the seeder from
    // SecureRandom on insert. Nullable so rows created before it stay valid with ddl-auto update. It is a
    // server secret: no getter is public, no view or response carries it, and it is never logged.
    @Column(name = "shuffle_seed")
    private Long shuffleSeed;

    /** Maximum length of an accepted answer and of a learner's text answer. */
    public static final int MAX_ANSWER_LENGTH = 500;

    /** Maximum number of accepted answers of a TRANSLATE, WORD_BANK or TRANSCRIBE question. */
    static final int MAX_ACCEPTED_ANSWERS = 5;

    /** Number of decoy tiles of a WORD_BANK question (ADR 0008). */
    static final int MIN_DECOYS = 1;
    static final int MAX_DECOYS = 2;

    /** Maximum number of correct tiles of a WORD_BANK question. */
    static final int MAX_BANK_WORDS = 20;

    /** Number of pairs of a MATCH question; an answer request is limited to the same maximum. */
    static final int MIN_PAIRS = 2;
    public static final int MAX_PAIRS = 10;

    /** Punctuation at the start or end of a tile, except apostrophes (see {@link #tiles}). */
    private static final Pattern EDGE_PUNCTUATION = Pattern.compile("^[\\p{P}&&[^'’]]+|[\\p{P}&&[^'’]]+$");

    private static final Pattern SPACES = Pattern.compile("\\s+");

    protected Question() {
    }

    public Question(Topic topic, String prompt, int correctIndex, String explanation, List<String> options) {
        this(topic, prompt, null, correctIndex, explanation, null,
                options.stream().map(text -> new QuestionOption(text, null)).toList());
    }

    public Question(Topic topic, String prompt, String promptRu, int correctIndex,
                    String explanation, String explanationRu, List<QuestionOption> options) {
        this.topic = topic;
        this.prompt = prompt;
        this.promptRu = promptRu;
        this.correctIndex = correctIndex;
        this.explanation = explanation;
        this.explanationRu = explanationRu;
        this.options = new ArrayList<>(options);
        this.type = QuestionType.CHOICE;
    }

    /**
     * A LISTEN question: a choice question about {@code audioText} (ADR 0007).
     *
     * @throws IllegalArgumentException when audioText is blank or the correct index is outside the options
     */
    static Question listen(Topic topic, String prompt, String promptRu, String audioText, int correctIndex,
                           String explanation, String explanationRu, List<QuestionOption> options) {
        if (audioText == null || audioText.isBlank()) {
            throw new IllegalArgumentException("A LISTEN question needs an audio text");
        }
        if (correctIndex < 0 || correctIndex >= options.size()) {
            throw new IllegalArgumentException("Correct index is outside the options");
        }
        Question q = new Question(topic, prompt, promptRu, correctIndex, explanation, explanationRu, options);
        q.type = QuestionType.LISTEN;
        q.audioText = audioText;
        return q;
    }

    /**
     * A TRANSLATE question (ADR 0007): {@code prompt} is the source sentence, there are no options and the
     * correct index is -1.
     *
     * @throws IllegalArgumentException when the direction is missing or there are not 1 to 5 non-blank
     *                                  accepted answers of at most {@link #MAX_ANSWER_LENGTH} characters
     */
    static Question translate(Topic topic, String prompt, String promptRu, TranslationDirection direction,
                              String explanation, String explanationRu, List<String> acceptedAnswers) {
        if (direction == null) {
            throw new IllegalArgumentException("A TRANSLATE question needs a direction");
        }
        validateAcceptedAnswers("TRANSLATE", acceptedAnswers);
        Question q = new Question(topic, prompt, promptRu, -1, explanation, explanationRu, List.of());
        q.type = QuestionType.TRANSLATE;
        q.direction = direction;
        q.acceptedAnswers = new ArrayList<>(acceptedAnswers);
        return q;
    }

    /**
     * A WORD_BANK question (ADR 0008): {@code prompt} is the source sentence, the learner builds the
     * translation from tiles. The correct tiles are the words of the first accepted answer ({@link #tiles}),
     * followed by the decoys. There are no options and the correct index is -1.
     *
     * @throws IllegalArgumentException when the direction is missing, the accepted answers are invalid (as for
     *                                  TRANSLATE), the first answer has more than {@link #MAX_BANK_WORDS}
     *                                  tiles, or there are not 1 to 2 single-word decoys that differ from
     *                                  every correct tile
     */
    static Question wordBank(Topic topic, String prompt, TranslationDirection direction, String explanation,
                             String explanationRu, List<String> acceptedAnswers, List<String> decoys) {
        if (direction == null) {
            throw new IllegalArgumentException("A WORD_BANK question needs a direction");
        }
        validateAcceptedAnswers("WORD_BANK", acceptedAnswers);
        List<String> correct = tiles(acceptedAnswers.get(0));
        if (correct.isEmpty() || correct.size() > MAX_BANK_WORDS) {
            throw new IllegalArgumentException("A WORD_BANK answer needs 1 to " + MAX_BANK_WORDS + " words");
        }
        if (decoys.size() < MIN_DECOYS || decoys.size() > MAX_DECOYS) {
            throw new IllegalArgumentException("A WORD_BANK question needs " + MIN_DECOYS + " to " + MAX_DECOYS
                    + " decoys");
        }
        Set<String> correctNormalized = new HashSet<>();
        for (String word : correct) {
            if (word.length() > BankWord.MAX_LENGTH) {
                throw new IllegalArgumentException("A tile must be at most " + BankWord.MAX_LENGTH + " characters");
            }
            correctNormalized.add(AnswerGrader.normalize(word));
        }
        for (String decoy : decoys) {
            if (decoy == null || decoy.isBlank() || decoy.length() > BankWord.MAX_LENGTH
                    || SPACES.matcher(decoy.strip()).find()) {
                throw new IllegalArgumentException("A decoy must be one non-blank word of at most "
                        + BankWord.MAX_LENGTH + " characters");
            }
            if (correctNormalized.contains(AnswerGrader.normalize(decoy))) {
                throw new IllegalArgumentException("A decoy must differ from every correct word: " + decoy);
            }
        }
        Question q = new Question(topic, prompt, null, -1, explanation, explanationRu, List.of());
        q.type = QuestionType.WORD_BANK;
        q.direction = direction;
        q.acceptedAnswers = new ArrayList<>(acceptedAnswers);
        List<BankWord> bank = new ArrayList<>();
        correct.forEach(word -> bank.add(new BankWord(word, true)));
        decoys.forEach(decoy -> bank.add(new BankWord(decoy.strip(), false)));
        q.bankWords = bank;
        return q;
    }

    /**
     * A TRANSCRIBE question (ADR 0008): the client reads {@code audioText} aloud and the learner types it.
     * {@code acceptedAnswers} are the transcripts that count as correct (normally {@code audioText} itself
     * first, then spelling variants). There are no options and the correct index is -1.
     *
     * @throws IllegalArgumentException when audioText is blank or the accepted answers are invalid (as for
     *                                  TRANSLATE)
     */
    static Question transcribe(Topic topic, String prompt, String promptRu, String audioText, String explanation,
                               String explanationRu, List<String> acceptedAnswers) {
        if (audioText == null || audioText.isBlank()) {
            throw new IllegalArgumentException("A TRANSCRIBE question needs an audio text");
        }
        validateAcceptedAnswers("TRANSCRIBE", acceptedAnswers);
        Question q = new Question(topic, prompt, promptRu, -1, explanation, explanationRu, List.of());
        q.type = QuestionType.TRANSCRIBE;
        q.audioText = audioText;
        q.acceptedAnswers = new ArrayList<>(acceptedAnswers);
        return q;
    }

    /**
     * A MATCH question (ADR 0008). There are no options and the correct index is -1.
     *
     * @throws IllegalArgumentException when there are not {@link #MIN_PAIRS} to {@link #MAX_PAIRS} pairs, a
     *                                  side is blank or longer than {@link QuestionPair#MAX_LENGTH}, or two
     *                                  left (or two right) texts are equal, which would make the answer
     *                                  ambiguous
     */
    static Question match(Topic topic, String prompt, String promptRu, String explanation, String explanationRu,
                          List<QuestionPair> pairs) {
        if (pairs.size() < MIN_PAIRS || pairs.size() > MAX_PAIRS) {
            throw new IllegalArgumentException("A MATCH question needs " + MIN_PAIRS + " to " + MAX_PAIRS
                    + " pairs");
        }
        Set<String> lefts = new HashSet<>();
        Set<String> rights = new HashSet<>();
        for (QuestionPair pair : pairs) {
            if (!isValidSide(pair.getLeft()) || !isValidSide(pair.getRight())) {
                throw new IllegalArgumentException("Pair texts must be non-blank and at most "
                        + QuestionPair.MAX_LENGTH + " characters");
            }
            if (!lefts.add(pair.getLeft()) || !rights.add(pair.getRight())) {
                throw new IllegalArgumentException("Left texts and right texts of a MATCH question must be unique");
            }
        }
        Question q = new Question(topic, prompt, promptRu, -1, explanation, explanationRu, List.of());
        q.type = QuestionType.MATCH;
        q.pairs = new ArrayList<>(pairs);
        return q;
    }

    private static boolean isValidSide(String text) {
        return text != null && !text.isBlank() && text.length() <= QuestionPair.MAX_LENGTH;
    }

    private static void validateAcceptedAnswers(String typeName, List<String> acceptedAnswers) {
        if (acceptedAnswers.isEmpty() || acceptedAnswers.size() > MAX_ACCEPTED_ANSWERS) {
            throw new IllegalArgumentException("A " + typeName + " question needs 1 to " + MAX_ACCEPTED_ANSWERS
                    + " accepted answers");
        }
        for (String answer : acceptedAnswers) {
            if (answer == null || answer.isBlank() || answer.length() > MAX_ANSWER_LENGTH) {
                throw new IllegalArgumentException("Accepted answers must be non-blank and at most "
                        + MAX_ANSWER_LENGTH + " characters");
            }
        }
    }

    /**
     * Splits a sentence into word tiles: on whitespace, with punctuation removed from the start and end of
     * each word (apostrophes are kept, so "don't" stays one tile; inner punctuation such as "Node.js" stays).
     * Empty pieces are dropped. The grader ignores punctuation, so tiles joined with spaces still match.
     */
    static List<String> tiles(String sentence) {
        List<String> result = new ArrayList<>();
        for (String piece : SPACES.split(sentence.strip())) {
            String tile = EDGE_PUNCTUATION.matcher(piece).replaceAll("");
            if (!tile.isEmpty()) {
                result.add(tile);
            }
        }
        return result;
    }

    public Long getId() { return id; }
    /** Lazy: use inside a transaction. */
    public Topic getTopic() { return topic; }
    public String getPrompt() { return prompt; }
    public String getPromptRu() { return promptRu; }
    public int getCorrectIndex() { return correctIndex; }
    public String getExplanation() { return explanation; }
    public String getExplanationRu() { return explanationRu; }
    public List<QuestionOption> getOptions() { return Collections.unmodifiableList(options); }
    /** Never null: rows from before ADR 0007 have a null column and are CHOICE questions. */
    public QuestionType getType() { return type == null ? QuestionType.CHOICE : type; }
    /** Null unless the type is TRANSLATE or WORD_BANK. */
    public TranslationDirection getDirection() {
        QuestionType t = getType();
        return t == QuestionType.TRANSLATE || t == QuestionType.WORD_BANK ? direction : null;
    }
    /** Null unless the type is LISTEN or TRANSCRIBE. */
    public String getAudioText() {
        QuestionType t = getType();
        return t == QuestionType.LISTEN || t == QuestionType.TRANSCRIBE ? audioText : null;
    }
    /** Lazy: use inside a transaction. Contains the correct answers, so it must never be sent to clients. */
    public List<String> getAcceptedAnswers() { return Collections.unmodifiableList(acceptedAnswers); }
    /**
     * Lazy: use inside a transaction. Empty (without loading) unless the type is WORD_BANK. Contains the
     * decoy flags and the sentence order, so it must never be sent to clients as is.
     */
    public List<BankWord> getBankWords() {
        return getType() == QuestionType.WORD_BANK ? Collections.unmodifiableList(bankWords) : List.of();
    }
    /**
     * Lazy: use inside a transaction. Empty (without loading) unless the type is MATCH. Contains the pairing,
     * so it must never be sent to clients as is.
     */
    public List<QuestionPair> getPairs() {
        return getType() == QuestionType.MATCH ? Collections.unmodifiableList(pairs) : List.of();
    }

    /**
     * Sets the shuffle seed if none is set yet (an existing seed is never changed, or clients' answers to the
     * shown order would be graded against another order).
     */
    void assignShuffleSeedIfMissing(long seed) {
        if (shuffleSeed == null) {
            shuffleSeed = seed;
        }
    }

    /** Package-private: the seed must never leave the content module. Null for older rows and other types. */
    Long getShuffleSeed() { return shuffleSeed; }

    /** The seed for {@link ExerciseShuffle}; 0 when missing, so a row without a seed still works. */
    long shuffleSeedOrZero() { return shuffleSeed == null ? 0 : shuffleSeed; }

    public String prompt(Lang lang) {
        return lang.pick(prompt, promptRu);
    }

    public String explanation(Lang lang) {
        return lang.pick(explanation, explanationRu);
    }

    /** Option texts in their stored order (the order defines the correct index in every language). */
    public List<String> optionTexts(Lang lang) {
        return options.stream().map(o -> o.text(lang)).toList();
    }

    /**
     * Sets the Russian fields that are still null; existing values and English text are never changed.
     * {@code optionTextsRu} must have the same size as the options; null entries are skipped.
     *
     * @return the number of fields that were filled
     */
    int fillMissingRussian(String newPromptRu, String newExplanationRu, List<String> optionTextsRu) {
        if (optionTextsRu.size() != options.size()) {
            throw new IllegalArgumentException("Option count mismatch");
        }
        int filled = 0;
        if (promptRu == null && newPromptRu != null) {
            promptRu = newPromptRu;
            filled++;
        }
        if (explanationRu == null && newExplanationRu != null) {
            explanationRu = newExplanationRu;
            filled++;
        }
        for (int i = 0; i < options.size(); i++) {
            QuestionOption current = options.get(i);
            String ru = optionTextsRu.get(i);
            if (current.getTextRu() == null && ru != null) {
                // Embeddables are value objects: replace the element so Hibernate sees the change.
                options.set(i, new QuestionOption(current.getText(), ru));
                filled++;
            }
        }
        return filled;
    }
}

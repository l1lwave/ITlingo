package com.itlingo.content;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Public API of the content module. Other modules use this service
 * instead of the content repositories directly. Every text is returned in the requested
 * {@link Lang}, falling back to English per field (see {@link Lang#pick}).
 */
@Service
public class ContentService {

    /**
     * The one order used by every topic listing: position ascending (nulls last), then English title.
     * Sorting in memory is fine: there are only a few dozen topics.
     */
    static final Comparator<Topic> LEARNING_ORDER = Comparator
            .comparing(Topic::getPosition, Comparator.nullsLast(Comparator.<Integer>naturalOrder()))
            .thenComparing(Topic::getTitle);

    /** Order of the cards of a course: position ascending (nulls last), then slug. */
    static final Comparator<Flashcard> CARD_ORDER = Comparator
            .comparing(Flashcard::getPosition, Comparator.nullsLast(Comparator.<Integer>naturalOrder()))
            .thenComparing(Flashcard::getSlug);

    private final CourseRepository courses;
    private final TopicRepository topics;
    private final QuestionRepository questions;
    private final FlashcardRepository flashcards;

    public ContentService(CourseRepository courses, TopicRepository topics, QuestionRepository questions,
                          FlashcardRepository flashcards) {
        this.courses = courses;
        this.topics = topics;
        this.questions = questions;
        this.flashcards = flashcards;
    }

    /** All courses in their display order (position). */
    @Transactional(readOnly = true)
    public List<CourseView> listCourses(Lang lang) {
        return courses.findAllByOrderByPositionAsc().stream()
                .map(c -> new CourseView(c.getSlug(), c.title(lang), c.getKind()))
                .toList();
    }

    /** All topics of every course in {@link #LEARNING_ORDER} (the path without a course filter). */
    @Transactional(readOnly = true)
    public List<TopicView> listTopics(Lang lang) {
        return toViews(allTopicsInOrder(), lang);
    }

    /**
     * Topics shown on the path of one course (ADR 0005): the course's own topics in {@link #LEARNING_ORDER},
     * then, for a PROGRAMMING course only, the shared topics (no course) in the same order.
     *
     * @return empty when no course has this slug
     */
    @Transactional(readOnly = true)
    public Optional<List<TopicView>> listTopics(Lang lang, String courseSlug) {
        return courseTopics(courseSlug).map(list -> toViews(list, lang));
    }

    /** The topics of a course's path (see {@link #listTopics(Lang, String)}); empty for an unknown course. */
    private Optional<List<Topic>> courseTopics(String courseSlug) {
        Optional<Course> course = courses.findBySlug(courseSlug);
        if (course.isEmpty()) {
            return Optional.empty();
        }
        List<Topic> shown = new ArrayList<>(sorted(topics.findByCourseSlug(courseSlug)));
        if (course.get().getKind() == CourseKind.PROGRAMMING) {
            shown.addAll(sorted(topics.findByCourseIsNull()));
        }
        return Optional.of(shown);
    }

    /**
     * Ids of the questions in a scope: the topics of a course's path (the same set as
     * {@link #listTopics(Lang, String)}), or every question when {@code courseSlug} is null.
     *
     * @return empty when no course has this slug
     */
    @Transactional(readOnly = true)
    public Optional<List<Long>> questionIdsInScope(String courseSlug) {
        if (courseSlug == null) {
            return Optional.of(questions.findAllIds());
        }
        return courseTopics(courseSlug).map(list -> {
            List<String> slugs = list.stream().map(Topic::getSlug).toList();
            return slugs.isEmpty() ? List.of() : questions.findIdsByTopicSlugIn(slugs);
        });
    }

    /**
     * Learner views of the given questions with their topic slug, in the order of {@code ids}. Unknown ids
     * are skipped. Like {@link QuestionView}, the correct answer and the explanation are not included.
     */
    @Transactional(readOnly = true)
    public List<TopicQuestionView> listQuestionsWithTopic(Collection<Long> ids, Lang lang) {
        if (ids.isEmpty()) {
            return List.of();
        }
        Map<Long, Question> byId = questions.findWithTopicByIdIn(ids).stream()
                .collect(Collectors.toMap(Question::getId, Function.identity()));
        return ids.stream()
                .map(byId::get)
                .filter(q -> q != null)
                .map(q -> {
                    Shown shown = Shown.of(q);
                    return new TopicQuestionView(q.getId(), q.prompt(lang), q.optionTexts(lang),
                            q.getTopic().getSlug(), q.getType(), q.getDirection(), q.getAudioText(),
                            shown.bank(), shown.left(), shown.right());
                })
                .toList();
    }

    /**
     * Word cards of a course in {@link #CARD_ORDER}. {@code meaning} is localized with the English fallback;
     * {@code term} and {@code example} stay English (ADR 0006).
     *
     * @return empty when no course has this slug; a present empty list when the course has no cards
     */
    @Transactional(readOnly = true)
    public Optional<List<FlashcardView>> listFlashcards(Lang lang, String courseSlug) {
        if (courses.findBySlug(courseSlug).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(flashcards.findByCourseSlug(courseSlug).stream()
                .sorted(CARD_ORDER)
                .map(c -> new FlashcardView(c.getSlug(), c.getTerm(), c.meaning(lang), c.getExample()))
                .toList());
    }

    private List<Topic> allTopicsInOrder() {
        return sorted(topics.findAll());
    }

    private static List<Topic> sorted(List<Topic> list) {
        return list.stream().sorted(LEARNING_ORDER).toList();
    }

    private static List<TopicView> toViews(List<Topic> list, Lang lang) {
        return list.stream()
                .map(t -> new TopicView(t.getSlug(), t.title(lang), t.description(lang)))
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<List<QuestionView>> listQuestions(String slug, Lang lang) {
        if (topics.findBySlug(slug).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(questions.findByTopicSlugOrderByIdAsc(slug).stream()
                .map(q -> {
                    Shown shown = Shown.of(q);
                    return new QuestionView(q.getId(), q.prompt(lang), q.optionTexts(lang), q.getType(),
                            q.getDirection(), q.getAudioText(), shown.bank(), shown.left(), shown.right());
                })
                .toList());
    }

    /**
     * Question ids (ascending) of every topic, keyed by topic slug. Topics are in the same order as
     * {@link #listTopics}; a topic without questions maps to an empty list.
     */
    @Transactional(readOnly = true)
    public LinkedHashMap<String, List<Long>> questionIdsByTopic() {
        // One query for all topics: a query per topic would also load every question with its options.
        Map<String, List<Long>> idsBySlug = questions.findAllTopicQuestionIds().stream()
                .collect(Collectors.groupingBy(TopicQuestionId::topicSlug,
                        Collectors.mapping(TopicQuestionId::questionId, Collectors.toList())));
        LinkedHashMap<String, List<Long>> result = new LinkedHashMap<>();
        for (Topic topic : allTopicsInOrder()) {
            result.put(topic.getSlug(), idsBySlug.getOrDefault(topic.getSlug(), List.of()));
        }
        return result;
    }

    /**
     * Answer key for grading. Contains the correct answer, so it must never be sent to clients. For the text
     * types (TRANSLATE, WORD_BANK, TRANSCRIBE) the correct index is -1 and the option count 0; use
     * {@link #gradeText} instead. For MATCH the correct index is -1 and {@code pairCount} is the number of
     * pairs; use {@link #gradePairs}.
     */
    @Transactional(readOnly = true)
    public Optional<AnswerKey> findAnswerKey(long questionId, Lang lang) {
        return questions.findById(questionId)
                .map(q -> new AnswerKey(q.getCorrectIndex(), q.explanation(lang), q.getOptions().size(),
                        q.getType(), q.getPairs().size()));
    }

    /**
     * Grades a free-text answer to a TRANSLATE, WORD_BANK or TRANSCRIBE question against its accepted answers
     * (ADR 0007, ADR 0008). A WORD_BANK answer is the chosen tiles joined with spaces; it is not checked
     * against the bank, because the grader alone decides (a word outside the bank is simply a wrong word).
     * Grading lives here so that the progress module never sees the accepted answers list; only the closest
     * one is returned (as {@code expected}), which is shown to the learner after answering.
     *
     * @return empty when the question does not exist or is not a text type
     */
    @Transactional(readOnly = true)
    public Optional<TextGrade> gradeText(long questionId, String text) {
        return questions.findById(questionId)
                .filter(q -> q.getType().isTextAnswer())
                .map(q -> {
                    AnswerGrader.Grade grade = AnswerGrader.grade(text, q.getAcceptedAnswers());
                    return new TextGrade(grade.score(), grade.passed(), grade.expected(), grade.articleOnly());
                });
    }

    /**
     * Grades a MATCH answer (ADR 0008). The indexes refer to the shuffled {@code left} and {@code right}
     * lists of the question view; they are mapped back with the same order, rebuilt from the question's
     * stored shuffle seed ({@link ExerciseShuffle}). The answer is correct only when it has one pair per stored pair and every
     * pair is right; {@code score} is the percent of right pairs out of all stored pairs, floored.
     *
     * <p>The caller validates the request (see {@code ProgressService#submitPairAnswer}): indexes in range,
     * no index twice on either side.
     *
     * @return empty when the question does not exist or is not a MATCH question
     * @throws IllegalStateException when an index is out of range (a caller bug, not a client error)
     */
    @Transactional(readOnly = true)
    public Optional<PairGrade> gradePairs(long questionId, List<IndexPair> answer) {
        return questions.findById(questionId)
                .filter(q -> q.getType() == QuestionType.MATCH)
                .map(q -> {
                    int size = q.getPairs().size();
                    int[] left = ExerciseShuffle.leftOrder(q.shuffleSeedOrZero(), size);
                    int[] right = ExerciseShuffle.rightOrder(q.shuffleSeedOrZero(), size);
                    int rightPairs = 0;
                    for (IndexPair pair : answer) {
                        if (pair.left() < 0 || pair.left() >= size || pair.right() < 0 || pair.right() >= size) {
                            throw new IllegalStateException("Pair index out of range; validate before grading");
                        }
                        if (left[pair.left()] == right[pair.right()]) {
                            rightPairs++;
                        }
                    }
                    int score = size == 0 ? 0 : rightPairs * 100 / size;
                    boolean passed = size > 0 && answer.size() == size && rightPairs == size;
                    return new PairGrade(score, passed);
                });
    }

    /**
     * What a view shows of the type-specific lists, already shuffled ({@link ExerciseShuffle}): the bank words
     * of a WORD_BANK question (texts only, no decoy flags), the left and right items of a MATCH question (no
     * pairing). Empty lists for every other type.
     */
    private record Shown(List<String> bank, List<String> left, List<String> right) {

        static Shown of(Question q) {
            long seed = q.shuffleSeedOrZero();
            List<BankWord> bankWords = q.getBankWords();
            List<String> bank = ExerciseShuffle.apply(ExerciseShuffle.bankOrder(seed, bankWords), bankWords).stream()
                    .map(BankWord::getWord)
                    .toList();
            List<QuestionPair> pairs = q.getPairs();
            List<String> left = ExerciseShuffle.apply(ExerciseShuffle.leftOrder(seed, pairs.size()), pairs).stream()
                    .map(QuestionPair::getLeft)
                    .toList();
            List<String> right = ExerciseShuffle.apply(ExerciseShuffle.rightOrder(seed, pairs.size()), pairs).stream()
                    .map(QuestionPair::getRight)
                    .toList();
            return new Shown(bank, left, right);
        }
    }

    /** {@code kind} is serialized as "PROGRAMMING" or "LANGUAGE". */
    public record CourseView(String slug, String title, CourseKind kind) {
    }

    public record TopicView(String slug, String title, String description) {
    }

    /**
     * Question as shown to the learner. The correct answer (index, accepted answers, decoy flags or pairing)
     * is not included. {@code options} is set only for CHOICE and LISTEN; {@code direction} only for
     * TRANSLATE and WORD_BANK; {@code audioText} only for LISTEN and TRANSCRIBE (the client needs it to speak
     * it and must not display it); {@code bank} only for WORD_BANK (correct words and decoys, shuffled);
     * {@code left} and {@code right} only for MATCH (each shuffled independently). Lists that do not apply
     * are empty, never null (ADR 0007, ADR 0008).
     */
    public record QuestionView(long id, String prompt, List<String> options, QuestionType type,
                               TranslationDirection direction, String audioText, List<String> bank,
                               List<String> left, List<String> right) {

        /** A CHOICE question. */
        public QuestionView(long id, String prompt, List<String> options) {
            this(id, prompt, options, QuestionType.CHOICE, null, null);
        }

        /** A CHOICE, TRANSLATE or LISTEN question (no bank, no pairs). */
        public QuestionView(long id, String prompt, List<String> options, QuestionType type,
                            TranslationDirection direction, String audioText) {
            this(id, prompt, options, type, direction, audioText, List.of(), List.of(), List.of());
        }
    }

    /**
     * A question as shown to the learner plus the slug of its topic; the other fields are as in
     * {@link QuestionView}. The correct answer is not included.
     */
    public record TopicQuestionView(long id, String prompt, List<String> options, String topicSlug,
                                    QuestionType type, TranslationDirection direction, String audioText,
                                    List<String> bank, List<String> left, List<String> right) {

        /** A CHOICE question. */
        public TopicQuestionView(long id, String prompt, List<String> options, String topicSlug) {
            this(id, prompt, options, topicSlug, QuestionType.CHOICE, null, null);
        }

        /** A CHOICE, TRANSLATE or LISTEN question (no bank, no pairs). */
        public TopicQuestionView(long id, String prompt, List<String> options, String topicSlug,
                                 QuestionType type, TranslationDirection direction, String audioText) {
            this(id, prompt, options, topicSlug, type, direction, audioText, List.of(), List.of(), List.of());
        }
    }

    public record FlashcardView(String slug, String term, String meaning, String example) {
    }

    /** {@code pairCount} is the number of pairs of a MATCH question and 0 for every other type. */
    public record AnswerKey(int correctIndex, String explanation, int optionCount, QuestionType type,
                            int pairCount) {

        /** Key of a CHOICE question. */
        public AnswerKey(int correctIndex, String explanation, int optionCount) {
            this(correctIndex, explanation, optionCount, QuestionType.CHOICE);
        }

        /** Key of a question that is not MATCH. */
        public AnswerKey(int correctIndex, String explanation, int optionCount, QuestionType type) {
            this(correctIndex, explanation, optionCount, type, 0);
        }
    }

    /** One pair of a MATCH answer: indexes into the shown (shuffled) {@code left} and {@code right} lists. */
    public record IndexPair(int left, int right) {
    }

    /** Result of grading a MATCH answer: percent of right pairs (floored) and whether every pair is right. */
    public record PairGrade(int score, boolean passed) {
    }

    /**
     * Result of grading a text answer: score 0..100, whether it passes (score at least
     * {@link AnswerGrader#PASS_SCORE}), the closest accepted answer (null only for broken data), and
     * whether the answer differs from it only in the articles "a", "an", "the" (for the hint, E4).
     */
    public record TextGrade(int score, boolean passed, String expected, boolean articleOnly) {
    }
}

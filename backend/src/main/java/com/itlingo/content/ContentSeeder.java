package com.itlingo.content;

import com.itlingo.content.StarterContent.StarterCourse;
import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import com.itlingo.content.StarterFlashcards.StarterFlashcard;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Brings any database (empty or not) up to date with the starter content on startup (ADR 0005, point 4).
 * It is an idempotent upsert:
 * <ul>
 *   <li>missing courses (by slug), topics (by slug) and questions (by topic slug + exact English prompt,
 *       plus the audio text for TRANSCRIBE and the pairs for MATCH; see {@link #isSameQuestion}) are inserted, topics with their course, questions with their exercise type and its fields
 *       (ADR 0007), which are never changed afterwards;</li>
 *   <li>existing starter topics without a course are linked to their starter course (an existing link
 *       is never changed);</li>
 *   <li>Russian fields that are still null on starter rows are filled;</li>
 *   <li>the position (learning order) of every starter topic is its index in the starter topic list; it is
 *       set on insert and updated on existing starter topics when it is null or differs (plan O1);</li>
 *   <li>missing flashcards (by slug) are inserted with their course; a missing Russian meaning is filled and
 *       the position (index in {@link StarterFlashcards#CARDS}) is set when null or different (ADR 0006).
 *       The course of an existing card is never changed.</li>
 * </ul>
 * Nothing is deleted, no text is ever overwritten, and rows that are not starter content are never
 * touched. A second run changes nothing.
 */
@Component
public class ContentSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ContentSeeder.class);

    /** Source of the secret shuffle seeds; SecureRandom is thread-safe. */
    private static final SecureRandom SHUFFLE_SEEDS = new SecureRandom();

    private final CourseRepository courses;
    private final TopicRepository topics;
    private final QuestionRepository questions;
    private final FlashcardRepository flashcards;
    private final List<StarterCourse> starterCourses;
    private final List<StarterTopic> starterTopics;
    private final List<StarterFlashcard> starterFlashcards;

    // @Autowired is required: with two constructors Spring cannot choose one on its own and would
    // fall back to a (missing) no-arg constructor. Covered by ContentSeederContextTest.
    @Autowired
    public ContentSeeder(CourseRepository courses, TopicRepository topics, QuestionRepository questions,
                         FlashcardRepository flashcards) {
        this(courses, topics, questions, flashcards, StarterContent.COURSES, StarterContent.TOPICS,
                StarterFlashcards.CARDS);
    }

    /** Lets tests supply their own starter data. */
    ContentSeeder(CourseRepository courses, TopicRepository topics, QuestionRepository questions,
                  FlashcardRepository flashcards, List<StarterCourse> starterCourses,
                  List<StarterTopic> starterTopics, List<StarterFlashcard> starterFlashcards) {
        this.courses = courses;
        this.topics = topics;
        this.questions = questions;
        this.flashcards = flashcards;
        this.starterCourses = starterCourses;
        this.starterTopics = starterTopics;
        this.starterFlashcards = starterFlashcards;
    }

    // One transaction for the whole upsert: either the database gets all of the starter content or,
    // on an error, none of this run's changes (the app then fails to start and the error is visible).
    @Override
    @Transactional
    public void run(String... args) {
        Result r = upsert();
        log.info("Content seeder: inserted {} courses, {} topics, {} questions, {} flashcards; "
                        + "set {} topic course links; filled {} Russian fields; set {} topic positions, "
                        + "{} flashcard positions",
                r.coursesInserted(), r.topicsInserted(), r.questionsInserted(), r.flashcardsInserted(),
                r.linksSet(), r.russianFilled(), r.positionsSet(), r.flashcardPositionsSet());
    }

    /**
     * Counts of what one run changed. {@code positionsSet} counts existing topics whose position was set or
     * corrected; inserted topics get their position on insert and are counted in {@code topicsInserted}.
     * {@code flashcardPositionsSet} is the same for existing flashcards. {@code russianFilled} counts the
     * Russian fields filled on courses, topics, questions and flashcards.
     */
    record Result(int coursesInserted, int topicsInserted, int questionsInserted, int linksSet,
                  int russianFilled, int positionsSet, int flashcardsInserted, int flashcardPositionsSet) {
    }

    /**
     * Managed entities that change are flushed by the surrounding transaction (dirty checking);
     * save() is called anyway for clarity and for the mocks in tests.
     */
    Result upsert() {
        int coursesInserted = 0;
        int topicsInserted = 0;
        int questionsInserted = 0;
        int linksSet = 0;
        int russianFilled = 0;
        int positionsSet = 0;

        Map<String, Course> courseBySlug = new HashMap<>();
        for (int position = 0; position < starterCourses.size(); position++) {
            StarterCourse sc = starterCourses.get(position);
            Course course = courses.findBySlug(sc.slug()).orElse(null);
            if (course == null) {
                course = courses.save(new Course(sc.slug(), sc.title(), sc.titleRu(), sc.kind(), position));
                coursesInserted++;
            } else if (course.fillMissingRussian(sc.titleRu()) > 0) {
                courses.save(course);
                russianFilled++;
            }
            courseBySlug.put(sc.slug(), course);
        }

        for (int position = 0; position < starterTopics.size(); position++) {
            StarterTopic st = starterTopics.get(position);
            Course course = null;
            if (st.course() != null) {
                course = courseBySlug.get(st.course());
                if (course == null) {
                    // A typo in StarterContent; fail loudly instead of silently creating a shared topic.
                    throw new IllegalStateException("Starter topic " + st.slug()
                            + " refers to unknown starter course " + st.course());
                }
            }

            Topic topic = topics.findBySlug(st.slug()).orElse(null);
            List<Question> existing;
            if (topic == null) {
                topic = topics.save(new Topic(st.slug(), st.title(), st.description(),
                        st.titleRu(), st.descriptionRu(), course, position));
                topicsInserted++;
                existing = List.of();
            } else {
                boolean linked = topic.linkCourseIfMissing(course);
                int topicFilled = topic.fillMissingRussian(st.titleRu(), st.descriptionRu());
                boolean positioned = topic.updatePosition(position);
                if (linked || topicFilled > 0 || positioned) {
                    topics.save(topic);
                }
                linksSet += linked ? 1 : 0;
                positionsSet += positioned ? 1 : 0;
                russianFilled += topicFilled;
                existing = questions.findByTopicSlugOrderByIdAsc(st.slug());
            }

            for (StarterQuestion sq : st.questions()) {
                List<Question> matches = existing.stream()
                        .filter(q -> isSameQuestion(q, sq))
                        .toList();
                if (matches.isEmpty()) {
                    questions.save(newQuestion(topic, sq));
                    questionsInserted++;
                    continue;
                }
                for (Question question : matches) {
                    russianFilled += fillMissingRussian(question, sq);
                }
            }
        }

        int flashcardsInserted = 0;
        int flashcardPositionsSet = 0;
        for (int position = 0; position < starterFlashcards.size(); position++) {
            StarterFlashcard sf = starterFlashcards.get(position);
            Course course = courseBySlug.get(sf.course());
            if (course == null) {
                // A typo in StarterFlashcards; fail loudly like for topics.
                throw new IllegalStateException("Starter flashcard " + sf.slug()
                        + " refers to unknown starter course " + sf.course());
            }
            Flashcard card = flashcards.findBySlug(sf.slug()).orElse(null);
            if (card == null) {
                flashcards.save(new Flashcard(sf.slug(), course, sf.term(), sf.meaning(), sf.meaningRu(),
                        sf.example(), position));
                flashcardsInserted++;
                continue;
            }
            int filled = card.fillMissingRussian(sf.meaningRu());
            boolean positioned = card.updatePosition(position);
            if (filled > 0 || positioned) {
                flashcards.save(card);
            }
            russianFilled += filled;
            flashcardPositionsSet += positioned ? 1 : 0;
        }

        return new Result(coursesInserted, topicsInserted, questionsInserted, linksSet, russianFilled,
                positionsSet, flashcardsInserted, flashcardPositionsSet);
    }

    /**
     * Identity of a starter question within its topic: the exact English prompt; for TRANSCRIBE (which share
     * one fixed prompt) also the audio text, and for MATCH also the pairs. An existing question of another
     * type with the same prompt has no audio text or pairs (the getters return null or empty), so it never
     * hides a new TRANSCRIBE or MATCH entry.
     */
    static boolean isSameQuestion(Question question, StarterQuestion sq) {
        if (!question.getPrompt().equals(sq.prompt())) {
            return false;
        }
        return switch (sq.type()) {
            case TRANSCRIBE -> sq.audioText().equals(question.getAudioText());
            case MATCH -> pairsOf(sq).equals(question.getPairs());
            default -> true;
        };
    }

    private static List<QuestionPair> pairsOf(StarterQuestion sq) {
        return sq.pairs().stream().map(p -> new QuestionPair(p.left(), p.right())).toList();
    }

    /**
     * The type and its fields (direction, audio text, accepted answers, bank words, pairs, shuffle seed;
     * ADR 0007 and ADR 0008) are set only here, on insert: existing questions are never rewritten.
     */
    static Question newQuestion(Topic topic, StarterQuestion sq) {
        Question question = buildQuestion(topic, sq);
        if (sq.type() == QuestionType.WORD_BANK || sq.type() == QuestionType.TRANSCRIBE
                || sq.type() == QuestionType.MATCH) {
            // Secret per-question shuffle seed (ADR 0008), so the shown order cannot be recomputed from the
            // id and the source code. Never logged.
            question.assignShuffleSeedIfMissing(SHUFFLE_SEEDS.nextLong());
        }
        return question;
    }

    private static Question buildQuestion(Topic topic, StarterQuestion sq) {
        List<QuestionOption> options = sq.options().stream()
                .map(o -> new QuestionOption(o.text(), o.textRu()))
                .toList();
        return switch (sq.type()) {
            case CHOICE -> new Question(topic, sq.prompt(), sq.promptRu(), sq.correctIndex(),
                    sq.explanation(), sq.explanationRu(), options);
            case LISTEN -> Question.listen(topic, sq.prompt(), sq.promptRu(), sq.audioText(), sq.correctIndex(),
                    sq.explanation(), sq.explanationRu(), options);
            case TRANSLATE -> Question.translate(topic, sq.prompt(), sq.promptRu(), sq.direction(),
                    sq.explanation(), sq.explanationRu(), sq.acceptedAnswers());
            case WORD_BANK -> Question.wordBank(topic, sq.prompt(), sq.direction(), sq.explanation(),
                    sq.explanationRu(), sq.acceptedAnswers(), sq.decoys());
            case TRANSCRIBE -> Question.transcribe(topic, sq.prompt(), sq.promptRu(), sq.audioText(),
                    sq.explanation(), sq.explanationRu(), sq.acceptedAnswers());
            case MATCH -> Question.match(topic, sq.prompt(), sq.promptRu(), sq.explanation(), sq.explanationRu(),
                    pairsOf(sq));
        };
    }

    /** @return the number of Russian fields filled on an existing starter question */
    private int fillMissingRussian(Question question, StarterQuestion sq) {
        if (question.getOptions().size() != sq.options().size()) {
            log.warn("Content seeder: skipped question {} because its option count differs "
                    + "from the starter data", question.getId());
            return 0;
        }
        int filled = question.fillMissingRussian(sq.promptRu(), sq.explanationRu(), sq.optionTextsRu());
        if (filled > 0) {
            questions.save(question);
        }
        return filled;
    }
}

package com.itlingo.content;

import com.itlingo.content.StarterContent.StarterCourse;
import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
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
 *   <li>missing courses (by slug), topics (by slug) and questions (by topic slug + exact English prompt)
 *       are inserted, topics with their course;</li>
 *   <li>existing starter topics without a course are linked to their starter course (an existing link
 *       is never changed);</li>
 *   <li>Russian fields that are still null on starter rows are filled;</li>
 *   <li>the position (learning order) of every starter topic is its index in the starter topic list; it is
 *       set on insert and updated on existing starter topics when it is null or differs (plan O1).</li>
 * </ul>
 * Nothing is deleted, no text is ever overwritten, and rows that are not starter content are never
 * touched. A second run changes nothing.
 */
@Component
public class ContentSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ContentSeeder.class);

    private final CourseRepository courses;
    private final TopicRepository topics;
    private final QuestionRepository questions;
    private final List<StarterCourse> starterCourses;
    private final List<StarterTopic> starterTopics;

    // @Autowired is required: with two constructors Spring cannot choose one on its own and would
    // fall back to a (missing) no-arg constructor. Covered by ContentSeederContextTest.
    @Autowired
    public ContentSeeder(CourseRepository courses, TopicRepository topics, QuestionRepository questions) {
        this(courses, topics, questions, StarterContent.COURSES, StarterContent.TOPICS);
    }

    /** Lets tests supply their own starter data. */
    ContentSeeder(CourseRepository courses, TopicRepository topics, QuestionRepository questions,
                  List<StarterCourse> starterCourses, List<StarterTopic> starterTopics) {
        this.courses = courses;
        this.topics = topics;
        this.questions = questions;
        this.starterCourses = starterCourses;
        this.starterTopics = starterTopics;
    }

    // One transaction for the whole upsert: either the database gets all of the starter content or,
    // on an error, none of this run's changes (the app then fails to start and the error is visible).
    @Override
    @Transactional
    public void run(String... args) {
        Result r = upsert();
        log.info("Content seeder: inserted {} courses, {} topics, {} questions; set {} topic course links; "
                        + "filled {} Russian fields; set {} topic positions",
                r.coursesInserted(), r.topicsInserted(), r.questionsInserted(), r.linksSet(), r.russianFilled(),
                r.positionsSet());
    }

    /**
     * Counts of what one run changed. {@code positionsSet} counts existing topics whose position was set or
     * corrected; inserted topics get their position on insert and are counted in {@code topicsInserted}.
     */
    record Result(int coursesInserted, int topicsInserted, int questionsInserted, int linksSet,
                  int russianFilled, int positionsSet) {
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
                        .filter(q -> q.getPrompt().equals(sq.prompt()))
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
        return new Result(coursesInserted, topicsInserted, questionsInserted, linksSet, russianFilled,
                positionsSet);
    }

    private static Question newQuestion(Topic topic, StarterQuestion sq) {
        List<QuestionOption> options = sq.options().stream()
                .map(o -> new QuestionOption(o.text(), o.textRu()))
                .toList();
        return new Question(topic, sq.prompt(), sq.promptRu(), sq.correctIndex(),
                sq.explanation(), sq.explanationRu(), options);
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

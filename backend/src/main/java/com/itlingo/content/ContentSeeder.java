package com.itlingo.content;

import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Loads the starter content on startup.
 * <ul>
 *   <li>Empty database: inserts all starter topics and questions in English and Russian.</li>
 *   <li>Otherwise: fills Russian fields that are still null on the known starter topics (by slug) and
 *       questions (by topic slug + exact English prompt). Idempotent: English text, other data and
 *       questions added later are never changed, nothing is deleted.</li>
 * </ul>
 */
@Component
public class ContentSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ContentSeeder.class);

    private final TopicRepository topics;
    private final QuestionRepository questions;
    private final List<StarterTopic> starterTopics;

    // @Autowired is required: with two constructors Spring cannot choose one on its own and would
    // fall back to a (missing) no-arg constructor. Covered by ContentSeederContextTest.
    @Autowired
    public ContentSeeder(TopicRepository topics, QuestionRepository questions) {
        this(topics, questions, StarterContent.TOPICS);
    }

    /** Lets tests supply their own starter data. */
    ContentSeeder(TopicRepository topics, QuestionRepository questions, List<StarterTopic> starterTopics) {
        this.topics = topics;
        this.questions = questions;
        this.starterTopics = starterTopics;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (topics.count() == 0) {
            int inserted = insertAll();
            log.info("Content seeder: inserted {} starter topics and questions (English and Russian)", inserted);
        } else {
            int filled = fillMissingRussian();
            log.info("Content seeder: filled {} missing Russian fields in starter content", filled);
        }
    }

    /** @return the number of topics and questions inserted */
    int insertAll() {
        int inserted = 0;
        for (StarterTopic st : starterTopics) {
            Topic topic = topics.save(new Topic(st.slug(), st.title(), st.description(),
                    st.titleRu(), st.descriptionRu()));
            inserted++;
            for (StarterQuestion sq : st.questions()) {
                List<QuestionOption> options = sq.options().stream()
                        .map(o -> new QuestionOption(o.text(), o.textRu()))
                        .toList();
                questions.save(new Question(topic, sq.prompt(), sq.promptRu(), sq.correctIndex(),
                        sq.explanation(), sq.explanationRu(), options));
                inserted++;
            }
        }
        return inserted;
    }

    /**
     * Fills null Russian fields of existing starter content. Changes are flushed by the surrounding
     * transaction (managed entities are dirty-checked); save() is called for clarity and for mocks.
     *
     * @return the number of Russian fields filled (0 when run again)
     */
    int fillMissingRussian() {
        int filled = 0;
        for (StarterTopic st : starterTopics) {
            Topic topic = topics.findBySlug(st.slug()).orElse(null);
            if (topic == null) {
                continue;
            }
            int topicFilled = topic.fillMissingRussian(st.titleRu(), st.descriptionRu());
            if (topicFilled > 0) {
                topics.save(topic);
                filled += topicFilled;
            }

            List<Question> existing = questions.findByTopicSlugOrderByIdAsc(st.slug());
            for (StarterQuestion sq : st.questions()) {
                for (Question question : existing) {
                    if (!question.getPrompt().equals(sq.prompt())) {
                        continue;
                    }
                    if (question.getOptions().size() != sq.options().size()) {
                        log.warn("Content seeder: skipped question {} because its option count differs "
                                + "from the starter data", question.getId());
                        continue;
                    }
                    int questionFilled = question.fillMissingRussian(sq.promptRu(), sq.explanationRu(),
                            sq.optionTextsRu());
                    if (questionFilled > 0) {
                        questions.save(question);
                        filled += questionFilled;
                    }
                }
            }
        }
        return filled;
    }
}

package com.itlingo.content;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Public API of the content module. Other modules use this service
 * instead of the content repositories directly. Every text is returned in the requested
 * {@link Lang}, falling back to English per field (see {@link Lang#pick}).
 */
@Service
public class ContentService {

    private final TopicRepository topics;
    private final QuestionRepository questions;

    public ContentService(TopicRepository topics, QuestionRepository questions) {
        this.topics = topics;
        this.questions = questions;
    }

    @Transactional(readOnly = true)
    public List<TopicView> listTopics(Lang lang) {
        return topics.findAllByOrderByTitleAsc().stream()
                .map(t -> new TopicView(t.getSlug(), t.title(lang), t.description(lang)))
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<List<QuestionView>> listQuestions(String slug, Lang lang) {
        if (topics.findBySlug(slug).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(questions.findByTopicSlugOrderByIdAsc(slug).stream()
                .map(q -> new QuestionView(q.getId(), q.prompt(lang), q.optionTexts(lang)))
                .toList());
    }

    /**
     * Question ids of every topic, keyed by topic slug. Topics are in the same order as {@link #listTopics};
     * a topic without questions maps to an empty list.
     */
    @Transactional(readOnly = true)
    public LinkedHashMap<String, List<Long>> questionIdsByTopic() {
        LinkedHashMap<String, List<Long>> result = new LinkedHashMap<>();
        for (Topic topic : topics.findAllByOrderByTitleAsc()) {
            List<Long> ids = questions.findByTopicSlugOrderByIdAsc(topic.getSlug()).stream()
                    .map(Question::getId)
                    .toList();
            result.put(topic.getSlug(), ids);
        }
        return result;
    }

    /** Answer key for grading. Contains the correct answer, so it must never be sent to clients. */
    @Transactional(readOnly = true)
    public Optional<AnswerKey> findAnswerKey(long questionId, Lang lang) {
        return questions.findById(questionId)
                .map(q -> new AnswerKey(q.getCorrectIndex(), q.explanation(lang), q.getOptions().size()));
    }

    public record TopicView(String slug, String title, String description) {
    }

    /** Question as shown to the learner. The correct answer is not included. */
    public record QuestionView(long id, String prompt, List<String> options) {
    }

    public record AnswerKey(int correctIndex, String explanation, int optionCount) {
    }
}

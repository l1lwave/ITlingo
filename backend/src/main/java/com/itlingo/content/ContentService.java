package com.itlingo.content;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Public API of the content module. Other modules use this service
 * instead of the content repositories directly.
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
    public List<TopicView> listTopics() {
        return topics.findAllByOrderByTitleAsc().stream()
                .map(t -> new TopicView(t.getSlug(), t.getTitle(), t.getDescription()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Optional<List<QuestionView>> listQuestions(String slug) {
        if (topics.findBySlug(slug).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(questions.findByTopicSlugOrderByIdAsc(slug).stream()
                .map(q -> new QuestionView(q.getId(), q.getPrompt(), List.copyOf(q.getOptions())))
                .toList());
    }

    /** Answer key for grading. Contains the correct answer, so it must never be sent to clients. */
    @Transactional(readOnly = true)
    public Optional<AnswerKey> findAnswerKey(long questionId) {
        return questions.findById(questionId)
                .map(q -> new AnswerKey(q.getCorrectIndex(), q.getExplanation(), q.getOptions().size()));
    }

    public record TopicView(String slug, String title, String description) {
    }

    /** Question as shown to the learner. The correct answer is not included. */
    public record QuestionView(long id, String prompt, List<String> options) {
    }

    public record AnswerKey(int correctIndex, String explanation, int optionCount) {
    }
}

package com.itlingo.content;

import java.util.ArrayList;
import java.util.Comparator;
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

    /**
     * The one order used by every topic listing: position ascending (nulls last), then English title.
     * Sorting in memory is fine: there are only a few dozen topics.
     */
    static final Comparator<Topic> LEARNING_ORDER = Comparator
            .comparing(Topic::getPosition, Comparator.nullsLast(Comparator.<Integer>naturalOrder()))
            .thenComparing(Topic::getTitle);

    private final CourseRepository courses;
    private final TopicRepository topics;
    private final QuestionRepository questions;

    public ContentService(CourseRepository courses, TopicRepository topics, QuestionRepository questions) {
        this.courses = courses;
        this.topics = topics;
        this.questions = questions;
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
        Optional<Course> course = courses.findBySlug(courseSlug);
        if (course.isEmpty()) {
            return Optional.empty();
        }
        List<Topic> shown = new ArrayList<>(sorted(topics.findByCourseSlug(courseSlug)));
        if (course.get().getKind() == CourseKind.PROGRAMMING) {
            shown.addAll(sorted(topics.findByCourseIsNull()));
        }
        return Optional.of(toViews(shown, lang));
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
        for (Topic topic : allTopicsInOrder()) {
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

    /** {@code kind} is serialized as "PROGRAMMING" or "LANGUAGE". */
    public record CourseView(String slug, String title, CourseKind kind) {
    }

    public record TopicView(String slug, String title, String description) {
    }

    /** Question as shown to the learner. The correct answer is not included. */
    public record QuestionView(long id, String prompt, List<String> options) {
    }

    public record AnswerKey(int correctIndex, String explanation, int optionCount) {
    }
}

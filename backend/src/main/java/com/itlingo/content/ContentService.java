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
                .map(q -> new TopicQuestionView(q.getId(), q.prompt(lang), q.optionTexts(lang),
                        q.getTopic().getSlug()))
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

    /** A question as shown to the learner plus the slug of its topic. The correct answer is not included. */
    public record TopicQuestionView(long id, String prompt, List<String> options, String topicSlug) {
    }

    public record FlashcardView(String slug, String term, String meaning, String example) {
    }

    public record AnswerKey(int correctIndex, String explanation, int optionCount) {
    }
}

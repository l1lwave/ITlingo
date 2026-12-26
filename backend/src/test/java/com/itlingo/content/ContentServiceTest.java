package com.itlingo.content;

import static org.mockito.ArgumentMatchers.any;
import com.itlingo.content.ContentService.FlashcardView;
import com.itlingo.content.ContentService.TopicQuestionView;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.itlingo.content.ContentService.AnswerKey;
import com.itlingo.content.ContentService.CourseView;
import com.itlingo.content.ContentService.QuestionView;
import com.itlingo.content.ContentService.TopicView;
import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class ContentServiceTest {

    @Mock
    private CourseRepository courses;

    @Mock
    private TopicRepository topics;

    @Mock
    private QuestionRepository questions;

    @Mock
    private FlashcardRepository flashcards;

    private ContentService service;

    // Created per test, so no state is shared between tests.
    @BeforeEach
    void setUp() {
        service = new ContentService(courses, topics, questions, flashcards);
    }

    private static Question question(long id, Topic topic) {
        Question question = new Question(topic, "Which keyword?", "Какое слово?", 1,
                "Because B.", "Потому что B.",
                List.of(new QuestionOption("static", "статический"),
                        new QuestionOption("final", "финальный"),
                        new QuestionOption("abstract", null)));
        // The id is assigned by the database in production; tests set it reflectively.
        ReflectionTestUtils.setField(question, "id", id);
        return question;
    }

    @Test
    void shouldListTopicsInEnglishWhenLangIsEn() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts", "Основы Java", "Ключевые концепции");
        when(topics.findAll()).thenReturn(List.of(topic));

        List<TopicView> result = service.listTopics(Lang.EN);

        assertThat(result).containsExactly(new TopicView("java", "Java Basics", "Core concepts"));
    }

    @Test
    void shouldListTopicsInRussianWithEnglishFallbackWhenLangIsRu() {
        Topic withRussian = new Topic("java", "Java Basics", "Core concepts", "Основы Java", "Ключевые концепции",
                null, 0);
        Topic withoutRussian = new Topic("git", "Git", "Version control", null, null, null, 1);
        when(topics.findAll()).thenReturn(List.of(withRussian, withoutRussian));

        List<TopicView> result = service.listTopics(Lang.RU);

        assertThat(result).containsExactly(
                new TopicView("java", "Основы Java", "Ключевые концепции"),
                new TopicView("git", "Git", "Version control"));
    }

    @Test
    void shouldReturnEmptyListWhenThereAreNoTopics() {
        when(topics.findAll()).thenReturn(List.of());

        assertThat(service.listTopics(Lang.RU)).isEmpty();
    }

    @Test
    void shouldListQuestionsInRussianWhenLangIsRu() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts");
        when(topics.findBySlug("java")).thenReturn(Optional.of(topic));
        when(questions.findByTopicSlugOrderByIdAsc("java")).thenReturn(List.of(question(7L, topic)));

        Optional<List<QuestionView>> result = service.listQuestions("java", Lang.RU);

        assertThat(result).isPresent();
        assertThat(result.get()).containsExactly(
                new QuestionView(7L, "Какое слово?", List.of("статический", "финальный", "abstract")));
    }

    @Test
    void shouldListQuestionsInEnglishWhenLangIsEn() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts");
        when(topics.findBySlug("java")).thenReturn(Optional.of(topic));
        when(questions.findByTopicSlugOrderByIdAsc("java")).thenReturn(List.of(question(7L, topic)));

        Optional<List<QuestionView>> result = service.listQuestions("java", Lang.EN);

        assertThat(result.orElseThrow()).containsExactly(
                new QuestionView(7L, "Which keyword?", List.of("static", "final", "abstract")));
    }

    @Test
    void shouldReturnEmptyOptionalWhenTopicSlugIsUnknown() {
        when(topics.findBySlug("missing")).thenReturn(Optional.empty());

        Optional<List<QuestionView>> result = service.listQuestions("missing", Lang.EN);

        assertThat(result).isEmpty();
        verify(questions, never()).findByTopicSlugOrderByIdAsc("missing");
    }

    @Test
    void shouldReturnPresentEmptyListWhenKnownTopicHasNoQuestions() {
        Topic topic = new Topic("git", "Git", "Version control");
        when(topics.findBySlug("git")).thenReturn(Optional.of(topic));
        when(questions.findByTopicSlugOrderByIdAsc("git")).thenReturn(List.of());

        Optional<List<QuestionView>> result = service.listQuestions("git", Lang.RU);

        assertThat(result).isPresent();
        assertThat(result.get()).isEmpty();
    }

    @Test
    void shouldReturnRussianExplanationInAnswerKeyWhenLangIsRu() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts");
        when(questions.findById(7L)).thenReturn(Optional.of(question(7L, topic)));

        Optional<AnswerKey> key = service.findAnswerKey(7L, Lang.RU);

        assertThat(key).contains(new AnswerKey(1, "Потому что B.", 3));
    }

    @Test
    void shouldReturnEnglishExplanationInAnswerKeyWhenLangIsEn() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts");
        when(questions.findById(7L)).thenReturn(Optional.of(question(7L, topic)));

        Optional<AnswerKey> key = service.findAnswerKey(7L, Lang.EN);

        assertThat(key).contains(new AnswerKey(1, "Because B.", 3));
    }

    @Test
    void shouldReturnEmptyOptionalWhenAnswerKeyQuestionIsUnknown() {
        when(questions.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.findAnswerKey(99L, Lang.EN)).isEmpty();
    }

    @Test
    void shouldMapEachTopicSlugToItsQuestionIdsInTopicOrder() {
        Topic java = new Topic("java", "Java Basics", "Core concepts", null, null, null, 0);
        Topic git = new Topic("git", "Git", "Version control", null, null, null, 1);
        Topic sql = new Topic("sql", "SQL", "Queries", null, null, null, 2);
        // Returned in the wrong order: the service sorts by position.
        when(topics.findAll()).thenReturn(List.of(sql, git, java));
        // Ids ascending over all topics, as the query returns them, so the topics are interleaved.
        when(questions.findAllTopicQuestionIds()).thenReturn(List.of(
                new TopicQuestionId("sql", 3L),
                new TopicQuestionId("java", 7L),
                new TopicQuestionId("sql", 8L),
                new TopicQuestionId("java", 9L)));

        LinkedHashMap<String, List<Long>> result = service.questionIdsByTopic();

        // git has no questions: it stays in its place with an empty list.
        assertThat(result).containsExactly(
                Map.entry("java", List.of(7L, 9L)),
                Map.entry("git", List.of()),
                Map.entry("sql", List.of(3L, 8L)));
    }

    @Test
    void shouldReadQuestionIdsOfAllTopicsInOneQueryWithoutLoadingQuestions() {
        when(topics.findAll()).thenReturn(List.of(
                topic("java", "Java Basics", null, 0),
                topic("git", "Git", null, 1)));
        when(questions.findAllTopicQuestionIds()).thenReturn(List.of(new TopicQuestionId("java", 7L)));

        service.questionIdsByTopic();

        verify(questions).findAllTopicQuestionIds();
        verifyNoMoreInteractions(questions);
    }

    @Test
    void shouldReturnEmptyMapWhenThereAreNoTopicsForQuestionIds() {
        when(topics.findAll()).thenReturn(List.of());

        assertThat(service.questionIdsByTopic()).isEmpty();
    }

    @Test
    void shouldNotExposeCorrectIndexOrExplanationInQuestionView() {
        // Public view type: the record components are the only fields that can reach the JSON.
        List<String> components = Arrays.stream(QuestionView.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();

        // ADR 0007 adds type, direction and audioText, ADR 0008 the shuffled bank and match sides; accepted
        // answers, decoy flags, pairing and the correct index stay out.
        assertThat(components).containsExactly("id", "prompt", "options", "type", "direction", "audioText",
                "bank", "left", "right");
    }

    @Test
    void shouldListCoursesInPositionOrderWithLocalizedTitles() {
        when(courses.findAllByOrderByPositionAsc()).thenReturn(List.of(
                new Course("java", "Java", "Java", CourseKind.PROGRAMMING, 0),
                new Course("english-it", "English for IT", "Английский для IT", CourseKind.LANGUAGE, 3)));

        assertThat(service.listCourses(Lang.RU)).containsExactly(
                new CourseView("java", "Java", CourseKind.PROGRAMMING),
                new CourseView("english-it", "Английский для IT", CourseKind.LANGUAGE));
        assertThat(service.listCourses(Lang.EN)).extracting(CourseView::title)
                .containsExactly("Java", "English for IT");
    }

    @Test
    void shouldFallBackToEnglishCourseTitleWhenRussianIsMissing() {
        when(courses.findAllByOrderByPositionAsc()).thenReturn(List.of(
                new Course("python", "Python", null, CourseKind.PROGRAMMING, 1)));

        assertThat(service.listCourses(Lang.RU)).containsExactly(
                new CourseView("python", "Python", CourseKind.PROGRAMMING));
    }

    @Test
    void shouldListOwnTopicsThenSharedTopicsForAProgrammingCourse() {
        Course java = new Course("java", "Java", "Java", CourseKind.PROGRAMMING, 0);
        when(courses.findBySlug("java")).thenReturn(Optional.of(java));
        // No positions: each group falls back to English title order.
        when(topics.findByCourseSlug("java")).thenReturn(List.of(
                new Topic("java", "Java Basics", "Core", "Основы Java", "Ядро", java),
                new Topic("java-streams", "Streams", "Streams API", null, null, java)));
        when(topics.findByCourseIsNull()).thenReturn(List.of(
                new Topic("git", "Git", "VCS", "Git", "СКВ"),
                new Topic("sql", "SQL", "Queries", "SQL", "Запросы")));

        Optional<List<TopicView>> result = service.listTopics(Lang.RU, "java");

        assertThat(result.orElseThrow()).extracting(TopicView::slug)
                .containsExactly("java", "java-streams", "git", "sql");
        assertThat(result.get().get(0).title()).isEqualTo("Основы Java");
        assertThat(result.get().get(1).title()).isEqualTo("Streams");
    }

    @Test
    void shouldListOnlySharedTopicsForAProgrammingCourseWithoutOwnTopics() {
        when(courses.findBySlug("python"))
                .thenReturn(Optional.of(new Course("python", "Python", null, CourseKind.PROGRAMMING, 1)));
        when(topics.findByCourseSlug("python")).thenReturn(List.of());
        when(topics.findByCourseIsNull()).thenReturn(List.of(new Topic("git", "Git", "VCS")));

        assertThat(service.listTopics(Lang.EN, "python").orElseThrow())
                .containsExactly(new TopicView("git", "Git", "VCS"));
    }

    @Test
    void shouldListOnlyOwnTopicsForALanguageCourse() {
        Course english = new Course("english-it", "English for IT", "Английский для IT", CourseKind.LANGUAGE, 3);
        when(courses.findBySlug("english-it")).thenReturn(Optional.of(english));
        when(topics.findByCourseSlug("english-it")).thenReturn(List.of(
                new Topic("it-vocabulary", "Core IT Vocabulary", "Words", "Базовая IT-лексика", "Слова", english)));

        Optional<List<TopicView>> result = service.listTopics(Lang.EN, "english-it");

        assertThat(result.orElseThrow()).containsExactly(
                new TopicView("it-vocabulary", "Core IT Vocabulary", "Words"));
        verify(topics, never()).findByCourseIsNull();
    }

    @Test
    void shouldReturnEmptyOptionalWhenCourseSlugIsUnknown() {
        when(courses.findBySlug("cobol")).thenReturn(Optional.empty());

        assertThat(service.listTopics(Lang.EN, "cobol")).isEmpty();
        verify(topics, never()).findByCourseSlug(anyString());
        verify(topics, never()).findByCourseIsNull();
    }

    private static Topic topic(String slug, String title, Course course, Integer position) {
        return new Topic(slug, title, title + " description", null, null, course, position);
    }

    @Test
    void shouldOrderAllTopicsByPositionWithNullsLastThenByEnglishTitle() {
        when(topics.findAll()).thenReturn(List.of(
                topic("zeta-custom", "Zeta", null, null),
                topic("alpha-custom", "Alpha", null, null),
                topic("second", "Second", null, 1),
                topic("first", "Zz first", null, 0),
                topic("tie-b", "B tie", null, 2),
                topic("tie-a", "A tie", null, 2)));

        assertThat(service.listTopics(Lang.EN)).extracting(TopicView::slug)
                .containsExactly("first", "second", "tie-a", "tie-b", "alpha-custom", "zeta-custom");
    }

    @Test
    void shouldUseTheSameOrderForQuestionIdsAsForTheTopicList() {
        when(topics.findAll()).thenReturn(List.of(
                topic("custom", "Aaa custom", null, null),
                topic("js-async", "Async JavaScript", null, 7),
                topic("js-basics", "JavaScript Basics", null, 6)));
        when(questions.findAllTopicQuestionIds()).thenReturn(List.of());

        assertThat(service.questionIdsByTopic().keySet()).containsExactly("js-basics", "js-async", "custom");
        assertThat(service.listTopics(Lang.EN)).extracting(TopicView::slug)
                .containsExactly("js-basics", "js-async", "custom");
    }

    @Test
    void shouldListJavaScriptBasicsBeforeAsyncThenSharedTopicsInStarterOrder() {
        Course js = new Course("javascript", "JavaScript", "JavaScript", CourseKind.PROGRAMMING, 2);
        when(courses.findBySlug("javascript")).thenReturn(Optional.of(js));
        when(topics.findByCourseSlug("javascript")).thenReturn(List.of(
                topic("js-async", "Async JavaScript", js, 7),
                topic("js-basics", "JavaScript Basics", js, 6)));
        when(topics.findByCourseIsNull()).thenReturn(List.of(
                topic("git", "Git", null, 3),
                topic("custom", "Aaa custom", null, null),
                topic("networking", "Networking", null, 2),
                topic("sql", "SQL", null, 1)));

        assertThat(service.listTopics(Lang.EN, "javascript").orElseThrow()).extracting(TopicView::slug)
                .containsExactly("js-basics", "js-async", "sql", "networking", "git", "custom");
    }

    @Test
    void shouldListEnglishForItTopicsInLearningOrder() {
        Course english = new Course("english-it", "English for IT", "Английский для IT", CourseKind.LANGUAGE, 3);
        when(courses.findBySlug("english-it")).thenReturn(Optional.of(english));
        when(topics.findByCourseSlug("english-it")).thenReturn(List.of(
                topic("interview-english", "Interview Phrases", english, 10),
                topic("it-teamwork", "Teamwork and Git", english, 9),
                topic("it-vocabulary", "Core IT Vocabulary", english, 8)));

        assertThat(service.listTopics(Lang.EN, "english-it").orElseThrow()).extracting(TopicView::slug)
                .containsExactly("it-vocabulary", "it-teamwork", "interview-english");
    }

    // --- question scope and questions with topic (mistakes, ADR 0006) ---

    @Test
    void shouldReturnEveryQuestionIdWhenScopeHasNoCourse() {
        when(questions.findAllIds()).thenReturn(List.of(1L, 2L, 3L));

        assertThat(service.questionIdsInScope(null)).contains(List.of(1L, 2L, 3L));
        verify(courses, never()).findBySlug(anyString());
    }

    @Test
    void shouldScopeQuestionIdsToOwnAndSharedTopicsOfAProgrammingCourse() {
        Course java = new Course("java", "Java", "Java", CourseKind.PROGRAMMING, 0);
        when(courses.findBySlug("java")).thenReturn(Optional.of(java));
        when(topics.findByCourseSlug("java")).thenReturn(List.of(topic("java", "Java Basics", java, 0)));
        when(topics.findByCourseIsNull()).thenReturn(List.of(topic("git", "Git", null, 3)));
        when(questions.findIdsByTopicSlugIn(List.of("java", "git"))).thenReturn(List.of(4L, 9L));

        assertThat(service.questionIdsInScope("java")).contains(List.of(4L, 9L));
    }

    @Test
    void shouldScopeQuestionIdsToOwnTopicsOnlyOfALanguageCourse() {
        Course english = new Course("english-it", "English for IT", null, CourseKind.LANGUAGE, 3);
        when(courses.findBySlug("english-it")).thenReturn(Optional.of(english));
        when(topics.findByCourseSlug("english-it"))
                .thenReturn(List.of(topic("it-vocabulary", "Core IT Vocabulary", english, 8)));
        when(questions.findIdsByTopicSlugIn(List.of("it-vocabulary"))).thenReturn(List.of(20L));

        assertThat(service.questionIdsInScope("english-it")).contains(List.of(20L));
        verify(topics, never()).findByCourseIsNull();
    }

    @Test
    void shouldReturnEmptyScopeForUnknownCourseAndPresentEmptyListForCourseWithoutTopics() {
        when(courses.findBySlug("cobol")).thenReturn(Optional.empty());
        when(courses.findBySlug("english-it"))
                .thenReturn(Optional.of(new Course("english-it", "English", null, CourseKind.LANGUAGE, 3)));
        when(topics.findByCourseSlug("english-it")).thenReturn(List.of());

        assertThat(service.questionIdsInScope("cobol")).isEmpty();
        assertThat(service.questionIdsInScope("english-it")).contains(List.of());
        verify(questions, never()).findIdsByTopicSlugIn(any());
    }

    @Test
    void shouldListQuestionsWithTopicInTheGivenIdOrderLocalizedAndSkipUnknownIds() {
        Topic java = new Topic("java", "Java Basics", "Core");
        Topic git = new Topic("git", "Git", "VCS");
        when(questions.findWithTopicByIdIn(List.of(9L, 404L, 7L)))
                .thenReturn(List.of(question(7L, java), question(9L, git)));

        List<TopicQuestionView> result = service.listQuestionsWithTopic(List.of(9L, 404L, 7L), Lang.RU);

        assertThat(result).containsExactly(
                new TopicQuestionView(9L, "Какое слово?", List.of("статический", "финальный", "abstract"), "git"),
                new TopicQuestionView(7L, "Какое слово?", List.of("статический", "финальный", "abstract"), "java"));
    }

    @Test
    void shouldNotQueryWhenNoQuestionIdsAreGiven() {
        assertThat(service.listQuestionsWithTopic(List.of(), Lang.EN)).isEmpty();
        verify(questions, never()).findWithTopicByIdIn(any());
    }

    @Test
    void shouldNotExposeCorrectIndexOrExplanationInTopicQuestionView() {
        assertThat(Arrays.stream(TopicQuestionView.class.getRecordComponents()).map(RecordComponent::getName))
                .containsExactly("id", "prompt", "options", "topicSlug", "type", "direction", "audioText",
                        "bank", "left", "right");
    }

    // --- flashcards (ADR 0006) ---

    private static Flashcard card(String slug, Course course, String meaningRu, Integer position) {
        return new Flashcard(slug, course, "term " + slug, "meaning " + slug, meaningRu, "example " + slug,
                position);
    }

    @Test
    void shouldListFlashcardsByPositionNullsLastThenSlugWithRussianMeaningAndEnglishFallback() {
        Course english = new Course("english-it", "English for IT", null, CourseKind.LANGUAGE, 3);
        when(courses.findBySlug("english-it")).thenReturn(Optional.of(english));
        when(flashcards.findByCourseSlug("english-it")).thenReturn(List.of(
                card("z-custom", english, null, null),
                card("a-bug", english, "баг", 1),
                card("a-custom", english, " ", null),
                card("to-deploy", english, "развернуть", 0)));

        List<FlashcardView> result = service.listFlashcards(Lang.RU, "english-it").orElseThrow();

        assertThat(result).extracting(FlashcardView::slug)
                .containsExactly("to-deploy", "a-bug", "a-custom", "z-custom");
        assertThat(result.get(0)).isEqualTo(
                new FlashcardView("to-deploy", "term to-deploy", "развернуть", "example to-deploy"));
        // Blank and missing Russian fall back to English; term and example are always English.
        assertThat(result.get(2).meaning()).isEqualTo("meaning a-custom");
        assertThat(result.get(3).meaning()).isEqualTo("meaning z-custom");
    }

    @Test
    void shouldListFlashcardsWithEnglishMeaningWhenLangIsEn() {
        Course english = new Course("english-it", "English for IT", null, CourseKind.LANGUAGE, 3);
        when(courses.findBySlug("english-it")).thenReturn(Optional.of(english));
        when(flashcards.findByCourseSlug("english-it")).thenReturn(List.of(card("a-bug", english, "баг", 0)));

        assertThat(service.listFlashcards(Lang.EN, "english-it").orElseThrow())
                .containsExactly(new FlashcardView("a-bug", "term a-bug", "meaning a-bug", "example a-bug"));
    }

    @Test
    void shouldReturnEmptyOptionalForUnknownCourseAndEmptyListForCourseWithoutCards() {
        when(courses.findBySlug("cobol")).thenReturn(Optional.empty());
        when(courses.findBySlug("java"))
                .thenReturn(Optional.of(new Course("java", "Java", "Java", CourseKind.PROGRAMMING, 0)));
        when(flashcards.findByCourseSlug("java")).thenReturn(List.of());

        assertThat(service.listFlashcards(Lang.EN, "cobol")).isEmpty();
        assertThat(service.listFlashcards(Lang.EN, "java")).contains(List.of());
        verify(flashcards, never()).findByCourseSlug("cobol");
    }

    // --- exercise types (ADR 0007) ---

    private static Question translateQuestion(long id, Topic topic) {
        Question question = Question.translate(topic, "Я исправил баг.", null, TranslationDirection.RU_EN,
                "Past simple.", "Прошедшее время.", List.of("I fixed a bug.", "I fixed the bug."));
        ReflectionTestUtils.setField(question, "id", id);
        return question;
    }

    private static Question listenQuestion(long id, Topic topic) {
        Question question = Question.listen(topic, "What is blocked?", "Что заблокировано?",
                "The build is blocked.", 0, "Because.", "Потому что.",
                List.of(new QuestionOption("The build", "Сборка"), new QuestionOption("Nothing", "Ничего")));
        ReflectionTestUtils.setField(question, "id", id);
        return question;
    }

    @Test
    void shouldListQuestionsWithTypeDirectionAndAudioTextButNeverAcceptedAnswers() {
        Topic topic = new Topic("english", "English", "Words");
        when(topics.findBySlug("english")).thenReturn(Optional.of(topic));
        when(questions.findByTopicSlugOrderByIdAsc("english"))
                .thenReturn(List.of(question(7L, topic), translateQuestion(8L, topic), listenQuestion(9L, topic)));

        List<QuestionView> result = service.listQuestions("english", Lang.RU).orElseThrow();

        assertThat(result).containsExactly(
                new QuestionView(7L, "Какое слово?", List.of("статический", "финальный", "abstract"),
                        QuestionType.CHOICE, null, null),
                new QuestionView(8L, "Я исправил баг.", List.of(), QuestionType.TRANSLATE,
                        TranslationDirection.RU_EN, null),
                new QuestionView(9L, "Что заблокировано?", List.of("Сборка", "Ничего"), QuestionType.LISTEN, null,
                        "The build is blocked."));
        assertThat(result.toString()).doesNotContain("I fixed");
    }

    @Test
    void shouldIncludeTypeFieldsInMistakeViews() {
        Topic topic = new Topic("english", "English", "Words");
        when(questions.findWithTopicByIdIn(List.of(8L, 9L)))
                .thenReturn(List.of(translateQuestion(8L, topic), listenQuestion(9L, topic)));

        List<TopicQuestionView> result = service.listQuestionsWithTopic(List.of(8L, 9L), Lang.EN);

        assertThat(result).containsExactly(
                new TopicQuestionView(8L, "Я исправил баг.", List.of(), "english", QuestionType.TRANSLATE,
                        TranslationDirection.RU_EN, null),
                new TopicQuestionView(9L, "What is blocked?", List.of("The build", "Nothing"), "english",
                        QuestionType.LISTEN, null, "The build is blocked."));
    }

    @Test
    void shouldReturnTypeInAnswerKey() {
        Topic topic = new Topic("english", "English", "Words");
        when(questions.findById(8L)).thenReturn(Optional.of(translateQuestion(8L, topic)));
        when(questions.findById(9L)).thenReturn(Optional.of(listenQuestion(9L, topic)));

        assertThat(service.findAnswerKey(8L, Lang.RU))
                .contains(new AnswerKey(-1, "Прошедшее время.", 0, QuestionType.TRANSLATE));
        assertThat(service.findAnswerKey(9L, Lang.EN))
                .contains(new AnswerKey(0, "Because.", 2, QuestionType.LISTEN));
    }

    @Test
    void shouldGradeTextAgainstAcceptedAnswersOfATranslateQuestion() {
        Topic topic = new Topic("english", "English", "Words");
        when(questions.findById(8L)).thenReturn(Optional.of(translateQuestion(8L, topic)));

        assertThat(service.gradeText(8L, "i fixed the bug"))
                .contains(new ContentService.TextGrade(100, true, "I fixed the bug.", false));
        // Missing "i" and "fixed" cost 1 each, the missing article 0.3: 1 - 2.3 / 4 = 42.5 -> 42.
        assertThat(service.gradeText(8L, "bug"))
                .contains(new ContentService.TextGrade(42, false, "I fixed a bug.", false));
        // Only the article is missing: 1 - 0.3 / 4 = 92.5 -> 92, passes with the article hint.
        assertThat(service.gradeText(8L, "I fixed bug"))
                .contains(new ContentService.TextGrade(92, true, "I fixed a bug.", true));
    }

    @Test
    void shouldNotGradeTextForUnknownOrNonTranslateQuestions() {
        Topic topic = new Topic("english", "English", "Words");
        when(questions.findById(7L)).thenReturn(Optional.of(question(7L, topic)));
        when(questions.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.gradeText(7L, "final")).isEmpty();
        assertThat(service.gradeText(99L, "final")).isEmpty();
    }
}

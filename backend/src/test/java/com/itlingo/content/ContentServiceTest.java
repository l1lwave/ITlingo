package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.itlingo.content.ContentService.AnswerKey;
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
    private TopicRepository topics;

    @Mock
    private QuestionRepository questions;

    private ContentService service;

    // Created per test, so no state is shared between tests.
    @BeforeEach
    void setUp() {
        service = new ContentService(topics, questions);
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
        when(topics.findAllByOrderByTitleAsc()).thenReturn(List.of(topic));

        List<TopicView> result = service.listTopics(Lang.EN);

        assertThat(result).containsExactly(new TopicView("java", "Java Basics", "Core concepts"));
    }

    @Test
    void shouldListTopicsInRussianWithEnglishFallbackWhenLangIsRu() {
        Topic withRussian = new Topic("java", "Java Basics", "Core concepts", "Основы Java", "Ключевые концепции");
        Topic withoutRussian = new Topic("git", "Git", "Version control", null, null);
        when(topics.findAllByOrderByTitleAsc()).thenReturn(List.of(withRussian, withoutRussian));

        List<TopicView> result = service.listTopics(Lang.RU);

        assertThat(result).containsExactly(
                new TopicView("java", "Основы Java", "Ключевые концепции"),
                new TopicView("git", "Git", "Version control"));
    }

    @Test
    void shouldReturnEmptyListWhenThereAreNoTopics() {
        when(topics.findAllByOrderByTitleAsc()).thenReturn(List.of());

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
        Topic java = new Topic("java", "Java Basics", "Core concepts");
        Topic git = new Topic("git", "Git", "Version control");
        when(topics.findAllByOrderByTitleAsc()).thenReturn(List.of(java, git));
        when(questions.findByTopicSlugOrderByIdAsc("java"))
                .thenReturn(List.of(question(7L, java), question(8L, java)));
        when(questions.findByTopicSlugOrderByIdAsc("git")).thenReturn(List.of());

        LinkedHashMap<String, List<Long>> result = service.questionIdsByTopic();

        assertThat(result).containsExactly(
                Map.entry("java", List.of(7L, 8L)),
                Map.entry("git", List.of()));
    }

    @Test
    void shouldReturnEmptyMapWhenThereAreNoTopicsForQuestionIds() {
        when(topics.findAllByOrderByTitleAsc()).thenReturn(List.of());

        assertThat(service.questionIdsByTopic()).isEmpty();
        verify(questions, never()).findByTopicSlugOrderByIdAsc(anyString());
    }

    @Test
    void shouldNotExposeCorrectIndexOrExplanationInQuestionView() {
        // Public view type: the record components are the only fields that can reach the JSON.
        List<String> components = Arrays.stream(QuestionView.class.getRecordComponents())
                .map(RecordComponent::getName)
                .toList();

        assertThat(components).containsExactly("id", "prompt", "options");
    }
}

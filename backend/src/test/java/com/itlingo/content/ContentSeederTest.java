package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.itlingo.content.StarterContent.StarterOption;
import com.itlingo.content.StarterContent.StarterQuestion;
import com.itlingo.content.StarterContent.StarterTopic;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

// Repositories are mocks, so no database is needed. Each test builds its own entities.
@ExtendWith(MockitoExtension.class)
class ContentSeederTest {

    // Small starter set with four options; the Russian text of "abstract" is null (technical term).
    private static final List<StarterTopic> CUSTOM_STARTER = List.of(
            new StarterTopic("java", "Java Basics", "Основы Java", "Core concepts", "Ключевые концепции",
                    List.of(new StarterQuestion("Which keyword?", "Какое слово?", 1,
                            "Because B.", "Потому что B.",
                            List.of(new StarterOption("static", "статический"),
                                    new StarterOption("final", "финальный"),
                                    new StarterOption("abstract", null),
                                    new StarterOption("private", "приватный"))))));

    @Mock
    private TopicRepository topics;

    @Mock
    private QuestionRepository questions;

    @Test
    void shouldInsertTopicAndQuestionWithRussianTextWhenDatabaseIsEmpty() {
        when(topics.count()).thenReturn(0L);
        when(topics.save(any(Topic.class))).thenAnswer(inv -> inv.getArgument(0));
        ContentSeeder seeder = new ContentSeeder(topics, questions, CUSTOM_STARTER);

        seeder.run();

        ArgumentCaptor<Topic> topicCaptor = ArgumentCaptor.forClass(Topic.class);
        ArgumentCaptor<Question> questionCaptor = ArgumentCaptor.forClass(Question.class);
        verify(topics, times(1)).save(topicCaptor.capture());
        verify(questions, times(1)).save(questionCaptor.capture());
        Topic topic = topicCaptor.getValue();
        Question question = questionCaptor.getValue();
        assertThat(topic.getSlug()).isEqualTo("java");
        assertThat(topic.getTitleRu()).isEqualTo("Основы Java");
        assertThat(topic.getDescriptionRu()).isEqualTo("Ключевые концепции");
        assertThat(question.prompt(Lang.RU)).isEqualTo("Какое слово?");
        assertThat(question.explanation(Lang.RU)).isEqualTo("Потому что B.");
        assertThat(question.getCorrectIndex()).isEqualTo(1);
        assertThat(question.optionTexts(Lang.RU))
                .containsExactly("статический", "финальный", "abstract", "приватный");
    }

    @Test
    void shouldInsertEveryStarterTopicAndQuestionOfTheRealContentWhenDatabaseIsEmpty() {
        when(topics.count()).thenReturn(0L);
        when(topics.save(any(Topic.class))).thenAnswer(inv -> inv.getArgument(0));
        int expectedQuestions = StarterContent.TOPICS.stream().mapToInt(t -> t.questions().size()).sum();
        ContentSeeder seeder = new ContentSeeder(topics, questions);

        seeder.run();

        verify(topics, times(StarterContent.TOPICS.size())).save(any(Topic.class));
        verify(questions, times(expectedQuestions)).save(any(Question.class));
    }

    @Test
    void shouldNotChangeAnythingWhenStarterSlugsAreMissingFromNonEmptyDatabase() {
        // The database is not empty, but none of the starter slugs exist, so nothing is inserted or changed.
        when(topics.count()).thenReturn(3L);
        ContentSeeder seeder = new ContentSeeder(topics, questions, CUSTOM_STARTER);

        seeder.run();

        verify(topics, never()).save(any(Topic.class));
        verify(questions, never()).save(any(Question.class));
    }

    @Test
    void shouldFillOnlyMissingRussianFieldsWhenDatabaseAlreadyHasStarterContent() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts", null, "Уже есть");
        Question question = new Question(topic, "Which keyword?", null, 1, "Because B.", "Своё объяснение",
                List.of(new QuestionOption("static", null),
                        new QuestionOption("final", "финальный"),
                        new QuestionOption("abstract", null),
                        new QuestionOption("private", null)));
        when(topics.findBySlug("java")).thenReturn(Optional.of(topic));
        when(questions.findByTopicSlugOrderByIdAsc("java")).thenReturn(List.of(question));
        ContentSeeder seeder = new ContentSeeder(topics, questions, CUSTOM_STARTER);

        int filled = seeder.fillMissingRussian();

        // topic title + question prompt + option "static" + option "private" (abstract has no Russian text)
        assertThat(filled).isEqualTo(4);
        assertThat(topic.getTitleRu()).isEqualTo("Основы Java");
        assertThat(topic.getDescriptionRu()).isEqualTo("Уже есть");
        assertThat(question.getPromptRu()).isEqualTo("Какое слово?");
        assertThat(question.getExplanationRu()).isEqualTo("Своё объяснение");
        assertThat(question.optionTexts(Lang.RU))
                .containsExactly("статический", "финальный", "abstract", "приватный");
        assertThat(topic.getTitle()).isEqualTo("Java Basics");
        assertThat(question.getPrompt()).isEqualTo("Which keyword?");
        verify(topics).save(topic);
        verify(questions).save(question);
    }

    @Test
    void shouldReturnZeroWhenRussianFieldsAreAlreadyFilled() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts", "Основы Java", "Ключевые концепции");
        Question question = new Question(topic, "Which keyword?", "Какое слово?", 1,
                "Because B.", "Потому что B.",
                List.of(new QuestionOption("static", "статический"),
                        new QuestionOption("final", "финальный"),
                        new QuestionOption("abstract", null),
                        new QuestionOption("private", "приватный")));
        when(topics.findBySlug("java")).thenReturn(Optional.of(topic));
        when(questions.findByTopicSlugOrderByIdAsc("java")).thenReturn(List.of(question));
        ContentSeeder seeder = new ContentSeeder(topics, questions, CUSTOM_STARTER);

        int filled = seeder.fillMissingRussian();

        assertThat(filled).isZero();
        verify(topics, never()).save(any(Topic.class));
        verify(questions, never()).save(any(Question.class));
    }

    @Test
    void shouldReturnZeroWhenFillingRunsASecondTimeOnTheRealStarterContent() {
        Map<String, Topic> topicsBySlug = new HashMap<>();
        Map<String, List<Question>> questionsBySlug = new HashMap<>();
        for (StarterTopic st : StarterContent.TOPICS) {
            // Simulate an existing database from before T8: no Russian text at all.
            Topic topic = new Topic(st.slug(), st.title(), st.description(), null, null);
            topicsBySlug.put(st.slug(), topic);
            List<Question> existing = st.questions().stream()
                    .map(sq -> new Question(topic, sq.prompt(), null, sq.correctIndex(), sq.explanation(), null,
                            sq.options().stream().map(o -> new QuestionOption(o.text(), null)).toList()))
                    .toList();
            questionsBySlug.put(st.slug(), existing);
        }
        when(topics.findBySlug(anyString())).thenAnswer(inv -> Optional.ofNullable(topicsBySlug.get(inv.getArgument(0))));
        when(questions.findByTopicSlugOrderByIdAsc(anyString()))
                .thenAnswer(inv -> questionsBySlug.getOrDefault(inv.getArgument(0), List.of()));
        ContentSeeder seeder = new ContentSeeder(topics, questions);

        int firstRun = seeder.fillMissingRussian();
        int secondRun = seeder.fillMissingRussian();

        assertThat(firstRun).isPositive();
        assertThat(secondRun).isZero();
        for (StarterTopic st : StarterContent.TOPICS) {
            assertThat(topicsBySlug.get(st.slug()).getTitleRu()).isEqualTo(st.titleRu());
        }
    }

    @Test
    void shouldSkipQuestionWhenItsOptionCountDiffersFromStarterData() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts", "Основы Java", "Ключевые концепции");
        // Three options in the database, four in the starter data.
        Question question = new Question(topic, "Which keyword?", null, 1, "Because B.", null,
                List.of(new QuestionOption("static", null),
                        new QuestionOption("final", null),
                        new QuestionOption("abstract", null)));
        when(topics.findBySlug("java")).thenReturn(Optional.of(topic));
        when(questions.findByTopicSlugOrderByIdAsc("java")).thenReturn(List.of(question));
        ContentSeeder seeder = new ContentSeeder(topics, questions, CUSTOM_STARTER);

        int filled = seeder.fillMissingRussian();

        assertThat(filled).isZero();
        assertThat(question.getPromptRu()).isNull();
        assertThat(question.getExplanationRu()).isNull();
        verify(questions, never()).save(any(Question.class));
    }

    @Test
    void shouldMatchStarterQuestionsByExactEnglishPromptOnly() {
        Topic topic = new Topic("java", "Java Basics", "Core concepts", "Основы Java", "Ключевые концепции");
        // A question added by someone else: its prompt differs from the starter prompt, so it is not touched.
        Question custom = new Question(topic, "A different question?", null, 0, "Custom.", null,
                List.of(new QuestionOption("a", null),
                        new QuestionOption("b", null),
                        new QuestionOption("c", null),
                        new QuestionOption("d", null)));
        when(topics.findBySlug("java")).thenReturn(Optional.of(topic));
        when(questions.findByTopicSlugOrderByIdAsc("java")).thenReturn(List.of(custom));
        ContentSeeder seeder = new ContentSeeder(topics, questions, CUSTOM_STARTER);

        int filled = seeder.fillMissingRussian();

        assertThat(filled).isZero();
        assertThat(custom.getPromptRu()).isNull();
        verify(questions, never()).save(any(Question.class));
    }
}

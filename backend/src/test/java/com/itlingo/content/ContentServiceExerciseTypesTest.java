package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.itlingo.content.ContentService.AnswerKey;
import com.itlingo.content.ContentService.IndexPair;
import com.itlingo.content.ContentService.PairGrade;
import com.itlingo.content.ContentService.QuestionView;
import com.itlingo.content.ContentService.TopicQuestionView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

// ADR 0008 views and grading. Repositories are mocks; entities are built in memory.
@ExtendWith(MockitoExtension.class)
class ContentServiceExerciseTypesTest {

    private static final Topic TOPIC = new Topic("english", "English", "Words");

    private static final List<QuestionPair> PAIRS = List.of(
            new QuestionPair("deploy", "развернуть"),
            new QuestionPair("merge", "слить"),
            new QuestionPair("commit", "зафиксировать"),
            new QuestionPair("branch", "ветка"));

    @Mock
    private CourseRepository courses;

    @Mock
    private TopicRepository topics;

    @Mock
    private QuestionRepository questions;

    @Mock
    private FlashcardRepository flashcards;

    private ContentService service;

    @BeforeEach
    void setUp() {
        service = new ContentService(courses, topics, questions, flashcards);
    }

    private static <T extends Question> T withId(T question, long id) {
        ReflectionTestUtils.setField(question, "id", id);
        return question;
    }

    private static Question wordBank(long id) {
        return withId(Question.wordBank(TOPIC, "Я исправил баг.", TranslationDirection.RU_EN, "Past simple.",
                "Прошедшее время.", List.of("I fixed the bug.", "I have fixed the bug."), List.of("fix", "bugs")),
                id);
    }

    private static Question transcribe(long id) {
        return withId(Question.transcribe(TOPIC, "Type what you hear", "Напишите, что услышали",
                "The build is green.", "Green.", "Зелёный.", List.of("The build is green.", "Build is green, yes.")),
                id);
    }

    private static final long SEED = 0x5EED_1234_ABCDL;

    private static Question match(long id) {
        return match(id, SEED);
    }

    private static Question match(long id, long seed) {
        Question q = withId(Question.match(TOPIC, "Match the pairs", "Сопоставьте пары", "Verbs.", "Глаголы.",
                PAIRS), id);
        q.assignShuffleSeedIfMissing(seed);
        return q;
    }



    /** The answer that pairs every shown left item with its partner in the shown right list. */
    private static List<IndexPair> rightAnswer(QuestionView view) {
        List<IndexPair> answer = new ArrayList<>();
        for (int l = 0; l < view.left().size(); l++) {
            String left = view.left().get(l);
            String partner = PAIRS.stream().filter(p -> p.getLeft().equals(left)).findFirst().orElseThrow().getRight();
            answer.add(new IndexPair(l, view.right().indexOf(partner)));
        }
        return answer;
    }

    private QuestionView viewOf(Question q) {
        when(topics.findBySlug("english")).thenReturn(Optional.of(TOPIC));
        when(questions.findByTopicSlugOrderByIdAsc("english")).thenReturn(List.of(q));
        return service.listQuestions("english", Lang.RU).orElseThrow().get(0);
    }

    // --- views ---

    @Test
    void shouldSendTheWholeBankShuffledWithoutDecoyFlagsOrAcceptedAnswers() throws Exception {
        QuestionView view = viewOf(wordBank(11L));

        assertThat(view.type()).isEqualTo(QuestionType.WORD_BANK);
        assertThat(view.direction()).isEqualTo(TranslationDirection.RU_EN);
        assertThat(view.prompt()).isEqualTo("Я исправил баг.");
        assertThat(view.options()).isEmpty();
        assertThat(view.left()).isEmpty();
        assertThat(view.right()).isEmpty();
        assertThat(view.bank()).containsExactlyInAnyOrder("I", "fixed", "the", "bug", "fix", "bugs");
        assertThat(view.bank()).isNotEqualTo(List.of("I", "fixed", "the", "bug", "fix", "bugs"));
        String json = new ObjectMapper().writeValueAsString(view);
        assertThat(json).doesNotContain("correct").doesNotContain("decoy").doesNotContain("I fixed the bug")
                .doesNotContain("have");
    }

    @Test
    void shouldSendTranscribeWithAudioTextButWithoutOtherAcceptedAnswers() throws Exception {
        QuestionView view = viewOf(transcribe(12L));

        assertThat(view.type()).isEqualTo(QuestionType.TRANSCRIBE);
        assertThat(view.prompt()).isEqualTo("Напишите, что услышали");
        assertThat(view.audioText()).isEqualTo("The build is green.");
        assertThat(view.options()).isEmpty();
        assertThat(view.bank()).isEmpty();
        assertThat(new ObjectMapper().writeValueAsString(view)).doesNotContain("Build is green, yes");
    }

    @Test
    void shouldSendMatchSidesShuffledWithoutPairing() throws Exception {
        QuestionView view = viewOf(match(13L));

        assertThat(view.type()).isEqualTo(QuestionType.MATCH);
        assertThat(view.left()).containsExactlyInAnyOrder("deploy", "merge", "commit", "branch");
        assertThat(view.right()).containsExactlyInAnyOrder("развернуть", "слить", "зафиксировать", "ветка");
        for (int i = 0; i < PAIRS.size(); i++) {
            String left = view.left().get(i);
            String partner = PAIRS.stream().filter(p -> p.getLeft().equals(left)).findFirst().orElseThrow().getRight();
            assertThat(view.right().get(i)).as("position %d", i).isNotEqualTo(partner);
        }
        String json = new ObjectMapper().writeValueAsString(view);
        assertThat(json).doesNotContain("pairs").doesNotContain("left_text").doesNotContain("correct");
    }

    @Test
    void shouldIncludeBankAndSidesInMistakeViews() {
        when(questions.findWithTopicByIdIn(List.of(11L, 13L))).thenReturn(List.of(wordBank(11L), match(13L)));

        List<TopicQuestionView> result = service.listQuestionsWithTopic(List.of(11L, 13L), Lang.EN);

        assertThat(result.get(0).bank()).hasSize(6);
        assertThat(result.get(0).topicSlug()).isEqualTo("english");
        assertThat(result.get(1).left()).hasSize(4);
        assertThat(result.get(1).right()).hasSize(4);
        // Mistake views show the same shuffle as the lesson, so a MATCH answer from either is graded the same.
        when(topics.findBySlug("english")).thenReturn(Optional.of(TOPIC));
        when(questions.findByTopicSlugOrderByIdAsc("english")).thenReturn(List.of(match(13L)));
        QuestionView lessonView = service.listQuestions("english", Lang.EN).orElseThrow().get(0);
        assertThat(result.get(1).left()).isEqualTo(lessonView.left());
        assertThat(result.get(1).right()).isEqualTo(lessonView.right());
    }

    // --- answer key and grading ---

    @Test
    void shouldReturnThePairCountInTheAnswerKeyOfAMatchQuestion() {
        when(questions.findById(13L)).thenReturn(Optional.of(match(13L)));
        when(questions.findById(11L)).thenReturn(Optional.of(wordBank(11L)));

        assertThat(service.findAnswerKey(13L, Lang.RU))
                .contains(new AnswerKey(-1, "Глаголы.", 0, QuestionType.MATCH, 4));
        assertThat(service.findAnswerKey(11L, Lang.EN))
                .contains(new AnswerKey(-1, "Past simple.", 0, QuestionType.WORD_BANK, 0));
    }

    @Test
    void shouldGradeAllRightPairsAsCorrectWithFullScore() {
        QuestionView view = viewOf(match(13L));
        when(questions.findById(13L)).thenReturn(Optional.of(match(13L)));

        assertThat(service.gradePairs(13L, rightAnswer(view))).contains(new PairGrade(100, true));
    }

    @Test
    void shouldGradeOneSwappedPairAsWrongWithPartialScore() {
        QuestionView view = viewOf(match(13L));
        when(questions.findById(13L)).thenReturn(Optional.of(match(13L)));
        List<IndexPair> answer = new ArrayList<>(rightAnswer(view));
        // Swap the right items of the first two pairs: two of four pairs are now wrong.
        IndexPair a = answer.get(0);
        IndexPair b = answer.get(1);
        answer.set(0, new IndexPair(a.left(), b.right()));
        answer.set(1, new IndexPair(b.left(), a.right()));

        assertThat(service.gradePairs(13L, answer)).contains(new PairGrade(50, false));
    }

    @Test
    void shouldGradeAMissingPairAsWrongEvenWhenTheOthersAreRight() {
        QuestionView view = viewOf(match(13L));
        when(questions.findById(13L)).thenReturn(Optional.of(match(13L)));

        List<IndexPair> threeOfFour = rightAnswer(view).subList(0, 3);

        assertThat(service.gradePairs(13L, threeOfFour)).contains(new PairGrade(75, false));
    }

    @Test
    void shouldNotGradePairsOfAQuestionThatIsNotMatch() {
        when(questions.findById(11L)).thenReturn(Optional.of(wordBank(11L)));
        when(questions.findById(99L)).thenReturn(Optional.empty());

        assertThat(service.gradePairs(11L, List.of(new IndexPair(0, 0)))).isEmpty();
        assertThat(service.gradePairs(99L, List.of(new IndexPair(0, 0)))).isEmpty();
    }

    @Test
    void shouldGradeAWordBankAnswerWithTheTextGraderSoUnusedDecoysDoNotMatter() {
        when(questions.findById(11L)).thenReturn(Optional.of(wordBank(11L)));

        ContentService.TextGrade right = service.gradeText(11L, "I fixed the bug").orElseThrow();
        ContentService.TextGrade withDecoy = service.gradeText(11L, "I fix the bugs").orElseThrow();

        assertThat(right.passed()).isTrue();
        assertThat(right.score()).isEqualTo(100);
        assertThat(right.expected()).isEqualTo("I fixed the bug.");
        assertThat(withDecoy.passed()).isFalse();
    }

    @Test
    void shouldGradeATranscribeAnswerAgainstItsAcceptedAnswers() {
        when(questions.findById(12L)).thenReturn(Optional.of(transcribe(12L)));

        assertThat(service.gradeText(12L, "the build is green").orElseThrow().passed()).isTrue();
        assertThat(service.gradeText(12L, "the bill is clean").orElseThrow().passed()).isFalse();
    }

    @Test
    void shouldNotGradeTextOfAMatchQuestion() {
        when(questions.findById(13L)).thenReturn(Optional.of(match(13L)));

        assertThat(service.gradeText(13L, "deploy")).isEmpty();
    }

    // --- secret shuffle seed (review of F1) ---

    private List<List<String>> sidesOf(Question q) {
        when(topics.findBySlug("english")).thenReturn(Optional.of(TOPIC));
        when(questions.findByTopicSlugOrderByIdAsc("english")).thenReturn(List.of(q));
        QuestionView view = service.listQuestions("english", Lang.EN).orElseThrow().get(0);
        return List.of(view.left(), view.right());
    }

    @Test
    void shouldShowDifferentOrdersForTheSameIdAndSizeWithDifferentSeeds() {
        List<List<String>> a = sidesOf(match(13L, 1L));
        List<List<String>> b = sidesOf(match(13L, 2L));
        List<List<String>> c = sidesOf(match(13L, 3L));

        // Same id and pair count; only the secret seed differs.
        assertThat(java.util.Set.of(a, b, c)).hasSizeGreaterThan(1);
    }

    @Test
    void shouldNotDeriveTheOrderFromTheIdSoAKnownIdRevealsNothing() {
        // The order follows the seed alone: other ids with the same seed show the same order, and the order
        // for a known id changes with the (unknown) seed.
        assertThat(sidesOf(match(1L, SEED))).isEqualTo(sidesOf(match(999L, SEED)));
        java.util.Set<List<List<String>>> ordersForId13 = new java.util.HashSet<>();
        for (long seed = 100; seed < 110; seed++) {
            ordersForId13.add(sidesOf(match(13L, seed)));
        }
        assertThat(ordersForId13).hasSizeGreaterThan(3);
    }

    @Test
    void shouldGradeWithTheStoredSeedSoTheShownOrderMapsBack() {
        Question seeded = match(13L, -42L);
        QuestionView view = viewOf(seeded);
        when(questions.findById(13L)).thenReturn(Optional.of(seeded));

        assertThat(service.gradePairs(13L, rightAnswer(view))).contains(new PairGrade(100, true));
    }

    @Test
    void shouldNeverSendTheSeedInAView() throws Exception {
        String json = new ObjectMapper().writeValueAsString(viewOf(match(13L, 987654321L)));

        assertThat(json).doesNotContain("seed").doesNotContain("987654321");
        assertThat(Arrays.stream(QuestionView.class.getRecordComponents()).map(c -> c.getName()))
                .doesNotContain("shuffleSeed");
    }
}

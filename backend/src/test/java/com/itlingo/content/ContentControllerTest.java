package com.itlingo.content;

import com.itlingo.content.ContentService.FlashcardView;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.itlingo.auth.security.JwtUtil;
import com.itlingo.auth.security.SecurityConfig;
import com.itlingo.auth.security.UserDetailsServiceImpl;
import com.itlingo.content.ContentService.CourseView;
import com.itlingo.content.ContentService.QuestionView;
import com.itlingo.content.ContentService.TopicView;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

// Slice test: the real SecurityConfig and JwtAuthFilter run; JwtUtil and UserDetailsServiceImpl are mocks.
// Anonymous requests reach these public endpoints because GET /api/topics/** and GET /api/courses are
// permitted; no test sends a token.
@WebMvcTest(ContentController.class)
@Import(SecurityConfig.class)
class ContentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ContentService contentService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void shouldReturnTopicsInEnglishWhenLangIsOmitted() throws Exception {
        when(contentService.listTopics(Lang.EN))
                .thenReturn(List.of(new TopicView("java", "Java Basics", "Core concepts")));

        mockMvc.perform(get("/api/topics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").value("java"))
                .andExpect(jsonPath("$[0].title").value("Java Basics"))
                .andExpect(jsonPath("$[0].description").value("Core concepts"));
        verify(contentService).listTopics(Lang.EN);
    }

    @Test
    void shouldReturnTopicsInRussianWhenLangIsRu() throws Exception {
        when(contentService.listTopics(Lang.RU))
                .thenReturn(List.of(new TopicView("java", "Основы Java", "Ключевые концепции")));

        mockMvc.perform(get("/api/topics").param("lang", "ru"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Основы Java"));
        verify(contentService).listTopics(Lang.RU);
    }

    @Test
    void shouldReturnTopicsInEnglishWhenLangIsUnknown() throws Exception {
        when(contentService.listTopics(Lang.EN))
                .thenReturn(List.of(new TopicView("java", "Java Basics", "Core concepts")));

        mockMvc.perform(get("/api/topics").param("lang", "xx"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Java Basics"));
        verify(contentService).listTopics(Lang.EN);
    }

    @Test
    void shouldReturnTopicJsonWithoutPasswordOrTokenFields() throws Exception {
        when(contentService.listTopics(Lang.EN))
                .thenReturn(List.of(new TopicView("java", "Java Basics", "Core concepts")));

        MvcResult result = mockMvc.perform(get("/api/topics"))
                .andExpect(status().isOk())
                .andReturn();

        String body = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(body).doesNotContain("password").doesNotContain("token");
    }

    @Test
    void shouldReturnQuestionsWithLocalizedPromptAndOptionsWhenLangIsRu() throws Exception {
        when(contentService.listQuestions("java", Lang.RU)).thenReturn(Optional.of(List.of(
                new QuestionView(7L, "Какое слово?", List.of("статический", "финальный")))));

        mockMvc.perform(get("/api/topics/java/questions").param("lang", "ru"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].prompt").value("Какое слово?"))
                .andExpect(jsonPath("$[0].options[0]").value("статический"))
                .andExpect(jsonPath("$[0].options[1]").value("финальный"));
        verify(contentService).listQuestions("java", Lang.RU);
    }

    @Test
    void shouldNeverReturnCorrectIndexOrExplanationBeforeAnAnswerIsSubmitted() throws Exception {
        when(contentService.listQuestions("java", Lang.EN)).thenReturn(Optional.of(List.of(
                new QuestionView(7L, "Which keyword?", List.of("static", "final")))));

        MvcResult result = mockMvc.perform(get("/api/topics/java/questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].correctIndex").doesNotExist())
                .andExpect(jsonPath("$[0].explanation").doesNotExist())
                .andReturn();

        String body = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(body).doesNotContain("correctIndex").doesNotContain("explanation");
    }

    @Test
    void shouldDefaultQuestionsToEnglishWhenLangIsOmitted() throws Exception {
        when(contentService.listQuestions("java", Lang.EN)).thenReturn(Optional.of(List.of()));

        mockMvc.perform(get("/api/topics/java/questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
        verify(contentService).listQuestions("java", Lang.EN);
    }

    @Test
    void shouldReturnQuestionsInEnglishWhenLangIsUnknown() throws Exception {
        when(contentService.listQuestions("java", Lang.EN)).thenReturn(Optional.of(List.of(
                new QuestionView(7L, "Which keyword?", List.of("static", "final")))));

        mockMvc.perform(get("/api/topics/java/questions").param("lang", "de"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].prompt").value("Which keyword?"));
        verify(contentService).listQuestions("java", Lang.EN);
    }

    @Test
    void shouldReturn404WhenTopicSlugIsUnknown() throws Exception {
        when(contentService.listQuestions("missing", Lang.EN)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/topics/missing/questions"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnCoursesWithKindWithoutATokenWhenLangIsRu() throws Exception {
        when(contentService.listCourses(Lang.RU)).thenReturn(List.of(
                new CourseView("java", "Java", CourseKind.PROGRAMMING),
                new CourseView("english-it", "Английский для IT", CourseKind.LANGUAGE)));

        mockMvc.perform(get("/api/courses").param("lang", "ru"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].slug").value("java"))
                .andExpect(jsonPath("$[0].kind").value("PROGRAMMING"))
                .andExpect(jsonPath("$[1].slug").value("english-it"))
                .andExpect(jsonPath("$[1].title").value("Английский для IT"))
                .andExpect(jsonPath("$[1].kind").value("LANGUAGE"));
        verify(contentService).listCourses(Lang.RU);
    }

    @Test
    void shouldDefaultCoursesToEnglishWhenLangIsOmitted() throws Exception {
        when(contentService.listCourses(Lang.EN))
                .thenReturn(List.of(new CourseView("english-it", "English for IT", CourseKind.LANGUAGE)));

        mockMvc.perform(get("/api/courses"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("English for IT"));
        verify(contentService).listCourses(Lang.EN);
    }

    @Test
    void shouldReturnTopicsOfACourseWhenCourseIsGiven() throws Exception {
        when(contentService.listTopics(Lang.RU, "java")).thenReturn(Optional.of(List.of(
                new TopicView("java", "Основы Java", "Ядро"),
                new TopicView("git", "Git", "СКВ"))));

        mockMvc.perform(get("/api/topics").param("lang", "ru").param("course", "java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").value("java"))
                .andExpect(jsonPath("$[1].slug").value("git"));
        verify(contentService).listTopics(Lang.RU, "java");
        verify(contentService, never()).listTopics(any(Lang.class));
    }

    @Test
    void shouldReturn404WhenCourseIsUnknown() throws Exception {
        when(contentService.listTopics(Lang.EN, "cobol")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/topics").param("course", "cobol"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnAllTopicsWhenCourseIsBlank() throws Exception {
        when(contentService.listTopics(Lang.EN)).thenReturn(List.of(new TopicView("git", "Git", "VCS")));

        mockMvc.perform(get("/api/topics").param("course", " "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").value("git"));
        verify(contentService, never()).listTopics(any(Lang.class), anyString());
    }

    @Test
    void shouldNotPermitAnonymousWritesToCourses() throws Exception {
        // Only GET is public; any other method needs a token (403 for anonymous, see known debt).
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/courses"))
                .andExpect(status().isForbidden());
    }

    // --- flashcards (ADR 0006): public GET ---

    @Test
    void shouldReturnFlashcardsWithoutATokenInRussian() throws Exception {
        when(contentService.listFlashcards(Lang.RU, "english-it")).thenReturn(Optional.of(List.of(
                new FlashcardView("to-deploy", "to deploy", "развернуть", "We deploy on Friday."),
                new FlashcardView("a-bug", "a bug", "баг", "I found a bug."))));

        mockMvc.perform(get("/api/flashcards").param("lang", "ru").param("course", "english-it"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].slug").value("to-deploy"))
                .andExpect(jsonPath("$[0].term").value("to deploy"))
                .andExpect(jsonPath("$[0].meaning").value("развернуть"))
                .andExpect(jsonPath("$[0].example").value("We deploy on Friday."))
                .andExpect(jsonPath("$[1].slug").value("a-bug"));
    }

    @Test
    void shouldDefaultFlashcardsToEnglishAndTrimTheCourse() throws Exception {
        when(contentService.listFlashcards(Lang.EN, "english-it")).thenReturn(Optional.of(List.of()));

        mockMvc.perform(get("/api/flashcards").param("course", " english-it "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        verify(contentService).listFlashcards(Lang.EN, "english-it");
    }

    @Test
    void shouldReturn404WhenFlashcardCourseIsUnknown() throws Exception {
        when(contentService.listFlashcards(Lang.EN, "cobol")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/flashcards").param("course", "cobol"))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenFlashcardCourseIsMissingOrBlank() throws Exception {
        mockMvc.perform(get("/api/flashcards"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/flashcards").param("course", "  "))
                .andExpect(status().isBadRequest());
        verify(contentService, never()).listFlashcards(any(Lang.class), anyString());
    }

    @Test
    void shouldNotPermitAnonymousWritesToFlashcards() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/flashcards")
                        .param("course", "english-it"))
                .andExpect(status().isForbidden());
    }

    // --- exercise types (ADR 0007) ---

    @Test
    void shouldReturnTypeDirectionAndAudioTextButNoAcceptedAnswers() throws Exception {
        when(contentService.listQuestions("english", Lang.EN)).thenReturn(Optional.of(List.of(
                new QuestionView(7L, "Which keyword?", List.of("static", "final")),
                new QuestionView(8L, "Я исправил баг.", List.of(), QuestionType.TRANSLATE,
                        TranslationDirection.RU_EN, null),
                new QuestionView(9L, "What is blocked?", List.of("Build", "Nothing"), QuestionType.LISTEN, null,
                        "The build is blocked."))));

        String body = mockMvc.perform(get("/api/topics/english/questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("CHOICE"))
                .andExpect(jsonPath("$[1].type").value("TRANSLATE"))
                .andExpect(jsonPath("$[1].direction").value("RU_EN"))
                .andExpect(jsonPath("$[1].options.length()").value(0))
                .andExpect(jsonPath("$[2].type").value("LISTEN"))
                .andExpect(jsonPath("$[2].audioText").value("The build is blocked."))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(body).doesNotContain("acceptedAnswers").doesNotContain("correctIndex");
    }
}

package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.itlingo.auth.security.JwtUtil;
import com.itlingo.auth.security.SecurityConfig;
import com.itlingo.auth.security.UserDetailsServiceImpl;
import com.itlingo.content.ContentService.QuestionView;
import com.itlingo.content.ContentService.TopicView;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

// Slice test: the real SecurityConfig and JwtAuthFilter run; JwtUtil and UserDetailsServiceImpl are mocks.
// Anonymous requests reach these public endpoints because they are permitted for GET /api/topics/**.
@WebMvcTest(ContentController.class)
@Import(SecurityConfig.class)
class ContentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ContentService contentService;

    @MockBean
    private JwtUtil jwtUtil;

    @MockBean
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
}

package com.itlingo.progress;

import com.itlingo.content.ContentService;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.itlingo.auth.security.JwtUtil;
import com.itlingo.auth.security.SecurityConfig;
import com.itlingo.auth.security.UserDetailsServiceImpl;
import com.itlingo.content.Lang;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.server.ResponseStatusException;

// Slice test with the real SecurityConfig and JwtAuthFilter. JwtUtil and UserDetailsServiceImpl are mocks,
// so a "valid" Bearer token is simulated by stubbing them. spring-security-test is not on the classpath,
// so @WithMockUser is not used.
@WebMvcTest(ProgressController.class)
@Import(SecurityConfig.class)
class ProgressControllerTest {

    private static final String USER = "user-1";
    private static final String VALID_TOKEN = "valid-token";
    private static final String VALID_BODY = "{\"questionId\":1,\"selectedIndex\":2}";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProgressService progressService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    /** Makes the mocked JWT chain accept {@link #VALID_TOKEN} as belonging to {@link #USER}. */
    private void givenValidTokenForUser() {
        when(jwtUtil.isTokenValid(VALID_TOKEN)).thenReturn(true);
        when(jwtUtil.extractUserId(VALID_TOKEN)).thenReturn(USER);
        when(userDetailsService.loadUserByUsername(USER))
                .thenReturn(User.withUsername(USER).password("unused").roles("USER").build());
    }

    private static MockHttpServletRequestBuilder postAnswer(String body) {
        return post("/api/answers").contentType(MediaType.APPLICATION_JSON).content(body);
    }

    private static MockHttpServletRequestBuilder authorized(MockHttpServletRequestBuilder builder) {
        return builder.header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN);
    }

    @Test
    void shouldReturn200WithAnswerResultWhenRequestIsValid() throws Exception {
        givenValidTokenForUser();
        when(progressService.submitAnswer(USER, 1L, 2, Lang.EN))
                .thenReturn(new ProgressService.AnswerResult(true, 2, "Because C.", 10, 10, 1));

        mockMvc.perform(authorized(postAnswer(VALID_BODY)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(true))
                .andExpect(jsonPath("$.correctIndex").value(2))
                .andExpect(jsonPath("$.explanation").value("Because C."))
                .andExpect(jsonPath("$.xpGained").value(10))
                .andExpect(jsonPath("$.totalXp").value(10))
                .andExpect(jsonPath("$.streakDays").value(1));
    }

    @Test
    void shouldPassUserIdFromTokenAndRussianLangThroughToServiceWhenLangIsRu() throws Exception {
        givenValidTokenForUser();
        when(progressService.submitAnswer(USER, 1L, 2, Lang.RU))
                .thenReturn(new ProgressService.AnswerResult(true, 2, "Потому что C.", 10, 10, 1));

        mockMvc.perform(authorized(post("/api/answers").param("lang", "ru")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.explanation").value("Потому что C."));
        verify(progressService).submitAnswer(USER, 1L, 2, Lang.RU);
    }

    @Test
    void shouldPassEnglishLangToServiceWhenLangIsUnknown() throws Exception {
        givenValidTokenForUser();
        when(progressService.submitAnswer(USER, 1L, 2, Lang.EN))
                .thenReturn(new ProgressService.AnswerResult(false, 2, "Because C.", 0, 0, 0));

        mockMvc.perform(authorized(post("/api/answers").param("lang", "xx")
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_BODY)))
                .andExpect(status().isOk());
        verify(progressService).submitAnswer(USER, 1L, 2, Lang.EN);
    }

    // Known debt (CLAUDE.md): unauthenticated requests get 403, not 401. Update this test when that changes.
    @Test
    void shouldReturn403WhenAnswerIsPostedWithoutAuthentication() throws Exception {
        mockMvc.perform(postAnswer(VALID_BODY))
                .andExpect(status().isForbidden());
        verify(progressService, never()).submitAnswer(anyString(), anyLong(), anyInt(), any());
    }

    @Test
    void shouldReturn403WhenBearerTokenIsInvalid() throws Exception {
        when(jwtUtil.isTokenValid("not-a-real-token")).thenReturn(false);

        mockMvc.perform(postAnswer(VALID_BODY).header(HttpHeaders.AUTHORIZATION, "Bearer not-a-real-token"))
                .andExpect(status().isForbidden());
        verify(progressService, never()).submitAnswer(anyString(), anyLong(), anyInt(), any());
    }

    @Test
    void shouldReturn400WhenQuestionIdIsMissing() throws Exception {
        givenValidTokenForUser();

        mockMvc.perform(authorized(postAnswer("{\"selectedIndex\":1}")))
                .andExpect(status().isBadRequest());
        verify(progressService, never()).submitAnswer(anyString(), anyLong(), anyInt(), any());
    }

    @Test
    void shouldReturn400WhenSelectedIndexIsMissing() throws Exception {
        givenValidTokenForUser();

        mockMvc.perform(authorized(postAnswer("{\"questionId\":1}")))
                .andExpect(status().isBadRequest());
        verify(progressService, never()).submitAnswer(anyString(), anyLong(), anyInt(), any());
    }

    @Test
    void shouldReturn400WhenSelectedIndexIsNegative() throws Exception {
        givenValidTokenForUser();

        mockMvc.perform(authorized(postAnswer("{\"questionId\":1,\"selectedIndex\":-1}")))
                .andExpect(status().isBadRequest());
        verify(progressService, never()).submitAnswer(anyString(), anyLong(), anyInt(), any());
    }

    @Test
    void shouldReturn400WhenBodyIsMalformedJson() throws Exception {
        givenValidTokenForUser();

        mockMvc.perform(authorized(postAnswer("{not json")))
                .andExpect(status().isBadRequest());
        verify(progressService, never()).submitAnswer(anyString(), anyLong(), anyInt(), any());
    }

    @Test
    void shouldReturn400WhenSelectedIndexIsOutOfRange() throws Exception {
        givenValidTokenForUser();
        when(progressService.submitAnswer(USER, 1L, 9, Lang.EN))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "Selected option is out of range"));

        mockMvc.perform(authorized(postAnswer("{\"questionId\":1,\"selectedIndex\":9}")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn404WhenQuestionDoesNotExist() throws Exception {
        givenValidTokenForUser();
        when(progressService.submitAnswer(USER, 999L, 0, Lang.EN))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Question not found"));

        mockMvc.perform(authorized(postAnswer("{\"questionId\":999,\"selectedIndex\":0}")))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnStatsForAuthenticatedUser() throws Exception {
        givenValidTokenForUser();
        when(progressService.getStats(USER)).thenReturn(new ProgressService.StatsView(30, 2));

        mockMvc.perform(authorized(get("/api/me/stats")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.xp").value(30))
                .andExpect(jsonPath("$.streakDays").value(2));
    }

    @Test
    void shouldReturn403WhenStatsAreRequestedWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/me/stats"))
                .andExpect(status().isForbidden());
        verify(progressService, never()).getStats(anyString());
    }

    @Test
    void shouldReturnPerTopicProgressForAuthenticatedUser() throws Exception {
        givenValidTokenForUser();
        when(progressService.topicProgress(USER)).thenReturn(List.of(
                new TopicProgressView("git", 3, 1),
                new TopicProgressView("java", 2, 2)));

        mockMvc.perform(authorized(get("/api/me/progress")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].slug").value("git"))
                .andExpect(jsonPath("$[0].total").value(3))
                .andExpect(jsonPath("$[0].correct").value(1))
                .andExpect(jsonPath("$[1].slug").value("java"))
                .andExpect(jsonPath("$[1].total").value(2))
                .andExpect(jsonPath("$[1].correct").value(2));
    }

    // Known debt (CLAUDE.md): unauthenticated requests get 403, not 401. Update this test when that changes.
    @Test
    void shouldReturn403WhenProgressIsRequestedWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/me/progress"))
                .andExpect(status().isForbidden());
        verify(progressService, never()).topicProgress(anyString());
    }

    // --- mistakes (ADR 0006) ---

    @Test
    void shouldReturnMistakesWithoutCorrectAnswerForAuthenticatedUser() throws Exception {
        givenValidTokenForUser();
        when(progressService.mistakes(USER, Lang.RU, "java")).thenReturn(List.of(
                new ContentService.TopicQuestionView(7L, "Какое слово?", List.of("static", "final"), "java")));

        String body = mockMvc.perform(authorized(get("/api/me/mistakes").param("lang", "ru")
                        .param("course", " java ")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].prompt").value("Какое слово?"))
                .andExpect(jsonPath("$[0].options[1]").value("final"))
                .andExpect(jsonPath("$[0].topicSlug").value("java"))
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        org.assertj.core.api.Assertions.assertThat(body)
                .doesNotContain("correctIndex").doesNotContain("explanation");
    }

    @Test
    void shouldPassNullCourseWhenMistakesCourseIsMissingOrBlank() throws Exception {
        givenValidTokenForUser();
        when(progressService.mistakes(USER, Lang.EN, null)).thenReturn(List.of());

        mockMvc.perform(authorized(get("/api/me/mistakes"))).andExpect(status().isOk());
        mockMvc.perform(authorized(get("/api/me/mistakes").param("course", " "))).andExpect(status().isOk());
        verify(progressService, org.mockito.Mockito.times(2)).mistakes(USER, Lang.EN, null);
    }

    @Test
    void shouldReturn404WhenMistakesCourseIsUnknown() throws Exception {
        givenValidTokenForUser();
        when(progressService.mistakes(USER, Lang.EN, "cobol"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));

        mockMvc.perform(authorized(get("/api/me/mistakes").param("course", "cobol")))
                .andExpect(status().isNotFound());
    }

    // Known debt (CLAUDE.md): unauthenticated requests get 403, not 401. Update this test when that changes.
    @Test
    void shouldReturn403WhenMistakesAreRequestedWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/me/mistakes"))
                .andExpect(status().isForbidden());
        verify(progressService, never()).mistakes(anyString(), any(), any());
    }

    // --- text answers (ADR 0007) ---

    @Test
    void shouldSubmitTextAnswerAndReturnScoreAndExpected() throws Exception {
        givenValidTokenForUser();
        when(progressService.submitTextAnswer(USER, 5L, "I fixed a bug", Lang.RU))
                .thenReturn(new ProgressService.AnswerResult(true, -1, "Прошедшее время.", 10, 10, 1, 100,
                        "I fixed a bug.", true));

        mockMvc.perform(authorized(post("/api/answers").param("lang", "ru").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"questionId\":5,\"text\":\"I fixed a bug\"}")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(true))
                .andExpect(jsonPath("$.correctIndex").value(-1))
                .andExpect(jsonPath("$.score").value(100))
                .andExpect(jsonPath("$.expected").value("I fixed a bug."))
                .andExpect(jsonPath("$.articleOnly").value(true));
        verify(progressService, never()).submitAnswer(anyString(), anyLong(), anyInt(), any());
    }

    @Test
    void shouldReturnNullScoreAndExpectedForOptionAnswers() throws Exception {
        givenValidTokenForUser();
        when(progressService.submitAnswer(USER, 1L, 2, Lang.EN))
                .thenReturn(new ProgressService.AnswerResult(true, 2, "Because C.", 10, 10, 1));

        mockMvc.perform(authorized(postAnswer(VALID_BODY)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").isEmpty())
                .andExpect(jsonPath("$.expected").isEmpty())
                .andExpect(jsonPath("$.articleOnly").value(false));
        verify(progressService, never()).submitTextAnswer(anyString(), anyLong(), anyString(), any());
    }

    @Test
    void shouldReturn400WhenBothSelectedIndexAndTextAreGiven() throws Exception {
        givenValidTokenForUser();

        mockMvc.perform(authorized(postAnswer("{\"questionId\":5,\"selectedIndex\":0,\"text\":\"x\"}")))
                .andExpect(status().isBadRequest());
        verify(progressService, never()).submitAnswer(anyString(), anyLong(), anyInt(), any());
        verify(progressService, never()).submitTextAnswer(anyString(), anyLong(), anyString(), any());
    }

    @Test
    void shouldReturn400WhenTextIsBlankOrEmpty() throws Exception {
        givenValidTokenForUser();

        mockMvc.perform(authorized(postAnswer("{\"questionId\":5,\"text\":\"   \"}")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(authorized(postAnswer("{\"questionId\":5,\"text\":\"\"}")))
                .andExpect(status().isBadRequest());
        verify(progressService, never()).submitTextAnswer(anyString(), anyLong(), anyString(), any());
    }

    @Test
    void shouldReturn400WhenTextIsLongerThan500Characters() throws Exception {
        givenValidTokenForUser();

        mockMvc.perform(authorized(postAnswer("{\"questionId\":5,\"text\":\"" + "a".repeat(501) + "\"}")))
                .andExpect(status().isBadRequest());
        verify(progressService, never()).submitTextAnswer(anyString(), anyLong(), anyString(), any());
    }

    @Test
    void shouldReturn400WhenTextIsSentToAChoiceQuestion() throws Exception {
        givenValidTokenForUser();
        when(progressService.submitTextAnswer(USER, 1L, "final", Lang.EN))
                .thenThrow(new ResponseStatusException(HttpStatus.BAD_REQUEST, "This question needs an option index"));

        mockMvc.perform(authorized(postAnswer("{\"questionId\":1,\"text\":\"final\"}")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnTypeFieldsInMistakes() throws Exception {
        givenValidTokenForUser();
        when(progressService.mistakes(USER, Lang.EN, null)).thenReturn(List.of(
                new ContentService.TopicQuestionView(8L, "Я исправил баг.", List.of(), "english",
                        com.itlingo.content.QuestionType.TRANSLATE,
                        com.itlingo.content.TranslationDirection.RU_EN, null)));

        mockMvc.perform(authorized(get("/api/me/mistakes")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("TRANSLATE"))
                .andExpect(jsonPath("$[0].direction").value("RU_EN"))
                .andExpect(jsonPath("$[0].options.length()").value(0));
    }
}

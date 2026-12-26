package com.itlingo.progress;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.itlingo.auth.security.JwtUtil;
import com.itlingo.auth.security.SecurityConfig;
import com.itlingo.auth.security.UserDetailsServiceImpl;
import com.itlingo.content.ContentService.IndexPair;
import com.itlingo.content.Lang;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

// MATCH answers (ADR 0008) through the real SecurityConfig; JWT parts are mocks as in ProgressControllerTest.
@WebMvcTest(ProgressController.class)
@Import(SecurityConfig.class)
class ProgressControllerPairAnswerTest {

    private static final String USER = "user-1";
    private static final String VALID_TOKEN = "valid-token";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProgressService progressService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    private void givenValidTokenForUser() {
        when(jwtUtil.isTokenValid(VALID_TOKEN)).thenReturn(true);
        when(jwtUtil.extractUserId(VALID_TOKEN)).thenReturn(USER);
        when(userDetailsService.loadUserByUsername(USER))
                .thenReturn(User.withUsername(USER).password("unused").roles("USER").build());
    }

    private static MockHttpServletRequestBuilder answer(String body) {
        return post("/api/answers").contentType(MediaType.APPLICATION_JSON).content(body)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN);
    }

    private void verifyNoAnswerSubmitted() {
        verify(progressService, never()).submitPairAnswer(anyString(), anyLong(), anyList(), any());
        verify(progressService, never()).submitAnswer(anyString(), anyLong(), anyInt(), any());
        verify(progressService, never()).submitTextAnswer(anyString(), anyLong(), anyString(), any());
    }

    @Test
    void shouldPassPairsToTheServiceAndReturnScoreWithoutExpected() throws Exception {
        givenValidTokenForUser();
        when(progressService.submitPairAnswer(USER, 13L,
                List.of(new IndexPair(0, 2), new IndexPair(1, 0)), Lang.RU))
                .thenReturn(new ProgressService.AnswerResult(false, -1, "Глаголы.", 0, 30, 2, 50, null, false));

        mockMvc.perform(answer("{\"questionId\":13,\"pairs\":[[0,2],[1,0]]}").param("lang", "ru"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(false))
                .andExpect(jsonPath("$.correctIndex").value(-1))
                .andExpect(jsonPath("$.score").value(50))
                .andExpect(jsonPath("$.expected").isEmpty())
                .andExpect(jsonPath("$.explanation").value("Глаголы."));
        verify(progressService, never()).submitAnswer(anyString(), anyLong(), anyInt(), any());
        verify(progressService, never()).submitTextAnswer(anyString(), anyLong(), anyString(), any());
    }

    @Test
    void shouldReturn400WhenMoreThanTenPairsAreSent() throws Exception {
        givenValidTokenForUser();
        StringBuilder pairs = new StringBuilder();
        for (int i = 0; i < 11; i++) {
            pairs.append(i == 0 ? "" : ",").append('[').append(i).append(',').append(i).append(']');
        }

        mockMvc.perform(answer("{\"questionId\":13,\"pairs\":[" + pairs + "]}"))
                .andExpect(status().isBadRequest());
        verifyNoAnswerSubmitted();
    }

    @Test
    void shouldReturn400WhenAPairDoesNotHaveExactlyTwoNonNegativeIndexes() throws Exception {
        givenValidTokenForUser();

        mockMvc.perform(answer("{\"questionId\":13,\"pairs\":[[0,1,2]]}")).andExpect(status().isBadRequest());
        mockMvc.perform(answer("{\"questionId\":13,\"pairs\":[[0]]}")).andExpect(status().isBadRequest());
        mockMvc.perform(answer("{\"questionId\":13,\"pairs\":[[0,-1]]}")).andExpect(status().isBadRequest());
        mockMvc.perform(answer("{\"questionId\":13,\"pairs\":[[0,null]]}")).andExpect(status().isBadRequest());
        mockMvc.perform(answer("{\"questionId\":13,\"pairs\":[null]}")).andExpect(status().isBadRequest());
        verifyNoAnswerSubmitted();
    }

    @Test
    void shouldReturn400WhenPairsAreEmptyOrCombinedWithAnotherAnswer() throws Exception {
        givenValidTokenForUser();

        mockMvc.perform(answer("{\"questionId\":13,\"pairs\":[]}")).andExpect(status().isBadRequest());
        mockMvc.perform(answer("{\"questionId\":13,\"pairs\":[[0,1]],\"text\":\"x\"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(answer("{\"questionId\":13,\"pairs\":[[0,1]],\"selectedIndex\":0}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(answer("{\"questionId\":13}")).andExpect(status().isBadRequest());
        verifyNoAnswerSubmitted();
    }

    @Test
    void shouldRejectPairsWithoutAToken() throws Exception {
        mockMvc.perform(post("/api/answers").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"questionId\":13,\"pairs\":[[0,1]]}"))
                .andExpect(status().isForbidden());
        verifyNoAnswerSubmitted();
    }
}

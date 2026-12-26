package com.itlingo.progress;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.itlingo.auth.exception.TooManyRequestsException;
import com.itlingo.auth.security.JwtUtil;
import com.itlingo.auth.security.SecurityConfig;
import com.itlingo.auth.security.UserDetailsServiceImpl;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

// POST /api/answers is limited per user through the real security chain; a low limit keeps the test short.
@WebMvcTest(controllers = ProgressController.class,
        properties = "security.rate-limit.answers-per-user-per-minute=3")
@Import(SecurityConfig.class)
class AnswerRateLimitTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProgressService progressService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    private void givenUser(String id) {
        when(jwtUtil.isTokenValid(id)).thenReturn(true);
        when(jwtUtil.extractUserId(id)).thenReturn(id);
        when(userDetailsService.loadUserByUsername(id))
                .thenReturn(User.withUsername(id).password("x").roles("USER").build());
    }

    private ResultActions answer(String user) throws Exception {
        return mockMvc.perform(answerRequest().header(HttpHeaders.AUTHORIZATION, "Bearer " + user));
    }

    private ResultActions answerWithCookie(String user) throws Exception {
        return mockMvc.perform(answerRequest().cookie(new Cookie("itlingo_session", user))
                .header("X-ITlingo-Client", "web"));
    }

    private static MockHttpServletRequestBuilder answerRequest() {
        return post("/api/answers").contentType(MediaType.APPLICATION_JSON)
                .content("{\"questionId\":1,\"selectedIndex\":0}");
    }

    @Test
    void answersOverTheLimitGet429AndAreNotRecorded() throws Exception {
        givenUser("user-a");
        givenUser("user-b");

        for (int i = 0; i < 3; i++) {
            answer("user-a").andExpect(status().isOk());
        }
        answer("user-a").andExpect(status().isTooManyRequests())
                .andExpect(header().exists(HttpHeaders.RETRY_AFTER))
                .andExpect(jsonPath("$.error").value(TooManyRequestsException.MESSAGE));
        verify(progressService, times(3)).submitAnswer(eq("user-a"), anyLong(), anyInt(), any());

        // Other users and other endpoints are not affected.
        answer("user-b").andExpect(status().isOk());
        mockMvc.perform(get("/api/me/stats").header(HttpHeaders.AUTHORIZATION, "Bearer user-a"))
                .andExpect(status().isOk());
    }

    @Test
    void cookieAndAuthorizationHeaderShareOneLimitPerUser() throws Exception {
        givenUser("user-c");

        for (int i = 0; i < 3; i++) {
            answerWithCookie("user-c").andExpect(status().isOk());
        }
        answerWithCookie("user-c").andExpect(status().isTooManyRequests());
        answer("user-c").andExpect(status().isTooManyRequests());
        verify(progressService, times(3)).submitAnswer(eq("user-c"), anyLong(), anyInt(), any());
    }

    @Test
    void cookieWithoutClientHeaderIsForbiddenAndNotCounted() throws Exception {
        givenUser("user-d");

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(answerRequest().cookie(new Cookie("itlingo_session", "user-d")))
                    .andExpect(status().isForbidden());
        }
        answerWithCookie("user-d").andExpect(status().isOk());
    }

    @Test
    void requestsWithoutUserStayForbidden() throws Exception {
        for (int i = 0; i < 5; i++) {
            answer("nobody").andExpect(status().isForbidden());
        }
    }
}

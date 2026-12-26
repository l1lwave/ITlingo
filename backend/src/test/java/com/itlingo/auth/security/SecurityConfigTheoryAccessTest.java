package com.itlingo.auth.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.itlingo.auth.controller.AuthController;
import com.itlingo.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// Slice test with the real SecurityConfig (ADR 0013): theory content is public for GET only.
// The theory controller is not part of this slice, so a permitted request reaches no handler and gets 404;
// what matters here is that security does not reject it.
@WebMvcTest(AuthController.class)
@Import({SecurityConfig.class, SessionCookie.class})
class SecurityConfigTheoryAccessTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void unauthenticatedGetOfTheoryIsNotRejectedBySecurity() throws Exception {
        for (String path : new String[] {"/api/theory/courses", "/api/theory/java/chapters/intro",
                "/api/theory/java/images/diagram.png"}) {
            int status = mockMvc.perform(get(path)).andReturn().getResponse().getStatus();
            assertThat(status).as(path).isNotIn(401, 403);
        }
    }

    @Test
    void unauthenticatedPostToTheoryIsStillRejected() throws Exception {
        // 403 is the existing behaviour for unauthenticated requests (known debt: should be 401).
        mockMvc.perform(post("/api/theory/courses")).andExpect(status().isForbidden());
    }

    @Test
    void unauthenticatedGetOfOtherProtectedPathIsStillRejected() throws Exception {
        // Guards against the theory matcher being widened by mistake.
        mockMvc.perform(get("/api/theoryx")).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/me/stats")).andExpect(status().isForbidden());
    }
}

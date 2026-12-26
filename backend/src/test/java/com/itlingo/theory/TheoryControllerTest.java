package com.itlingo.theory;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.itlingo.auth.security.JwtUtil;
import com.itlingo.auth.security.SecurityConfig;
import com.itlingo.auth.security.UserDetailsServiceImpl;
import java.util.List;
import java.util.Map;
import java.util.Optional;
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

// Slice test with the real SecurityConfig and JwtAuthFilter. The theory paths are public (SecurityConfig), but the
// tests send a token anyway, so they do not depend on that rule. JwtUtil and UserDetailsServiceImpl are mocks.
@WebMvcTest(TheoryController.class)
@Import(SecurityConfig.class)
class TheoryControllerTest {

    private static final String USER = "user-1";
    private static final String VALID_TOKEN = "valid-token";
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G'};

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TheoryService theoryService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    private void givenValidToken() {
        when(jwtUtil.isTokenValid(VALID_TOKEN)).thenReturn(true);
        when(jwtUtil.extractUserId(VALID_TOKEN)).thenReturn(USER);
        when(userDetailsService.loadUserByUsername(USER))
                .thenReturn(User.withUsername(USER).password("unused").roles("USER").build());
    }

    private static MockHttpServletRequestBuilder authorized(MockHttpServletRequestBuilder builder) {
        return builder.header(HttpHeaders.AUTHORIZATION, "Bearer " + VALID_TOKEN);
    }

    @Test
    void shouldReturnCoursesAsSlugAndTitle() throws Exception {
        givenValidToken();
        when(theoryService.courses()).thenReturn(List.of(new TheoryService.CourseView("java", "Java")));

        mockMvc.perform(authorized(get("/api/theory/courses")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").value("java"))
                .andExpect(jsonPath("$[0].title").value("Java"));
    }

    @Test
    void shouldReturnChaptersWithQuestionCount() throws Exception {
        givenValidToken();
        when(theoryService.chapters("java"))
                .thenReturn(Optional.of(List.of(new TheoryService.ChapterSummary("oop", "OOP", 12))));

        mockMvc.perform(authorized(get("/api/theory/java/chapters")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].slug").value("oop"))
                .andExpect(jsonPath("$[0].questionCount").value(12));
    }

    @Test
    void shouldReturn404WhenCourseIsUnknownForChapters() throws Exception {
        givenValidToken();
        when(theoryService.chapters(anyString())).thenReturn(Optional.empty());

        mockMvc.perform(authorized(get("/api/theory/python/chapters")))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnChapterBlocksInContractJsonShape() throws Exception {
        givenValidToken();
        List<TheoryBlock> blocks = List.of(
                new TheoryBlock.Heading(2, "what-is-oop", List.of(new TheoryInline.Word("What", "what"))),
                new TheoryBlock.Paragraph(List.of(new TheoryInline.Word("Java", "java"),
                        new TheoryInline.Break(), new TheoryInline.Text("<T>"))),
                new TheoryBlock.Code("java", "class A {}"),
                new TheoryBlock.Rule());
        when(theoryService.chapter("java", "oop"))
                .thenReturn(Optional.of(new TheoryService.ChapterView("oop", "OOP", blocks)));

        mockMvc.perform(authorized(get("/api/theory/java/chapters/oop")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.slug").value("oop"))
                .andExpect(jsonPath("$.blocks[0].type").value("heading"))
                .andExpect(jsonPath("$.blocks[0].level").value(2))
                .andExpect(jsonPath("$.blocks[0].id").value("what-is-oop"))
                .andExpect(jsonPath("$.blocks[0].inlines[0].type").value("word"))
                .andExpect(jsonPath("$.blocks[0].inlines[0].key").value("what"))
                .andExpect(jsonPath("$.blocks[1].inlines[1].type").value("br"))
                .andExpect(jsonPath("$.blocks[1].inlines[2].type").value("text"))
                .andExpect(jsonPath("$.blocks[2].type").value("code"))
                .andExpect(jsonPath("$.blocks[2].language").value("java"))
                .andExpect(jsonPath("$.blocks[3].type").value("rule"));
    }

    @Test
    void shouldReturn404WhenChapterIsUnknown() throws Exception {
        givenValidToken();
        when(theoryService.chapter(anyString(), anyString())).thenReturn(Optional.empty());

        mockMvc.perform(authorized(get("/api/theory/java/chapters/missing")))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnGlossaryAsWordToTranslationMap() throws Exception {
        givenValidToken();
        when(theoryService.glossary("java")).thenReturn(Optional.of(Map.of("java", "Джава")));

        mockMvc.perform(authorized(get("/api/theory/java/glossary")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.java").value("Джава"));
    }

    @Test
    void shouldReturn404WhenGlossaryCourseIsUnknown() throws Exception {
        givenValidToken();
        when(theoryService.glossary(anyString())).thenReturn(Optional.empty());

        mockMvc.perform(authorized(get("/api/theory/python/glossary")))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnImageBytesWithPngContentType() throws Exception {
        givenValidToken();
        when(theoryService.image("java", "SQL/image.png")).thenReturn(Optional.of(PNG));

        mockMvc.perform(authorized(get("/api/theory/java/images/SQL/image.png")))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_TYPE, MediaType.IMAGE_PNG_VALUE))
                .andExpect(content().bytes(PNG));
    }

    @Test
    void shouldReturn404WhenImageIsNotWhitelisted() throws Exception {
        givenValidToken();
        when(theoryService.image(anyString(), anyString())).thenReturn(Optional.empty());

        mockMvc.perform(authorized(get("/api/theory/java/images/SQL/unknown.png")))
                .andExpect(status().isNotFound());
    }
}

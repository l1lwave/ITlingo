package com.itlingo.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.itlingo.auth.security.JwtUtil;
import com.itlingo.auth.security.SecurityConfig;
import com.itlingo.auth.security.UserDetailsServiceImpl;
import com.itlingo.content.ContentService.CourseView;
import com.itlingo.content.ContentService.FlashcardView;
import com.itlingo.content.ContentService.QuestionView;
import com.itlingo.content.ContentService.TopicView;
import com.itlingo.content.proto.ItlingoProto;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// Content negotiation of the content API (ADR 0011): Accept: application/x-protobuf switches to the binary
// format, everything else (no Accept, */*, application/json) keeps JSON. Anonymous like real clients.
@WebMvcTest(ContentController.class)
@Import(SecurityConfig.class)
class ContentControllerProtobufTest {

    private static final MediaType PROTOBUF = MediaType.parseMediaType("application/x-protobuf");

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ContentService contentService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void shouldReturnTopicsAsProtobufWhenAccepted() throws Exception {
        when(contentService.listTopics(Lang.RU, "java"))
                .thenReturn(Optional.of(List.of(new TopicView("java-basics", "Основы Java", "Ключевые концепции"))));

        byte[] body = mockMvc.perform(get("/api/topics").param("lang", "ru").param("course", "java")
                        .accept(PROTOBUF))
                .andExpect(status().isOk())
                .andExpect(content().contentType(PROTOBUF))
                .andReturn().getResponse().getContentAsByteArray();

        ItlingoProto.TopicList list = ItlingoProto.TopicList.parseFrom(body);
        assertThat(list.getItemsCount()).isEqualTo(1);
        assertThat(list.getItems(0).getTitle()).isEqualTo("Основы Java");
        verify(contentService).listTopics(Lang.RU, "java");
    }

    @Test
    void shouldReturnAllTopicsAsProtobufWithoutCourse() throws Exception {
        when(contentService.listTopics(Lang.EN)).thenReturn(List.of(new TopicView("java", "Java", "Core")));

        byte[] body = mockMvc.perform(get("/api/topics").accept(PROTOBUF))
                .andExpect(status().isOk())
                .andExpect(content().contentType(PROTOBUF))
                .andReturn().getResponse().getContentAsByteArray();

        assertThat(ItlingoProto.TopicList.parseFrom(body).getItems(0).getSlug()).isEqualTo("java");
    }

    @Test
    void shouldKeepJsonAsTheDefaultForEveryOtherAcceptHeader() throws Exception {
        when(contentService.listTopics(Lang.EN)).thenReturn(List.of(new TopicView("java", "Java", "Core")));

        mockMvc.perform(get("/api/topics"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].slug").value("java"));
        mockMvc.perform(get("/api/topics").accept(MediaType.ALL))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].slug").value("java"));
        mockMvc.perform(get("/api/topics").accept(MediaType.APPLICATION_JSON))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].slug").value("java"));
        // A browser navigation sends text/html first and */* last: still JSON.
        mockMvc.perform(get("/api/topics").header("Accept",
                        "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void shouldReturnCoursesAsProtobufWhenAccepted() throws Exception {
        when(contentService.listCourses(Lang.EN))
                .thenReturn(List.of(new CourseView("english", "English for IT", CourseKind.LANGUAGE)));

        byte[] body = mockMvc.perform(get("/api/courses").accept(PROTOBUF))
                .andExpect(status().isOk())
                .andExpect(content().contentType(PROTOBUF))
                .andReturn().getResponse().getContentAsByteArray();

        ItlingoProto.Course course = ItlingoProto.CourseList.parseFrom(body).getItems(0);
        assertThat(course.getSlug()).isEqualTo("english");
        assertThat(course.getKind()).isEqualTo("LANGUAGE");
    }

    @Test
    void shouldReturnQuestionsAsProtobufWithoutTheAnswer() throws Exception {
        when(contentService.listQuestions("english", Lang.EN)).thenReturn(Optional.of(List.of(
                new QuestionView(9L, "What is blocked?", List.of("Build", "Nothing"), QuestionType.LISTEN, null,
                        "The build is blocked."))));

        byte[] body = mockMvc.perform(get("/api/topics/english/questions").accept(PROTOBUF))
                .andExpect(status().isOk())
                .andExpect(content().contentType(PROTOBUF))
                .andReturn().getResponse().getContentAsByteArray();

        ItlingoProto.Question question = ItlingoProto.QuestionList.parseFrom(body).getItems(0);
        assertThat(question.getId()).isEqualTo(9L);
        assertThat(question.getOptionsList()).containsExactly("Build", "Nothing");
        assertThat(question.getType()).isEqualTo("LISTEN");
        assertThat(question.hasDirection()).isFalse();
        assertThat(question.getAudioText()).isEqualTo("The build is blocked.");
        // The schema has no field for the correct answer, so none can leak.
        assertThat(ItlingoProto.Question.getDescriptor().getFields())
                .extracting(f -> f.getName().toLowerCase())
                .noneMatch(name -> name.contains("correct") || name.contains("accepted")
                        || name.contains("explanation"));
    }

    @Test
    void shouldReturnFlashcardsAsProtobufWhenAccepted() throws Exception {
        when(contentService.listFlashcards(Lang.RU, "english")).thenReturn(Optional.of(List.of(
                new FlashcardView("deploy", "deploy", "развернуть", "We deploy on Fridays."))));

        byte[] body = mockMvc.perform(get("/api/flashcards").param("lang", "ru").param("course", " english ")
                        .accept(PROTOBUF))
                .andExpect(status().isOk())
                .andExpect(content().contentType(PROTOBUF))
                .andReturn().getResponse().getContentAsByteArray();

        assertThat(ItlingoProto.FlashcardList.parseFrom(body).getItems(0).getMeaning()).isEqualTo("развернуть");
    }

    @Test
    void shouldSendAnEmptyListWithoutWritingABody() throws Exception {
        when(contentService.listFlashcards(Lang.EN, "java")).thenReturn(Optional.of(List.of()));

        mockMvc.perform(get("/api/flashcards").param("course", "java").accept(PROTOBUF))
                .andExpect(status().isOk())
                .andExpect(content().contentType(PROTOBUF))
                .andExpect(content().bytes(new byte[0]))
                // Set only when the converter writes a body; Tomcat would then drop the security headers.
                .andExpect(header().doesNotExist("Content-Length"));
    }

    @Test
    void shouldKeepTheErrorStatusesForProtobufRequests() throws Exception {
        when(contentService.listQuestions("missing", Lang.EN)).thenReturn(Optional.empty());
        when(contentService.listTopics(Lang.EN, "nope")).thenReturn(Optional.empty());
        when(contentService.listFlashcards(Lang.EN, "nope")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/topics/missing/questions").accept(PROTOBUF)).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/topics").param("course", "nope").accept(PROTOBUF))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/flashcards").param("course", "nope").accept(PROTOBUF))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/flashcards").accept(PROTOBUF)).andExpect(status().isBadRequest());
    }
}

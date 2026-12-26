package com.itlingo.content;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * Public content API. Each GET has two handlers (ADR 0011): the JSON one (no {@code produces}, so it stays
 * the default for any other Accept header) and a Protobuf one that Spring picks only when the request
 * accepts {@code application/x-protobuf}. Both share the same lookup and error rules.
 */
@RestController
@RequestMapping("/api")
public class ContentController {

    /** Media type of the Protobuf responses (messages from {@code proto/itlingo.proto}). */
    public static final String PROTOBUF = "application/x-protobuf";
    private static final MediaType PROTOBUF_TYPE = MediaType.parseMediaType(PROTOBUF);

    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    // lang is optional and parsed leniently everywhere: unknown values mean English.
    @GetMapping("/courses")
    public List<ContentService.CourseView> courses(@RequestParam(name = "lang", required = false) String lang) {
        return contentService.listCourses(Lang.parse(lang));
    }

    @GetMapping(path = "/courses", produces = PROTOBUF)
    public ResponseEntity<byte[]> coursesProtobuf(@RequestParam(name = "lang", required = false) String lang) {
        return protobuf(ContentProtoMapper.courses(courses(lang)).toByteArray());
    }

    // Without course (or with a blank one) all topics are returned, as before ADR 0005.
    // An unknown course slug is a 404; the slug is only used as a query parameter value.
    @GetMapping("/topics")
    public List<ContentService.TopicView> topics(@RequestParam(name = "lang", required = false) String lang,
                                                 @RequestParam(name = "course", required = false) String course) {
        if (course == null || course.isBlank()) {
            return contentService.listTopics(Lang.parse(lang));
        }
        return contentService.listTopics(Lang.parse(lang), course.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
    }

    @GetMapping(path = "/topics", produces = PROTOBUF)
    public ResponseEntity<byte[]> topicsProtobuf(@RequestParam(name = "lang", required = false) String lang,
                                                 @RequestParam(name = "course", required = false) String course) {
        return protobuf(ContentProtoMapper.topics(topics(lang, course)).toByteArray());
    }

    // course is required here (there is no "all cards" list): missing or blank is a 400, unknown is a 404,
    // a known course without cards is an empty list.
    @GetMapping("/flashcards")
    public List<ContentService.FlashcardView> flashcards(@RequestParam(name = "lang", required = false) String lang,
                                                         @RequestParam(name = "course", required = false) String course) {
        if (course == null || course.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "course is required");
        }
        return contentService.listFlashcards(Lang.parse(lang), course.trim())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
    }

    @GetMapping(path = "/flashcards", produces = PROTOBUF)
    public ResponseEntity<byte[]> flashcardsProtobuf(@RequestParam(name = "lang", required = false) String lang,
                                                     @RequestParam(name = "course", required = false) String course) {
        return protobuf(ContentProtoMapper.flashcards(flashcards(lang, course)).toByteArray());
    }

    @GetMapping("/topics/{slug}/questions")
    public List<ContentService.QuestionView> questions(@PathVariable String slug,
                                                       @RequestParam(name = "lang", required = false) String lang) {
        return contentService.listQuestions(slug, Lang.parse(lang))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found"));
    }

    @GetMapping(path = "/topics/{slug}/questions", produces = PROTOBUF)
    public ResponseEntity<byte[]> questionsProtobuf(@PathVariable String slug,
                                                    @RequestParam(name = "lang", required = false) String lang) {
        return protobuf(ContentProtoMapper.questions(questions(slug, lang)).toByteArray());
    }

    // An empty list is a message of 0 bytes. Written as a body, Tomcat commits the response before Spring Security
    // has added its headers (nosniff, no-store and others), so it is sent as a response without a body instead.
    private static ResponseEntity<byte[]> protobuf(byte[] body) {
        if (body.length == 0) {
            return ResponseEntity.ok().contentType(PROTOBUF_TYPE).build();
        }
        return ResponseEntity.ok().contentType(PROTOBUF_TYPE).body(body);
    }
}

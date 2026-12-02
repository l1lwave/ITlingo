package com.itlingo.content;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ContentController {

    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    // lang is optional and parsed leniently everywhere: unknown values mean English.
    @GetMapping("/courses")
    public List<ContentService.CourseView> courses(@RequestParam(name = "lang", required = false) String lang) {
        return contentService.listCourses(Lang.parse(lang));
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

    @GetMapping("/topics/{slug}/questions")
    public List<ContentService.QuestionView> questions(@PathVariable String slug,
                                                       @RequestParam(name = "lang", required = false) String lang) {
        return contentService.listQuestions(slug, Lang.parse(lang))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found"));
    }
}

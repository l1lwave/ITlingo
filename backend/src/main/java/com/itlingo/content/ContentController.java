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
@RequestMapping("/api/topics")
public class ContentController {

    private final ContentService contentService;

    public ContentController(ContentService contentService) {
        this.contentService = contentService;
    }

    // lang is optional and parsed leniently: unknown values mean English.
    @GetMapping
    public List<ContentService.TopicView> topics(@RequestParam(name = "lang", required = false) String lang) {
        return contentService.listTopics(Lang.parse(lang));
    }

    @GetMapping("/{slug}/questions")
    public List<ContentService.QuestionView> questions(@PathVariable String slug,
                                                       @RequestParam(name = "lang", required = false) String lang) {
        return contentService.listQuestions(slug, Lang.parse(lang))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Topic not found"));
    }
}

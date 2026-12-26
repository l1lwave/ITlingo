package com.itlingo.theory;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerMapping;

/**
 * Public theory API (ADR 0013). All GETs; unknown course, chapter or image is a 404.
 * Access rules for these paths are configured in SecurityConfig.
 */
@RestController
@RequestMapping("/api/theory")
public class TheoryController {

    private final TheoryService theoryService;

    public TheoryController(TheoryService theoryService) {
        this.theoryService = theoryService;
    }

    @GetMapping("/courses")
    public List<TheoryService.CourseView> courses() {
        return theoryService.courses();
    }

    @GetMapping("/{course}/chapters")
    public List<TheoryService.ChapterSummary> chapters(@PathVariable String course) {
        return theoryService.chapters(course)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
    }

    @GetMapping("/{course}/chapters/{chapter}")
    public TheoryService.ChapterView chapter(@PathVariable String course, @PathVariable String chapter) {
        return theoryService.chapter(course, chapter)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Chapter not found"));
    }

    @GetMapping("/{course}/glossary")
    public Map<String, String> glossary(@PathVariable String course) {
        return theoryService.glossary(course)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Course not found"));
    }

    // The part of the path after "images/" is the image path (for example SQL/image.png).
    @GetMapping("/{course}/images/**")
    public ResponseEntity<byte[]> image(@PathVariable String course, HttpServletRequest request) {
        String pattern = (String) request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        String path = (String) request.getAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE);
        String imagePath = new AntPathMatcher().extractPathWithinPattern(pattern, path);
        return theoryService.image(course, imagePath)
                .map(bytes -> ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(bytes))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found"));
    }
}

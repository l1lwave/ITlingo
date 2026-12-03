package com.itlingo.progress;

import com.itlingo.content.ContentService;
import com.itlingo.content.Lang;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.itlingo.content.Question;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ProgressController {

    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    // The principal name is the user id set by UserDetailsServiceImpl after JWT verification.
    // lang (optional, lenient) only selects the language of the explanation.
    // The body has either selectedIndex (CHOICE, LISTEN) or text (TRANSLATE); whether it fits the question's
    // type is checked by the service (400 otherwise).
    @PostMapping("/answers")
    public ProgressService.AnswerResult answer(Authentication authentication,
                                               @Valid @RequestBody AnswerRequest request,
                                               @RequestParam(name = "lang", required = false) String lang) {
        if (request.text() != null) {
            return progressService.submitTextAnswer(authentication.getName(), request.questionId(),
                    request.text(), Lang.parse(lang));
        }
        return progressService.submitAnswer(authentication.getName(), request.questionId(), request.selectedIndex(),
                Lang.parse(lang));
    }

    @GetMapping("/me/stats")
    public ProgressService.StatsView stats(Authentication authentication) {
        return progressService.getStats(authentication.getName());
    }

    @GetMapping("/me/progress")
    public List<TopicProgressView> progress(Authentication authentication) {
        return progressService.topicProgress(authentication.getName());
    }

    // course is optional: missing or blank means every topic; an unknown slug is a 404 (from the service).
    // Never returns the correct answer or the explanation.
    @GetMapping("/me/mistakes")
    public List<ContentService.TopicQuestionView> mistakes(Authentication authentication,
                                                           @RequestParam(name = "lang", required = false) String lang,
                                                           @RequestParam(name = "course", required = false) String course) {
        String courseSlug = course == null || course.isBlank() ? null : course.trim();
        return progressService.mistakes(authentication.getName(), Lang.parse(lang), courseSlug);
    }

    // Integer (not int) so a missing selectedIndex is not silently 0. Exactly one of selectedIndex and text
    // must be present; a present text must not be blank. Violations are a 400 via GlobalExceptionHandler.
    public record AnswerRequest(@NotNull Long questionId,
                                @Min(0) Integer selectedIndex,
                                @Size(max = Question.MAX_ANSWER_LENGTH) String text) {

        @JsonIgnore
        @AssertTrue(message = "exactly one of selectedIndex and text is required")
        public boolean isOneAnswerGiven() {
            return (selectedIndex == null) != (text == null);
        }

        @JsonIgnore
        @AssertTrue(message = "text must not be blank")
        public boolean isTextNotBlank() {
            return text == null || !text.isBlank();
        }
    }
}

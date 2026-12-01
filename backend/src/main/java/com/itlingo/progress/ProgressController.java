package com.itlingo.progress;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ProgressController {

    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    // The principal name is the user id set by UserDetailsServiceImpl after JWT verification.
    @PostMapping("/answers")
    public ProgressService.AnswerResult answer(Authentication authentication,
                                               @Valid @RequestBody AnswerRequest request) {
        return progressService.submitAnswer(authentication.getName(), request.questionId(), request.selectedIndex());
    }

    @GetMapping("/me/stats")
    public ProgressService.StatsView stats(Authentication authentication) {
        return progressService.getStats(authentication.getName());
    }

    public record AnswerRequest(@NotNull Long questionId, @Min(0) int selectedIndex) {
    }
}

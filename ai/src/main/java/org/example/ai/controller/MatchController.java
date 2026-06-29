package org.example.ai.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.ai.dto.request.MatchActionRequest;
import org.example.ai.dto.request.PreferenceUpdateRequest;
import org.example.ai.dto.response.*;
import org.example.ai.service.AIMatchingService;
import org.example.ai.service.MatchService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {

    private final MatchService matchService;
    private final AIMatchingService aiMatchingService;

    @PutMapping("/preferences")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PreferenceResponse>> updatePreferences(@Valid @RequestBody PreferenceUpdateRequest request) {
        PreferenceResponse preferences = matchService.updatePreferences(request);
        return ResponseEntity.ok(ApiResponse.success("偏好设置更新成功", preferences));
    }

    @GetMapping("/preferences")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<PreferenceResponse>> getPreferences() {
        PreferenceResponse preferences = matchService.getPreferences();
        return ResponseEntity.ok(ApiResponse.success(preferences));
    }

    @GetMapping("/candidates")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<MatchCandidateResponse>>> getPotentialMatches() {
        List<MatchCandidateResponse> candidates = matchService.findPotentialMatches();
        return ResponseEntity.ok(ApiResponse.success(candidates));
    }

    @PostMapping("/action")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<MatchResponse>> performMatchAction(@Valid @RequestBody MatchActionRequest request) {
        MatchResponse match = matchService.performMatchAction(request.getTargetUserId(), request.getLike());
        String message = request.getLike() ? "点赞成功" : "已跳过";
        return ResponseEntity.ok(ApiResponse.success(message, match));
    }

    @GetMapping("/my")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<MatchResponse>>> getMyMatches() {
        List<MatchResponse> matches = matchService.getMyMatches();
        return ResponseEntity.ok(ApiResponse.success(matches));
    }

    @GetMapping("/mutual")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<MatchResponse>>> getMutualMatches() {
        List<MatchResponse> matches = matchService.getMutualMatches();
        return ResponseEntity.ok(ApiResponse.success(matches));
    }

    @GetMapping("/suggestions")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<String>>> getImprovementSuggestions() {
        List<String> suggestions = aiMatchingService.suggestImprovements(
                ((org.example.ai.entity.User) org.springframework.security.core.context.SecurityContextHolder
                        .getContext().getAuthentication().getPrincipal())
        );
        return ResponseEntity.ok(ApiResponse.success(suggestions));
    }
}
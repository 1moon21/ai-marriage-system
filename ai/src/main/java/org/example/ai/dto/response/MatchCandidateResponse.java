package org.example.ai.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchCandidateResponse {

    private UserResponse user;

    private ProfileResponse profile;

    private Double compatibilityScore;
}
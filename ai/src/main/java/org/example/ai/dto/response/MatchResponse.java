package org.example.ai.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MatchResponse {

    private Long id;

    private UserResponse matchedUser;

    private Double matchScore;

    private String status;

    private LocalDateTime matchedAt;
}
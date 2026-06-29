package org.example.ai.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreferenceResponse {

    private Long id;

    private String preferredGender;

    private Integer minAge;

    private Integer maxAge;

    private Integer minHeight;

    private Integer maxHeight;

    private String preferredLocation;

    private String preferredRelationshipStatus;

    private List<String> preferredInterests;

    private Boolean smokingAcceptable;

    private Boolean drinkingAcceptable;
}
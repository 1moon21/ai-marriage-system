package org.example.ai.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfileUpdateRequest {

    private String bio;

    private String occupation;

    private String education;

    private String location;

    private Integer height;

    private Integer weight;

    private String relationshipStatus;

    private List<String> interests;

    private List<String> hobbies;

    private Boolean smoking;

    private Boolean drinking;
}
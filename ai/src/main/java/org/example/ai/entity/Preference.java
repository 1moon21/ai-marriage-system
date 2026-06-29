package org.example.ai.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "preferences")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Preference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private User.Gender preferredGender;

    @Column(name = "min_age")
    private Integer minAge;

    @Column(name = "max_age")
    private Integer maxAge;

    @Column(name = "min_height")
    private Integer minHeight;

    @Column(name = "max_height")
    private Integer maxHeight;

    @Column(length = 100)
    private String preferredLocation;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Profile.RelationshipStatus preferredRelationshipStatus;

    @ElementCollection
    @CollectionTable(name = "preferred_interests", joinColumns = @JoinColumn(name = "preference_id"))
    @Column(name = "interest")
    private List<String> preferredInterests = new ArrayList<>();

    @Column(name = "smoking_acceptable")
    private Boolean smokingAcceptable;

    @Column(name = "drinking_acceptable")
    private Boolean drinkingAcceptable;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
package org.example.ai.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.ai.dto.request.PreferenceUpdateRequest;
import org.example.ai.dto.response.*;
import org.example.ai.entity.*;
import org.example.ai.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class MatchService {

    private final MatchRepository matchRepository;
    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final PreferenceRepository preferenceRepository;
    private final AIMatchingService aiMatchingService;

    @Transactional
    public PreferenceResponse updatePreferences(PreferenceUpdateRequest request) {
        User user = userRepository.findById(getCurrentUserId())
                .orElseThrow(() -> new RuntimeException("用户未找到"));

        Preference preference = preferenceRepository.findByUserId(user.getId())
                .orElse(new Preference());

        preference.setUser(user);

        if (request.getPreferredGender() != null && !request.getPreferredGender().isEmpty()) {
            preference.setPreferredGender(User.Gender.valueOf(request.getPreferredGender().toUpperCase()));
        }
        if (request.getMinAge() != null) preference.setMinAge(request.getMinAge());
        if (request.getMaxAge() != null) preference.setMaxAge(request.getMaxAge());
        if (request.getMinHeight() != null) preference.setMinHeight(request.getMinHeight());
        if (request.getMaxHeight() != null) preference.setMaxHeight(request.getMaxHeight());
        if (request.getPreferredLocation() != null && !request.getPreferredLocation().isEmpty()) {
            preference.setPreferredLocation(request.getPreferredLocation());
        }
        if (request.getPreferredRelationshipStatus() != null && !request.getPreferredRelationshipStatus().isEmpty()) {
            preference.setPreferredRelationshipStatus(Profile.RelationshipStatus.valueOf(request.getPreferredRelationshipStatus().toUpperCase()));
        }
        if (request.getPreferredInterests() != null) preference.setPreferredInterests(request.getPreferredInterests());
        if (request.getSmokingAcceptable() != null) preference.setSmokingAcceptable(request.getSmokingAcceptable());
        if (request.getDrinkingAcceptable() != null) preference.setDrinkingAcceptable(request.getDrinkingAcceptable());

        Preference savedPreference = preferenceRepository.save(preference);
        return toPreferenceResponse(savedPreference);
    }

    public PreferenceResponse getPreferences() {
        Preference preference = preferenceRepository.findByUserId(getCurrentUserId())
                .orElse(new Preference());
        return toPreferenceResponse(preference);
    }

    @Transactional
    public List<MatchCandidateResponse> findPotentialMatches() {
        User currentUser = userRepository.findById(getCurrentUserId())
                .orElseThrow(() -> new RuntimeException("用户未找到"));

        Preference preference = preferenceRepository.findByUserId(currentUser.getId())
                .orElse(new Preference());

        List<User> candidates = userRepository.findAll().stream()
                .filter(u -> !u.getId().equals(currentUser.getId()))
                .filter(u -> matchesGender(u, preference))
                .filter(u -> matchesAgeRange(u, preference))
                .filter(u -> matchesRelationshipStatus(u, preference))
                .collect(Collectors.toList());

        List<MatchCandidateResponse> results = new ArrayList<>();
        for (User candidate : candidates) {
            Profile profile = profileRepository.findByUserId(candidate.getId()).orElse(new Profile());
            double score = aiMatchingService.calculateCompatibility(currentUser, candidate);

            MatchCandidateResponse response = new MatchCandidateResponse();
            response.setUser(toUserResponse(candidate));
            response.setProfile(toProfileResponse(profile));
            response.setCompatibilityScore(Math.round(score * 100.0) / 100.0);
            results.add(response);
        }

        results.sort((a, b) -> Double.compare(b.getCompatibilityScore(), a.getCompatibilityScore()));
        return results;
    }

    @Transactional
    public MatchResponse performMatchAction(Long targetUserId, boolean like) {
        User currentUser = userRepository.findById(getCurrentUserId())
                .orElseThrow(() -> new RuntimeException("用户未找到"));
        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new RuntimeException("目标用户未找到"));

        if (currentUser.getId().equals(targetUserId)) {
            throw new RuntimeException("不能匹配自己");
        }

        Match existingMatch = matchRepository.findByUsers(currentUser.getId(), targetUserId).orElse(null);

        if (existingMatch != null) {
            if (like) {
                if (currentUser.getId().equals(existingMatch.getUser1().getId())) {
                    existingMatch.setUser1Liked(true);
                } else {
                    existingMatch.setUser2Liked(true);
                }

                if (Boolean.TRUE.equals(existingMatch.getUser1Liked()) && Boolean.TRUE.equals(existingMatch.getUser2Liked())) {
                    existingMatch.setStatus(Match.MatchStatus.MUTUAL_LIKE);
                }
            } else {
                existingMatch.setStatus(Match.MatchStatus.REJECTED);
            }
            matchRepository.save(existingMatch);
            return toMatchResponse(existingMatch, currentUser);
        }

        Match newMatch = new Match();
        newMatch.setUser1(currentUser);
        newMatch.setUser2(targetUser);
        newMatch.setMatchScore(aiMatchingService.calculateCompatibility(currentUser, targetUser));
        newMatch.setStatus(Match.MatchStatus.PENDING);

        if (like) {
            newMatch.setUser1Liked(true);
        }

        Match savedMatch = matchRepository.save(newMatch);
        return toMatchResponse(savedMatch, currentUser);
    }

    public List<MatchResponse> getMyMatches() {
        List<Match> matches = matchRepository.findByUserId(getCurrentUserId());
        User currentUser = userRepository.findById(getCurrentUserId()).orElse(null);

        return matches.stream()
                .map(match -> toMatchResponse(match, currentUser))
                .collect(Collectors.toList());
    }

    public List<MatchResponse> getMutualMatches() {
        List<Match> matches = matchRepository.findMutualMatchesByUserId(getCurrentUserId());
        User currentUser = userRepository.findById(getCurrentUserId()).orElse(null);

        return matches.stream()
                .map(match -> toMatchResponse(match, currentUser))
                .collect(Collectors.toList());
    }

    private boolean matchesGender(User user, Preference preference) {
        if (preference.getPreferredGender() == null) return true;
        return user.getGender() == preference.getPreferredGender();
    }

    private boolean matchesAgeRange(User user, Preference preference) {
        if (preference.getMinAge() == null && preference.getMaxAge() == null) return true;
        int age = user.getAge();
        boolean minOk = preference.getMinAge() == null || age >= preference.getMinAge();
        boolean maxOk = preference.getMaxAge() == null || age <= preference.getMaxAge();
        return minOk && maxOk;
    }

    private boolean matchesRelationshipStatus(User user, Preference preference) {
        if (preference.getPreferredRelationshipStatus() == null) return true;
        Profile profile = profileRepository.findByUserId(user.getId()).orElse(null);
        return profile != null && profile.getRelationshipStatus() == preference.getPreferredRelationshipStatus();
    }

    private Long getCurrentUserId() {
        return ((User) org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getPrincipal()).getId();
    }

    private UserResponse toUserResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setGender(user.getGender().name());
        response.setAge(user.getAge());
        response.setPhone(user.getPhone());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }

    private ProfileResponse toProfileResponse(Profile profile) {
        ProfileResponse response = new ProfileResponse();
        response.setId(profile.getId());
        response.setBio(profile.getBio());
        response.setOccupation(profile.getOccupation());
        response.setEducation(profile.getEducation());
        response.setLocation(profile.getLocation());
        response.setHeight(profile.getHeight());
        response.setWeight(profile.getWeight());
        response.setRelationshipStatus(profile.getRelationshipStatus().name());
        response.setInterests(profile.getInterests());
        response.setHobbies(profile.getHobbies());
        response.setSmoking(profile.getSmoking());
        response.setDrinking(profile.getDrinking());
        return response;
    }

    private PreferenceResponse toPreferenceResponse(Preference preference) {
        PreferenceResponse response = new PreferenceResponse();
        response.setId(preference.getId());
        response.setPreferredGender(preference.getPreferredGender() != null ? preference.getPreferredGender().name() : null);
        response.setMinAge(preference.getMinAge());
        response.setMaxAge(preference.getMaxAge());
        response.setMinHeight(preference.getMinHeight());
        response.setMaxHeight(preference.getMaxHeight());
        response.setPreferredLocation(preference.getPreferredLocation());
        response.setPreferredRelationshipStatus(preference.getPreferredRelationshipStatus() != null ? preference.getPreferredRelationshipStatus().name() : null);
        response.setPreferredInterests(preference.getPreferredInterests());
        response.setSmokingAcceptable(preference.getSmokingAcceptable());
        response.setDrinkingAcceptable(preference.getDrinkingAcceptable());
        return response;
    }

    private MatchResponse toMatchResponse(Match match, User currentUser) {
        MatchResponse response = new MatchResponse();
        response.setId(match.getId());
        response.setMatchScore(Math.round(match.getMatchScore() * 100.0) / 100.0);
        response.setStatus(match.getStatus().name());
        response.setMatchedAt(match.getMatchedAt());

        User matchedUser = match.getUser1().getId().equals(currentUser.getId()) ? match.getUser2() : match.getUser1();
        response.setMatchedUser(toUserResponse(matchedUser));
        return response;
    }
}
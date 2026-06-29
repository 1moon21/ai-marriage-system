package org.example.ai.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.ai.entity.Preference;
import org.example.ai.entity.Profile;
import org.example.ai.entity.User;
import org.example.ai.repository.PreferenceRepository;
import org.example.ai.repository.ProfileRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIMatchingService {

    private final ProfileRepository profileRepository;
    private final PreferenceRepository preferenceRepository;

    public double calculateCompatibility(User user1, User user2) {
        double score = 0.0;
        int weightSum = 0;

        int ageWeight = 20;
        score += calculateAgeScore(user1, user2) * ageWeight;
        weightSum += ageWeight;

        int genderWeight = 15;
        score += calculateGenderScore(user1, user2) * genderWeight;
        weightSum += genderWeight;

        int interestWeight = 25;
        score += calculateInterestScore(user1, user2) * interestWeight;
        weightSum += interestWeight;

        int hobbyWeight = 20;
        score += calculateHobbyScore(user1, user2) * hobbyWeight;
        weightSum += hobbyWeight;

        int lifestyleWeight = 15;
        score += calculateLifestyleScore(user1, user2) * lifestyleWeight;
        weightSum += lifestyleWeight;

        int locationWeight = 10;
        score += calculateLocationScore(user1, user2) * locationWeight;
        weightSum += locationWeight;

        if (weightSum == 0) return 0.0;
        return score / weightSum;
    }

    private double calculateAgeScore(User user1, User user2) {
        int ageDiff = Math.abs(user1.getAge() - user2.getAge());
        if (ageDiff <= 3) return 1.0;
        if (ageDiff <= 5) return 0.8;
        if (ageDiff <= 10) return 0.5;
        if (ageDiff <= 15) return 0.3;
        return 0.1;
    }

    private double calculateGenderScore(User user1, User user2) {
        Preference pref1 = preferenceRepository.findByUserId(user1.getId()).orElse(null);
        Preference pref2 = preferenceRepository.findByUserId(user2.getId()).orElse(null);

        boolean user1PrefersUser2 = pref1 == null || 
                pref1.getPreferredGender() == null || 
                pref1.getPreferredGender() == user2.getGender();

        boolean user2PrefersUser1 = pref2 == null || 
                pref2.getPreferredGender() == null || 
                pref2.getPreferredGender() == user1.getGender();

        if (user1PrefersUser2 && user2PrefersUser1) return 1.0;
        if (user1PrefersUser2 || user2PrefersUser1) return 0.5;
        return 0.0;
    }

    private double calculateInterestScore(User user1, User user2) {
        Profile profile1 = profileRepository.findByUserId(user1.getId()).orElse(null);
        Profile profile2 = profileRepository.findByUserId(user2.getId()).orElse(null);

        List<String> interests1 = profile1 != null && profile1.getInterests() != null 
                ? profile1.getInterests() : Collections.emptyList();
        List<String> interests2 = profile2 != null && profile2.getInterests() != null 
                ? profile2.getInterests() : Collections.emptyList();

        if (interests1.isEmpty() && interests2.isEmpty()) return 0.5;

        Set<String> set1 = new HashSet<>(interests1);
        Set<String> set2 = new HashSet<>(interests2);

        int intersection = 0;
        for (String interest : set1) {
            if (set2.contains(interest)) {
                intersection++;
            }
        }

        int union = set1.size() + set2.size() - intersection;
        if (union == 0) return 0.5;

        return (double) intersection / union;
    }

    private double calculateHobbyScore(User user1, User user2) {
        Profile profile1 = profileRepository.findByUserId(user1.getId()).orElse(null);
        Profile profile2 = profileRepository.findByUserId(user2.getId()).orElse(null);

        List<String> hobbies1 = profile1 != null && profile1.getHobbies() != null 
                ? profile1.getHobbies() : Collections.emptyList();
        List<String> hobbies2 = profile2 != null && profile2.getHobbies() != null 
                ? profile2.getHobbies() : Collections.emptyList();

        if (hobbies1.isEmpty() && hobbies2.isEmpty()) return 0.5;

        Set<String> set1 = new HashSet<>(hobbies1);
        Set<String> set2 = new HashSet<>(hobbies2);

        int intersection = 0;
        for (String hobby : set1) {
            if (set2.contains(hobby)) {
                intersection++;
            }
        }

        int union = set1.size() + set2.size() - intersection;
        if (union == 0) return 0.5;

        return (double) intersection / union;
    }

    private double calculateLifestyleScore(User user1, User user2) {
        Profile profile1 = profileRepository.findByUserId(user1.getId()).orElse(null);
        Profile profile2 = profileRepository.findByUserId(user2.getId()).orElse(null);

        Preference pref1 = preferenceRepository.findByUserId(user1.getId()).orElse(null);
        Preference pref2 = preferenceRepository.findByUserId(user2.getId()).orElse(null);

        double score = 0.0;
        int factors = 0;

        if (profile1 != null && profile2 != null && pref1 != null) {
            if (pref1.getSmokingAcceptable() != null) {
                boolean compatible = pref1.getSmokingAcceptable() || !profile2.getSmoking();
                score += compatible ? 1.0 : 0.0;
                factors++;
            }
            if (pref1.getDrinkingAcceptable() != null) {
                boolean compatible = pref1.getDrinkingAcceptable() || !profile2.getDrinking();
                score += compatible ? 1.0 : 0.0;
                factors++;
            }
        }

        if (profile1 != null && profile2 != null && pref2 != null) {
            if (pref2.getSmokingAcceptable() != null) {
                boolean compatible = pref2.getSmokingAcceptable() || !profile1.getSmoking();
                score += compatible ? 1.0 : 0.0;
                factors++;
            }
            if (pref2.getDrinkingAcceptable() != null) {
                boolean compatible = pref2.getDrinkingAcceptable() || !profile1.getDrinking();
                score += compatible ? 1.0 : 0.0;
                factors++;
            }
        }

        if (factors == 0) return 0.5;
        return score / factors;
    }

    private double calculateLocationScore(User user1, User user2) {
        Profile profile1 = profileRepository.findByUserId(user1.getId()).orElse(null);
        Profile profile2 = profileRepository.findByUserId(user2.getId()).orElse(null);

        String loc1 = profile1 != null ? profile1.getLocation() : null;
        String loc2 = profile2 != null ? profile2.getLocation() : null;

        if (loc1 == null || loc2 == null) return 0.5;

        if (loc1.equalsIgnoreCase(loc2)) return 1.0;

        String city1 = getCityFromLocation(loc1);
        String city2 = getCityFromLocation(loc2);
        if (city1 != null && city1.equalsIgnoreCase(city2)) return 0.7;

        String province1 = getProvinceFromLocation(loc1);
        String province2 = getProvinceFromLocation(loc2);
        if (province1 != null && province1.equalsIgnoreCase(province2)) return 0.4;

        return 0.2;
    }

    private String getCityFromLocation(String location) {
        if (location == null) return null;
        String[] parts = location.split(" ");
        if (parts.length >= 2) return parts[1];
        return null;
    }

    private String getProvinceFromLocation(String location) {
        if (location == null) return null;
        String[] parts = location.split(" ");
        if (parts.length >= 1) return parts[0];
        return null;
    }

    public List<String> suggestImprovements(User user) {
        List<String> suggestions = new ArrayList<>();
        
        Profile profile = profileRepository.findByUserId(user.getId()).orElse(null);
        Preference preference = preferenceRepository.findByUserId(user.getId()).orElse(null);

        if (profile != null) {
            if (profile.getBio() == null || profile.getBio().length() < 20) {
                suggestions.add("完善个人简介，至少20个字符可以让他人更好地了解您");
            }
            if (profile.getInterests() == null || profile.getInterests().size() < 3) {
                suggestions.add("添加至少3个兴趣爱好，有助于找到志同道合的匹配");
            }
            if (profile.getLocation() == null || profile.getLocation().isEmpty()) {
                suggestions.add("填写所在地区，便于找到附近的匹配对象");
            }
        }

        if (preference != null) {
            if (preference.getPreferredGender() == null) {
                suggestions.add("设置您偏好的性别类型");
            }
            if (preference.getMinAge() == null || preference.getMaxAge() == null) {
                suggestions.add("设置期望的年龄范围");
            }
        }

        if (suggestions.isEmpty()) {
            suggestions.add("您的资料已完善，继续保持！");
        }

        return suggestions;
    }
}
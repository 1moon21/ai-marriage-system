package org.example.ai.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.ai.dto.request.ProfileUpdateRequest;
import org.example.ai.dto.request.RegisterRequest;
import org.example.ai.dto.response.ProfileResponse;
import org.example.ai.dto.response.UserResponse;
import org.example.ai.entity.Profile;
import org.example.ai.entity.User;
import org.example.ai.repository.ProfileRepository;
import org.example.ai.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final ProfileRepository profileRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("用户名已存在");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("邮箱已被注册");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setGender(User.Gender.valueOf(request.getGender().toUpperCase()));
        user.setAge(request.getAge());
        user.setPhone(request.getPhone());

        User savedUser = userRepository.save(user);

        Profile profile = new Profile();
        profile.setUser(savedUser);
        profile.setRelationshipStatus(Profile.RelationshipStatus.SINGLE);
        profileRepository.save(profile);

        return toUserResponse(savedUser);
    }

    public UserResponse getCurrentUser() {
        User user = getCurrentUserEntity();
        return toUserResponse(user);
    }

    public User getCurrentUserEntity() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户未找到"));
    }

    @Transactional
    public ProfileResponse updateProfile(ProfileUpdateRequest request) {
        User user = getCurrentUserEntity();
        Profile profile = profileRepository.findByUserId(user.getId())
                .orElse(new Profile());

        profile.setUser(user);

        if (request.getBio() != null && !request.getBio().isEmpty()) profile.setBio(request.getBio());
        if (request.getOccupation() != null && !request.getOccupation().isEmpty()) profile.setOccupation(request.getOccupation());
        if (request.getEducation() != null && !request.getEducation().isEmpty()) profile.setEducation(request.getEducation());
        if (request.getLocation() != null && !request.getLocation().isEmpty()) profile.setLocation(request.getLocation());
        if (request.getHeight() != null) profile.setHeight(request.getHeight());
        if (request.getWeight() != null) profile.setWeight(request.getWeight());
        if (request.getRelationshipStatus() != null && !request.getRelationshipStatus().isEmpty()) {
            profile.setRelationshipStatus(Profile.RelationshipStatus.valueOf(request.getRelationshipStatus().toUpperCase()));
        }
        if (request.getInterests() != null) profile.setInterests(request.getInterests());
        if (request.getHobbies() != null) profile.setHobbies(request.getHobbies());
        if (request.getSmoking() != null) profile.setSmoking(request.getSmoking());
        if (request.getDrinking() != null) profile.setDrinking(request.getDrinking());

        Profile savedProfile = profileRepository.save(profile);
        return toProfileResponse(savedProfile);
    }

    public ProfileResponse getProfile(Long userId) {
        Profile profile = profileRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("个人资料未找到"));
        return toProfileResponse(profile);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));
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
}
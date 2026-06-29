package org.example.ai.repository;

import org.example.ai.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.gender = :gender AND u.id != :excludeId")
    List<User> findByGenderExcludingId(@Param("gender") User.Gender gender, @Param("excludeId") Long excludeId);

    @Query("SELECT u FROM User u WHERE u.age BETWEEN :minAge AND :maxAge AND u.id != :excludeId")
    List<User> findByAgeRangeExcludingId(@Param("minAge") Integer minAge, @Param("maxAge") Integer maxAge, @Param("excludeId") Long excludeId);
}
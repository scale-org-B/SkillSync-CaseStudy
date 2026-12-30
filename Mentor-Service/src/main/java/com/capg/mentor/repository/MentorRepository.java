package com.capg.mentor.repository;

import com.capg.mentor.entity.Mentor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MentorRepository extends JpaRepository<Mentor, Long> {

    long countByUserId(Long userId);

    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT m FROM Mentor m WHERE m.status = 'APPROVED' " +
            "AND (:skillId IS NULL OR m.mentorId IN (SELECT ms.mentorId FROM MentorSkill ms WHERE ms.skillId = :skillId)) " +
            "AND (:rating IS NULL OR m.rating >= :rating) " +
            "AND (:experience IS NULL OR m.experience >= :experience) " +
            "AND (:maxPrice IS NULL OR m.hourlyRate <= :maxPrice) " +
            "AND (cast(:startTime as timestamp) IS NULL OR cast(:endTime as timestamp) IS NULL OR m.mentorId IN " +
            "(SELECT a.mentorId FROM Availability a WHERE a.startTime <= :startTime AND a.endTime >= :endTime))")
    java.util.List<Mentor> searchMentors(
            @org.springframework.data.repository.query.Param("skillId") Long skillId,
            @org.springframework.data.repository.query.Param("rating") Double rating,
            @org.springframework.data.repository.query.Param("experience") Integer experience,
            @org.springframework.data.repository.query.Param("maxPrice") Double maxPrice,
            @org.springframework.data.repository.query.Param("startTime") java.time.LocalDateTime startTime,
            @org.springframework.data.repository.query.Param("endTime") java.time.LocalDateTime endTime
    );

}

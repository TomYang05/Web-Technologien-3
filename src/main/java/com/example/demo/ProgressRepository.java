package com.example.demo;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProgressRepository extends JpaRepository<ProgressEntry, Long> {

    List<ProgressEntry> findByLearnerIdOrderByLessonIdAsc(String learnerId);

    Optional<ProgressEntry> findByLearnerIdAndLessonId(String learnerId, int lessonId);

    void deleteByLearnerId(String learnerId);
}

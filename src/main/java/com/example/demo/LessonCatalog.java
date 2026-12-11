package com.example.demo;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Der Lernpfad aus der Datenbank: alle Meilensteine mit ihren Lektionen.
 * Wandelt die Entities in die Records um, mit denen der Rest des Backends arbeitet.
 */
@Component
@Transactional(readOnly = true)
public class LessonCatalog {

    private final MilestoneRepository repository;

    public LessonCatalog(MilestoneRepository repository) {
        this.repository = repository;
    }

    public List<Milestone> milestones() {
        return repository.findAllByOrderByNumberAsc().stream().map(MilestoneEntity::toMilestone).toList();
    }

    /** Alle Lektionen in Lernreihenfolge: Meilenstein für Meilenstein, Position für Position. */
    public List<Lesson> findAll() {
        return milestones().stream().flatMap(milestone -> milestone.lessons().stream()).toList();
    }

    public Optional<Milestone> findMilestone(int number) {
        return repository.findById(number).map(MilestoneEntity::toMilestone);
    }

    public Optional<Lesson> findLesson(int id) {
        return findAll().stream().filter(lesson -> lesson.id() == id).findFirst();
    }

    public Optional<Task> findTask(int id) {
        return findAll().stream()
                .flatMap(lesson -> lesson.tasks().stream())
                .filter(task -> task.id() == id)
                .findFirst();
    }
}

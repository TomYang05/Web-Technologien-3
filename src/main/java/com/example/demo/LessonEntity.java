package com.example.demo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** Tabelle lesson: gehört zu einem Meilenstein und hat Lesetexte und Aufgaben. */
@Entity
@Table(name = "lesson")
public class LessonEntity {

    @Id
    private int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "milestone_number")
    private MilestoneEntity milestone;

    @Column(name = "lesson_position", nullable = false)
    private int position;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 1000)
    private String goal;

    @OneToMany(mappedBy = "lesson", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    private List<ReadingEntity> readings = new ArrayList<>();

    @OneToMany(mappedBy = "lesson", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    private List<TaskEntity> tasks = new ArrayList<>();

    protected LessonEntity() {
    }

    static LessonEntity from(Lesson lesson, MilestoneEntity milestone) {
        LessonEntity entity = new LessonEntity();
        entity.id = lesson.id();
        entity.milestone = milestone;
        entity.position = lesson.position();
        entity.title = lesson.title();
        entity.goal = lesson.goal();
        for (int i = 0; i < lesson.readings().size(); i++) {
            entity.readings.add(ReadingEntity.from(lesson.readings().get(i), i, entity));
        }
        for (int i = 0; i < lesson.tasks().size(); i++) {
            entity.tasks.add(TaskEntity.from(lesson.tasks().get(i), i, entity));
        }
        return entity;
    }

    Lesson toLesson() {
        return new Lesson(id, milestone.number(), position, title, goal,
                readings.stream().map(ReadingEntity::toReading).toList(),
                tasks.stream().map(TaskEntity::toTask).toList());
    }
}

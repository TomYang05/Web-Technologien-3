package com.example.demo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/** Tabelle milestone: ein Meilenstein mit seinen Lektionen (eins zu viele, Lektion 4.6). */
@Entity
@Table(name = "milestone")
public class MilestoneEntity {

    @Id
    @Column(name = "milestone_number")
    private int number;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 1000)
    private String goal;

    private boolean implemented;

    @OneToMany(mappedBy = "milestone", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position")
    private List<LessonEntity> lessons = new ArrayList<>();

    protected MilestoneEntity() {
    }

    static MilestoneEntity from(Milestone milestone) {
        MilestoneEntity entity = new MilestoneEntity();
        entity.number = milestone.number();
        entity.title = milestone.title();
        entity.goal = milestone.goal();
        entity.implemented = milestone.implemented();
        milestone.lessons().forEach(lesson -> entity.lessons.add(LessonEntity.from(lesson, entity)));
        return entity;
    }

    int number() {
        return number;
    }

    Milestone toMilestone() {
        return new Milestone(number, title, goal, implemented,
                lessons.stream().map(LessonEntity::toLesson).toList());
    }
}

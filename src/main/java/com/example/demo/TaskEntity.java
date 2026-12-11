package com.example.demo;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

/**
 * Tabelle task: eine Aufgabe einer Lektion. Optionen und akzeptierte Antworten liegen in
 * eigenen Tabellen (task_option, task_answer), die Reihenfolge bleibt über die Spalte sort_order erhalten.
 */
@Entity
@Table(name = "task")
public class TaskEntity {

    @Id
    private int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "lesson_id")
    private LessonEntity lesson;

    @Column(name = "sort_order", nullable = false)
    private int position;

    @Enumerated(EnumType.STRING)
    @Column(name = "task_type", nullable = false)
    private TaskType type;

    @Column(nullable = false, length = 2000)
    private String question;

    @ElementCollection
    @CollectionTable(name = "task_option", joinColumns = @JoinColumn(name = "task_id"))
    @OrderColumn(name = "sort_order")
    @Column(name = "option_text", length = 500)
    private List<String> options = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "task_answer", joinColumns = @JoinColumn(name = "task_id"))
    @OrderColumn(name = "sort_order")
    @Column(name = "answer_text", length = 500)
    private List<String> acceptedAnswers = new ArrayList<>();

    @Column(nullable = false, length = 2000)
    private String explanation;

    private int xp;

    protected TaskEntity() {
    }

    static TaskEntity from(Task task, int position, LessonEntity lesson) {
        TaskEntity entity = new TaskEntity();
        entity.id = task.id();
        entity.lesson = lesson;
        entity.position = position;
        entity.type = task.type();
        entity.question = task.question();
        entity.options.addAll(task.options());
        entity.acceptedAnswers.addAll(task.acceptedAnswers());
        entity.explanation = task.explanation();
        entity.xp = task.xp();
        return entity;
    }

    Task toTask() {
        return new Task(id, type, question, List.copyOf(options), List.copyOf(acceptedAnswers), explanation, xp);
    }
}

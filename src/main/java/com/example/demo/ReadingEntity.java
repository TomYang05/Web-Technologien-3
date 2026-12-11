package com.example.demo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/** Tabelle reading: ein Lesetext einer Lektion. */
@Entity
@Table(name = "reading")
public class ReadingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "lesson_id")
    private LessonEntity lesson;

    @Column(name = "sort_order", nullable = false)
    private int position;

    @Column(nullable = false)
    private String title;

    @Column(name = "body", nullable = false, length = 10000)
    private String text;

    @Column(length = 10000)
    private String code;

    protected ReadingEntity() {
    }

    static ReadingEntity from(Reading reading, int position, LessonEntity lesson) {
        ReadingEntity entity = new ReadingEntity();
        entity.lesson = lesson;
        entity.position = position;
        entity.title = reading.title();
        entity.text = reading.text();
        entity.code = reading.code();
        return entity;
    }

    Reading toReading() {
        return new Reading(title, text, code);
    }
}

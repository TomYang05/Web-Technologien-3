package com.example.demo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

/**
 * Tabelle progress_entry: das beste Ergebnis eines Lernenden in einer Lektion.
 * Bis zum Login (M5) ist der Lernende eine zufällige ID, die der Browser erzeugt.
 */
@Entity
@Table(name = "progress_entry",
        uniqueConstraints = @UniqueConstraint(columnNames = {"learner_id", "lesson_id"}))
public class ProgressEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "learner_id", nullable = false, length = 36)
    private String learnerId;

    @Column(name = "lesson_id", nullable = false)
    private int lessonId;

    private int xp;

    private int accuracy;

    @Column(nullable = false)
    private Instant updatedAt;

    protected ProgressEntry() {
    }

    public ProgressEntry(String learnerId, int lessonId, int xp, int accuracy) {
        this.learnerId = learnerId;
        this.lessonId = lessonId;
        this.xp = xp;
        this.accuracy = accuracy;
        this.updatedAt = Instant.now();
    }

    /** Behält jeweils den besseren Wert, damit Wiederholen nichts verschlechtert. */
    void keepBest(int newXp, int newAccuracy) {
        xp = Math.max(xp, newXp);
        accuracy = Math.max(accuracy, newAccuracy);
        updatedAt = Instant.now();
    }

    public int getLessonId() {
        return lessonId;
    }

    public int getXp() {
        return xp;
    }

    public int getAccuracy() {
        return accuracy;
    }
}

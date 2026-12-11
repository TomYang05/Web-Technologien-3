package com.example.demo;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

/**
 * Lernfortschritt in der Datenbank (M4). Jeder Browser schickt seine Lerner-ID im Header
 * X-Learner-Id mit. Mit dem Login in M5 tritt an ihre Stelle der angemeldete Nutzer.
 */
@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    /** Ab so viel Prozent richtiger Antworten gilt eine Lektion als bestanden (wie im Frontend). */
    static final int PASS_ACCURACY = 50;

    static final String LEARNER_HEADER = "X-Learner-Id";

    record ProgressView(int lessonId, int xp, int accuracy) {
        static ProgressView of(ProgressEntry entry) {
            return new ProgressView(entry.getLessonId(), entry.getXp(), entry.getAccuracy());
        }
    }

    record ProgressRequest(int lessonId, int xp, int accuracy) {}

    private final ProgressRepository repository;
    private final LessonCatalog catalog;

    public ProgressController(ProgressRepository repository, LessonCatalog catalog) {
        this.repository = repository;
        this.catalog = catalog;
    }

    @GetMapping
    public List<ProgressView> all(@RequestHeader(LEARNER_HEADER) String learnerId) {
        return repository.findByLearnerIdOrderByLessonIdAsc(validLearner(learnerId)).stream()
                .map(ProgressView::of)
                .toList();
    }

    @PostMapping
    @Transactional
    public ResponseEntity<ProgressView> save(@RequestHeader(LEARNER_HEADER) String learnerId,
                                             @RequestBody ProgressRequest request) {
        String learner = validLearner(learnerId);
        Lesson lesson = catalog.findLesson(request.lessonId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lektion nicht gefunden"));

        int maxXp = lesson.tasks().stream().mapToInt(Task::xp).sum();
        if (request.accuracy() < PASS_ACCURACY || request.accuracy() > 100) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Bestanden ist eine Lektion ab " + PASS_ACCURACY + " % richtigen Antworten");
        }
        if (request.xp() < 0 || request.xp() > maxXp) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "In dieser Lektion gibt es höchstens " + maxXp + " XP");
        }

        return repository.findByLearnerIdAndLessonId(learner, lesson.id())
                .map(entry -> {
                    entry.keepBest(request.xp(), request.accuracy());
                    return ResponseEntity.ok(ProgressView.of(entry));
                })
                .orElseGet(() -> {
                    ProgressEntry entry = repository.save(
                            new ProgressEntry(learner, lesson.id(), request.xp(), request.accuracy()));
                    return ResponseEntity.status(HttpStatus.CREATED).body(ProgressView.of(entry));
                });
    }

    @DeleteMapping
    @Transactional
    public ResponseEntity<Void> reset(@RequestHeader(LEARNER_HEADER) String learnerId) {
        repository.deleteByLearnerId(validLearner(learnerId));
        return ResponseEntity.noContent().build();
    }

    // Nur echte UUIDs, damit niemand beliebige Texte als Lerner-ID speichert
    private static String validLearner(String learnerId) {
        try {
            return UUID.fromString(learnerId).toString();
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ungültige Lerner-ID");
        }
    }
}

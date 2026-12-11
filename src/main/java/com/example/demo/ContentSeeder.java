package com.example.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Spielt beim Start die Lerninhalte aus dem Curriculum in die Datenbank ein.
 * Die Java-DSL bleibt die Quelle: Geänderte Lektionen stehen nach einem Neustart in der Datenbank.
 * Der Lernfortschritt liegt in einer eigenen Tabelle und bleibt dabei erhalten.
 */
@Component
public class ContentSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ContentSeeder.class);

    private final MilestoneRepository milestones;

    public ContentSeeder(MilestoneRepository milestones) {
        this.milestones = milestones;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        milestones.deleteAll();
        // Erst löschen, dann einfügen: Die Lektionen behalten ihre IDs
        milestones.flush();

        List<Milestone> curriculum = Curriculum.milestones();
        milestones.saveAll(curriculum.stream().map(MilestoneEntity::from).toList());

        int lessonCount = curriculum.stream().mapToInt(milestone -> milestone.lessons().size()).sum();
        log.info("Lerninhalte eingespielt: {} Meilensteine, {} Lektionen", curriculum.size(), lessonCount);
    }
}

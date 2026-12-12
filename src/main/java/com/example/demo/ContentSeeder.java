package com.example.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

/**
 * Spielt beim Start die Lerninhalte aus dem Curriculum in die Datenbank ein.
 * Die Java-DSL bleibt die Quelle: Geänderte Lektionen stehen nach einem Neustart in der Datenbank.
 * Sind die Inhalte unverändert, wird nichts eingespielt. Das spart auf Render beim Aufwachen Zeit.
 * Der Lernfortschritt liegt in einer eigenen Tabelle und bleibt immer erhalten.
 */
@Component
public class ContentSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ContentSeeder.class);

    private final MilestoneRepository milestones;
    private final ContentVersionRepository versions;

    public ContentSeeder(MilestoneRepository milestones, ContentVersionRepository versions) {
        this.milestones = milestones;
        this.versions = versions;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<Milestone> curriculum = Curriculum.milestones();
        String fingerprint = fingerprint(curriculum);

        boolean unchanged = versions.findById(ContentVersion.SINGLE_ROW)
                .map(version -> version.getFingerprint().equals(fingerprint))
                .orElse(false);
        if (unchanged && milestones.count() > 0) {
            log.info("Lerninhalte unverändert, Einspielen übersprungen");
            return;
        }

        milestones.deleteAll();
        // Erst löschen, dann einfügen: Die Lektionen behalten ihre IDs
        milestones.flush();
        milestones.saveAll(curriculum.stream().map(MilestoneEntity::from).toList());
        versions.save(new ContentVersion(fingerprint));

        int lessonCount = curriculum.stream().mapToInt(milestone -> milestone.lessons().size()).sum();
        log.info("Lerninhalte eingespielt: {} Meilensteine, {} Lektionen", curriculum.size(), lessonCount);
    }

    /** SHA-256 über alle Inhalte. Records liefern in toString() jedes Feld, auch verschachtelt. */
    static String fingerprint(List<Milestone> curriculum) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(curriculum.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 fehlt in dieser Java-Installation", e);
        }
    }
}

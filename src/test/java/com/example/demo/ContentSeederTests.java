package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

/** Prüft, dass die Datenbank nach dem Start genau die Inhalte aus der Java-DSL enthält. */
@SpringBootTest
class ContentSeederTests {

    @Autowired
    LessonCatalog catalog;

    @Autowired
    ContentSeeder seeder;

    @Autowired
    ContentVersionRepository versions;

    private String storedFingerprint() {
        return versions.findById(ContentVersion.SINGLE_ROW).orElseThrow().getFingerprint();
    }

    @Test
    void databaseContainsTheWholeCurriculum() {
        assertEquals(Curriculum.milestones(), catalog.milestones());
        assertEquals(ContentSeeder.fingerprint(Curriculum.milestones()), storedFingerprint());
    }

    @Test
    void unchangedContentIsNotSeededAgain() {
        seeder.run(null);
        assertEquals(Curriculum.milestones(), catalog.milestones());
    }

    @Test
    void changedContentIsSeededAgain() {
        versions.save(new ContentVersion("veraltet"));

        seeder.run(null);

        assertEquals(Curriculum.milestones(), catalog.milestones());
        assertEquals(ContentSeeder.fingerprint(Curriculum.milestones()), storedFingerprint());
    }

    @Test
    void fingerprintChangesWithTheContent() {
        var milestones = Curriculum.milestones();
        var withoutLastMilestone = milestones.subList(0, milestones.size() - 1);
        assertNotEquals(ContentSeeder.fingerprint(milestones), ContentSeeder.fingerprint(withoutLastMilestone));
        assertEquals(ContentSeeder.fingerprint(milestones), ContentSeeder.fingerprint(Curriculum.milestones()));
    }
}

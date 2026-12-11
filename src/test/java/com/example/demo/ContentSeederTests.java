package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Prüft, dass die Datenbank nach dem Start genau die Inhalte aus der Java-DSL enthält. */
@SpringBootTest
class ContentSeederTests {

    @Autowired
    LessonCatalog catalog;

    @Autowired
    ContentSeeder seeder;

    @Test
    void databaseContainsTheWholeCurriculum() {
        assertEquals(Curriculum.milestones(), catalog.milestones());
    }

    @Test
    void seedingAgainKeepsTheContentIdentical() {
        seeder.run(null);
        assertEquals(Curriculum.milestones(), catalog.milestones());
    }
}

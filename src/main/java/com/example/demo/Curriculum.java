package com.example.demo;

import java.util.List;

/**
 * Die Quelle aller Lerninhalte: die Meilensteine, wie sie in MilestoneOne … Five geschrieben sind.
 * Beim Start spielt ContentSeeder sie in die Datenbank ein.
 */
public final class Curriculum {

    private Curriculum() {
    }

    public static List<Milestone> milestones() {
        return List.of(
                MilestoneOne.create(),
                MilestoneTwo.create(),
                MilestoneThree.create(),
                MilestoneFour.create(),
                MilestoneFive.create());
    }
}

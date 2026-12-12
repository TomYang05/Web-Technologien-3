# Project RekSai – Backend

Spring-Boot-Backend von **Project RekSai**, einer Lernplattform, die Schritt für Schritt beibringt,
wie man genau dieses Projekt baut. Es liefert den Lernpfad (Meilensteine, Lektionen, Lesetexte,
Aufgaben) als JSON, prüft die Antworten und speichert den Lernfortschritt in PostgreSQL.

Das Frontend (Vue 3) liegt in
[Web-tech3-todo-frontend](https://github.com/TomYang05/Web-tech3-todo-frontend). Dort steht auch
die ausführliche Beschreibung des ganzen Projekts.

## Schnellstart

Voraussetzung: **JDK 25** (Gradle wird über den Wrapper mitgebracht). Eine eigene
Datenbank-Installation braucht es lokal nicht.

```sh
./gradlew bootRun     # Server auf http://localhost:8080, lokal mit H2-Datei in data/
./gradlew test        # alle Tests (mit H2 im Speicher)
./gradlew build       # Tests und ausführbares JAR in build/libs/
```

| Umgebung | Datenbank | Wie |
| --- | --- | --- |
| Lokal (`bootRun`) | H2 als Datei in `data/` | Profil `local`, setzt `build.gradle` automatisch. Daten überstehen Neustarts. Ordner löschen = frisch anfangen |
| Tests | H2 im Speicher | Profil `test` |
| Render | PostgreSQL | Umgebungsvariablen `DB_URL`, `DB_USER`, `DB_PASSWORD` |

H2 läuft im PostgreSQL-Modus und ist nur beim lokalen Start dabei, nicht im JAR für Render.
Beim Start spielt das Backend die Lerninhalte aus der Java-DSL in die Datenbank ein und legt
fehlende Tabellen selbst an.

## Konfiguration

| Variable | Standard | Zweck |
| --- | --- | --- |
| `PORT` | `8080` | Server-Port, z. B. von Render vorgegeben |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Erlaubte Frontend-URLs, komma-getrennt |
| `DB_URL` | `jdbc:postgresql://localhost:5432/reksai` | JDBC-URL der PostgreSQL-Datenbank |
| `DB_USER` | `reksai` | Datenbank-Nutzer |
| `DB_PASSWORD` | leer | Datenbank-Passwort |
| `SPRING_PROFILES_ACTIVE` | `local` bei `bootRun` | Lokal gegen PostgreSQL statt H2: auf `default` setzen |

### Hinweis zum kostenlosen Render-Plan

Render legt das Backend nach 15 Minuten ohne Anfragen schlafen. Die nächste Anfrage weckt es, das
dauert mit 0,1 CPU bis zu etwa zwei Minuten. Das Frontend zeigt währenddessen einen Hinweis. Das
Dockerfile startet die JVM mit Optionen für schnelleren Start, unveränderte Inhalte werden nicht neu
eingespielt.

### Datenbank auf Render

1. Auf Render eine **PostgreSQL**-Datenbank anlegen, in derselben Region wie das Backend.
2. Im Backend-Service unter *Environment* setzen:
   - `DB_URL` = `jdbc:postgresql://<Hostname>:5432/<Datenbank>`. Hostname und Datenbank stehen
     in der *Internal Database URL*. Render zeigt sie als `postgresql://nutzer:passwort@host/datenbank`,
     Spring braucht das `jdbc:`-Format ohne Nutzer und Passwort.
   - `DB_USER` und `DB_PASSWORD` aus denselben Angaben.
3. Neu deployen. Ohne diese Variablen startet das Backend auf Render nicht, weil es keine
   Datenbank findet.

## API

| Methode | Pfad | Antwort |
| --- | --- | --- |
| GET | `/api/milestones` | Meilensteine mit ihren Lektionen und `implemented`-Status |
| GET | `/api/lessons` | Alle Lektionen in Lernreihenfolge (Zusammenfassung) |
| GET | `/api/lessons/{id}` | Lektion mit Lesetexten und Aufgaben, ohne Lösungen. `404` bei unbekannter id |
| POST | `/api/tasks/{id}/check` | Body `{"answer": "..."}` → `{correct, solution, explanation, xp}` |
| GET | `/api/progress` | Fortschritt des Lernenden: `[{lessonId, xp, accuracy}]` |
| POST | `/api/progress` | Body `{lessonId, xp, accuracy}`. `201` neu, `200` verbessert, `400` unter 50 % oder unmögliche XP, `404` unbekannte Lektion |
| DELETE | `/api/progress` | Fortschritt des Lernenden löschen, `204` |

Die Fortschritt-Endpoints brauchen den Header `X-Learner-Id` mit einer UUID. Bis zum Login (M5)
erzeugt jeder Browser einmal eine zufällige ID, so hat jeder seinen eigenen Fortschritt. Pro
Lektion bleibt das beste Ergebnis gespeichert.

Beispiel:

```sh
curl -X POST http://localhost:8080/api/tasks/10201/check \
     -H "Content-Type: application/json" -d '{"answer": "int"}'
# {"correct":true,"solution":"int","explanation":"int steht für integer ...","xp":10}
```

## Aufbau

```
src/main/java/com/example/demo/
├── DemoApplication.java      Startklasse
├── WebConfig.java            CORS für /api/** (Origins aus CORS_ALLOWED_ORIGINS)
│
├── LessonController.java     Lernpfad-Endpoints und Antwort-Records (ohne Lösungen)
├── LessonCatalog.java        Liest den Lernpfad aus der Datenbank, wandelt Entities in Records um
├── ProgressController.java   Fortschritt lesen, speichern, löschen (Header X-Learner-Id)
│
├── Curriculum.java           Quelle der Inhalte: MilestoneOne … Five
├── MilestoneOne … Five.java  Die Inhalte der fünf Meilensteine
├── LessonFactory.java        Kleine DSL für Inhalte, vergibt IDs automatisch
├── ContentSeeder.java        Spielt die Inhalte beim Start in die Datenbank ein
│
├── Milestone, Lesson,        Records, mit denen API und DSL arbeiten
│   Reading, Task, TaskType,
│   LessonStep
│
├── MilestoneEntity.java      Tabelle milestone  ─┐
├── LessonEntity.java         Tabelle lesson      ├─ @OneToMany / @ManyToOne
├── ReadingEntity.java        Tabelle reading     │
├── TaskEntity.java           Tabelle task (+ task_option, task_answer)
├── ProgressEntry.java        Tabelle progress_entry: bestes Ergebnis pro Lernendem und Lektion
└── MilestoneRepository, ProgressRepository   Spring Data JPA
```

### Datenbank

```
milestone 1 ──< n lesson 1 ──< n reading
                      1 ──< n task 1 ──< n task_option
                                  1 ──< n task_answer

progress_entry (learner_id, lesson_id) eindeutig
```

- **Die Java-DSL bleibt die Quelle der Inhalte.** `ContentSeeder` vergleicht beim Start einen
  Fingerabdruck (SHA-256) der DSL mit dem in `content_version`. Nur wenn sich etwas geändert hat,
  löscht er die Inhalts-Tabellen und spielt die Lektionen neu ein.
- **Der Fortschritt ist davon getrennt.** `progress_entry` verweist nur über die Lektions-ID auf eine
  Lektion und übersteht deshalb das Neu-Einspielen.
- `implemented = false` (M5) heißt: Die Lektionen sind schon in der App, im Projekt-Code ist der
  Meilenstein noch nicht gebaut. Das Frontend zeigt dafür „Geplant“ an.

### Inhalte schreiben

Jede Lektion läuft gleich ab: **Lektion** (Ziel) → **Lesen** → **Lernen** → **Anwenden**.
In den `Milestone…`-Klassen sieht eine Lektion so aus:

```java
lesson(2, 8, "Listen mit v-for",
        "Du kannst für jeden Eintrag einer Liste ein Element erzeugen.",
        read("v-for", """
                Mit `v-for` erzeugt Vue für jedes Element eines Arrays ein HTML-Element.
                """, """
                <p v-for="wort in woerter" :key="wort.id">{{ wort.word }}</p>
                """),
        learn("Was gehört in :key?",
                List.of("Ein eindeutiger Wert wie die id", "Immer der Index"),
                "Ein eindeutiger Wert wie die id",
                "Über den Key erkennt Vue, welches Element welches ist."),
        apply("Ergänze das v-for ...",
                List.of("v-for=\"lesson in lessons\"", "v-for=\"lesson of lessons\""),
                "v-for=\"element in liste\""))
```

- **IDs:** Lektion = Meilenstein × 100 + Position (z. B. `208`), Aufgabe = Lektion × 100 +
  laufende Nummer (z. B. `20801`).
- **Reihenfolge:** `learn` kommt immer vor `apply`, egal in welcher Reihenfolge sie im Code stehen.
- **Lesetexte:** Leerzeilen trennen Absätze, `- ` am Zeilenanfang macht Aufzählungen,
  `` `Backticks` `` markieren Code.
- **Antworten prüfen:** Groß- und Kleinschreibung zählt, Leerzeichen um Satzzeichen nicht
  (`int x=5;` == `int x = 5 ;`). Bei `apply` kann man mehrere richtige Varianten angeben.

## Tests

| Testklasse | Prüft |
| --- | --- |
| `LessonControllerTests` | Endpoints, 404, keine Lösungen im JSON, XP-Vergabe, CORS, `implemented` |
| `ProgressControllerTests` | Speichern (`201`/`200`), Bestwert behalten, Lernende getrennt, `400`/`404` bei ungültigen Daten, Löschen, CORS mit `X-Learner-Id` |
| `ContentSeederTests` | Die Datenbank enthält nach dem Start genau die Inhalte der DSL, auch nach erneutem Einspielen |
| `CurriculumTests` | Inhalte: lückenlose Reihenfolge, alle Phasen in jeder Lektion, Lernen vor Anwenden, eindeutige IDs, jede Musterlösung wird akzeptiert |
| `TaskTests` | Normalisierung, falsche Antworten, MC-Lösung muss unter den Optionen sein |
| `DemoApplicationTests` | Anwendung startet |

Die Tests laufen mit einer H2-Datenbank im Speicher (Profil `test`, siehe
`src/test/resources/application-test.properties`). Dafür braucht es kein PostgreSQL.
Ein Tippfehler in einer Musterlösung oder eine fehlende Phase fällt schon beim Bauen auf.

package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ProgressControllerTests {

    @Autowired
    MockMvc mvc;

    // Jeder Test bekommt einen eigenen Lernenden, damit sich die Tests nicht gegenseitig stören
    private final String learner = UUID.randomUUID().toString();

    private void save(int lessonId, int xp, int accuracy, int expectedStatus) throws Exception {
        mvc.perform(post("/api/progress")
                        .header("X-Learner-Id", learner)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lessonId\":%d,\"xp\":%d,\"accuracy\":%d}".formatted(lessonId, xp, accuracy)))
                .andExpect(status().is(expectedStatus));
    }

    @Test
    void newLearnerHasNoProgress() throws Exception {
        mvc.perform(get("/api/progress").header("X-Learner-Id", learner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void savesPassedLessonWith201() throws Exception {
        save(101, 45, 100, 201);

        mvc.perform(get("/api/progress").header("X-Learner-Id", learner))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].lessonId").value(101))
                .andExpect(jsonPath("$[0].xp").value(45))
                .andExpect(jsonPath("$[0].accuracy").value(100));
    }

    @Test
    void keepsTheBestResultWhenRepeating() throws Exception {
        save(101, 45, 100, 201);
        save(101, 25, 50, 200);

        mvc.perform(get("/api/progress").header("X-Learner-Id", learner))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].xp").value(45))
                .andExpect(jsonPath("$[0].accuracy").value(100));
    }

    @Test
    void learnersDoNotSeeEachOthersProgress() throws Exception {
        save(101, 45, 100, 201);

        mvc.perform(get("/api/progress").header("X-Learner-Id", UUID.randomUUID().toString()))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void rejectsFailedLessonsAndImpossibleXp() throws Exception {
        save(101, 10, 25, 400);
        save(101, 9999, 100, 400);
        save(999, 10, 100, 404);
    }

    @Test
    void rejectsMissingOrInvalidLearnerId() throws Exception {
        mvc.perform(get("/api/progress")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/progress").header("X-Learner-Id", "nicht-gueltig")).andExpect(status().isBadRequest());
    }

    @Test
    void resetDeletesOnlyOwnProgress() throws Exception {
        save(101, 45, 100, 201);

        mvc.perform(delete("/api/progress").header("X-Learner-Id", learner))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/progress").header("X-Learner-Id", learner))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void allowsTheLearnerHeaderFromTheFrontend() throws Exception {
        mvc.perform(options("/api/progress")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "DELETE")
                        .header("Access-Control-Request-Headers", "x-learner-id"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
    }
}

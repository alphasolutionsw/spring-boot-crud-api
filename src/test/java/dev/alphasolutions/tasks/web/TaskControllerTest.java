package dev.alphasolutions.tasks.web;

import dev.alphasolutions.tasks.domain.Task;
import dev.alphasolutions.tasks.domain.TaskStatus;
import dev.alphasolutions.tasks.service.TaskNotFoundException;
import dev.alphasolutions.tasks.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    TaskService service;

    private Task task(String title) {
        Task t = new Task();
        t.setTitle(title);
        t.setStatus(TaskStatus.TODO);
        return t;
    }

    @Test
    void createReturns201WithLocationHeader() throws Exception {
        given(service.create(any(TaskRequest.class))).willReturn(task("Ship it"));

        mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "Ship it", "description": "v0.1"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.title").value("Ship it"))
                .andExpect(jsonPath("$.status").value("TODO"));
    }

    @Test
    void createWithBlankTitleReturns400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title": "  "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Validation failed"))
                .andExpect(jsonPath("$.errors.title").value("title is required"));
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getUnknownIdReturns404ProblemDetail() throws Exception {
        given(service.get(99L)).willThrow(new TaskNotFoundException(99L));

        mvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Task 99 not found"));
    }

    @Test
    void invalidStatusFilterReturns400() throws Exception {
        mvc.perform(get("/api/tasks").param("status", "NOPE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteReturns204() throws Exception {
        mvc.perform(delete("/api/tasks/5"))
                .andExpect(status().isNoContent());

        verify(service).delete(eq(5L));
    }
}

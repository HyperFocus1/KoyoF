package com.koyof.KoyoTask;

import com.koyof.KoyoTask.application.port.in.GetTaskUseCase;
import com.koyof.KoyoTask.domain.model.TaskStatus;
import com.jayway.jsonpath.JsonPath;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskMovementTests {
    @Autowired private MockMvc mvc;
    @Autowired private GetTaskUseCase tasks;

    @Test
    void positionUpdatesColumnAndStatusTogetherAndKeepsCompletionTimeOnReorder() throws Exception {
        Client client = register("movement@example.com");
        Board board = createBoard(client);
        long taskId = createTask(client, board);
        long done = board.columnIds().getLast();

        MvcResult completed = mvc.perform(patch("/api/v1/tasks/{id}/position", taskId).servletPath("/api")
                        .cookie(client.cookies()).header("X-XSRF-TOKEN", client.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(moveJson(done, 0, "COMPLETED")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.columnId").value(done))
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.completedAt").isNotEmpty())
                .andReturn();
        String completedAt = JsonPath.read(completed.getResponse().getContentAsString(), "$.completedAt");
        assertThat(tasks.getById(taskId).getStatus()).isEqualTo(TaskStatus.COMPLETED);

        for (String body : List.of(moveJson(done, 0, "COMPLETED"),
                "{\"columnId\":%d,\"positionOrder\":0}".formatted(done))) {
            mvc.perform(patch("/api/v1/tasks/{id}/position", taskId).servletPath("/api")
                            .cookie(client.cookies()).header("X-XSRF-TOKEN", client.csrf())
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("COMPLETED"))
                    .andExpect(jsonPath("$.completedAt").value(completedAt));
        }

        long reopenedColumn = board.columnIds().get(1);
        mvc.perform(patch("/api/v1/tasks/{id}/position", taskId).servletPath("/api")
                        .cookie(client.cookies()).header("X-XSRF-TOKEN", client.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(moveJson(reopenedColumn, 0, "PENDING")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.columnId").value(reopenedColumn))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.completedAt").doesNotExist());
        var saved = tasks.getById(taskId);
        assertThat(saved.getColumnId()).isEqualTo(reopenedColumn);
        assertThat(saved.getStatus()).isEqualTo(TaskStatus.PENDING);
        assertThat(saved.getCompletedAt()).isNull();
    }

    @Test
    void invalidDestinationOrPositionDoesNotChangeColumnOrStatus() throws Exception {
        Client client = register("invalid-movement@example.com");
        Board board = createBoard(client);
        Board other = createBoard(client);
        long taskId = createTask(client, board);

        for (String body : List.of(moveJson(other.columnIds().getFirst(), 0, "COMPLETED"),
                moveJson(board.columnIds().getLast(), 99, "COMPLETED"))) {
            mvc.perform(patch("/api/v1/tasks/{id}/position", taskId).servletPath("/api")
                            .cookie(client.cookies()).header("X-XSRF-TOKEN", client.csrf())
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(status().isBadRequest());
            var saved = tasks.getById(taskId);
            assertThat(saved.getColumnId()).isEqualTo(board.columnIds().getFirst());
            assertThat(saved.getStatus()).isEqualTo(TaskStatus.PENDING);
            assertThat(saved.getCompletedAt()).isNull();
        }
    }

    @Test
    void columnsExposePositionXAndListTasksInHorizontalColumnOrder() throws Exception {
        Client client = register("column-position@example.com");
        Board board = createBoard(client);
        long taskId = createTask(client, board);
        long firstColumn = board.columnIds().getFirst();
        mvc.perform(patch("/api/v1/projects/{projectId}/columns/{columnId}/position", board.id(), firstColumn)
                        .servletPath("/api").cookie(client.cookies()).header("X-XSRF-TOKEN", client.csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"positionOrder\":3}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.positionX").value(3))
                .andExpect(jsonPath("$.positionY").doesNotExist());
        mvc.perform(get("/api/v1/projects/{id}/columns", board.id()).servletPath("/api").cookie(client.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[3].id").value(firstColumn))
                .andExpect(jsonPath("$[3].positionX").value(3));
        mvc.perform(get("/api/v1/projects/{id}/tasks", board.id()).servletPath("/api").cookie(client.cookies()))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(taskId));
    }

    private String moveJson(long columnId, int order, String status) {
        return "{\"columnId\":%d,\"positionOrder\":%d,\"status\":\"%s\"}".formatted(columnId, order, status);
    }

    private Client register(String email) throws Exception {
        MvcResult bootstrap = mvc.perform(get("/api/session").servletPath("/api"))
                .andExpect(status().isOk()).andReturn();
        Cookie csrf = cookie(bootstrap, "OPENF-XSRF-TOKEN");
        MvcResult registered = mvc.perform(post("/api/session/register").servletPath("/api")
                        .cookie(csrf).header("X-XSRF-TOKEN", csrf.getValue())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Ada","last_name":"Lovelace","email":"%s","password":"correct horse battery staple"}
                                """.formatted(email)))
                .andExpect(status().isOk()).andReturn();
        Cookie token = cookie(registered, "OPENF-XSRF-TOKEN");
        return new Client(new Cookie[]{cookie(registered, "KOYOSESSION"), token}, token.getValue());
    }

    private Board createBoard(Client client) throws Exception {
        MvcResult project = mvc.perform(post("/api/v1/projects").servletPath("/api")
                        .cookie(client.cookies()).header("X-XSRF-TOKEN", client.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Movimiento","description":"Pruebas del movimiento de tareas"}
                                """))
                .andExpect(status().isCreated()).andReturn();
        long projectId = ((Number) JsonPath.read(project.getResponse().getContentAsString(), "$.id")).longValue();
        MvcResult columns = mvc.perform(get("/api/v1/projects/{id}/columns", projectId)
                        .servletPath("/api").cookie(client.cookies()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].positionX").value(0))
                .andExpect(jsonPath("$[0].positionY").doesNotExist()).andReturn();
        List<Number> ids = JsonPath.read(columns.getResponse().getContentAsString(), "$[*].id");
        return new Board(projectId, ids.stream().map(Number::longValue).toList());
    }

    private long createTask(Client client, Board board) throws Exception {
        MvcResult created = mvc.perform(post("/api/v1/tasks").servletPath("/api")
                        .cookie(client.cookies()).header("X-XSRF-TOKEN", client.csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"projectId":%d,"columnId":%d,"title":"Mover esta tarea","priority":"MEDIUM"}
                                """.formatted(board.id(), board.columnIds().getFirst())))
                .andExpect(status().isCreated()).andReturn();
        return ((Number) JsonPath.read(created.getResponse().getContentAsString(), "$.id")).longValue();
    }

    private Cookie cookie(MvcResult result, String name) {
        return Arrays.stream(result.getResponse().getCookies())
                .filter(candidate -> name.equals(candidate.getName()))
                .filter(candidate -> candidate.getValue() != null && !candidate.getValue().isBlank())
                .reduce((first, last) -> last).orElseThrow();
    }

    private record Client(Cookie[] cookies, String csrf) {}
    private record Board(long id, List<Long> columnIds) {}
}

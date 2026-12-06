package dev.alphasolutions.tasks.service;

import dev.alphasolutions.tasks.domain.Task;
import dev.alphasolutions.tasks.domain.TaskStatus;
import dev.alphasolutions.tasks.repo.TaskRepository;
import dev.alphasolutions.tasks.web.TaskRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    TaskRepository repository;

    @InjectMocks
    TaskService service;

    @Test
    void createTrimsTitleAndDefaultsStatusToTodo() {
        when(repository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task created = service.create(new TaskRequest("  Write docs  ", "first pass", null, null));

        assertThat(created.getTitle()).isEqualTo("Write docs");
        assertThat(created.getStatus()).isEqualTo(TaskStatus.TODO);
    }

    @Test
    void getThrowsWhenTaskDoesNotExist() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(42L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessage("Task 42 not found");
    }

    @Test
    void updateKeepsCurrentStatusWhenNoneIsSent() {
        Task existing = new Task();
        existing.setTitle("old");
        existing.setStatus(TaskStatus.IN_PROGRESS);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Task updated = service.update(1L, new TaskRequest("new title", null, null, null));

        assertThat(updated.getTitle()).isEqualTo("new title");
        assertThat(updated.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
    }

    @Test
    void updateChangesStatusWhenSent() {
        Task existing = new Task();
        existing.setTitle("old");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Task updated = service.update(1L, new TaskRequest("old", null, TaskStatus.DONE, null));

        assertThat(updated.getStatus()).isEqualTo(TaskStatus.DONE);
    }

    @Test
    void deleteMissingTaskThrowsAndDeletesNothing() {
        when(repository.existsById(7L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(7L)).isInstanceOf(TaskNotFoundException.class);

        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    void listUsesStatusFilterOnlyWhenGiven() {
        var pageable = PageRequest.of(0, 10);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of()));
        when(repository.findByStatus(TaskStatus.DONE, pageable)).thenReturn(new PageImpl<>(List.of()));

        service.list(null, pageable);
        service.list(TaskStatus.DONE, pageable);

        verify(repository).findAll(pageable);
        verify(repository).findByStatus(TaskStatus.DONE, pageable);
    }
}

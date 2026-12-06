package dev.alphasolutions.tasks.repo;

import dev.alphasolutions.tasks.domain.Task;
import dev.alphasolutions.tasks.domain.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findByStatus(TaskStatus status, Pageable pageable);
}

package dev.alphasolutions.tasks.service;

import dev.alphasolutions.tasks.domain.Task;
import dev.alphasolutions.tasks.domain.TaskStatus;
import dev.alphasolutions.tasks.repo.TaskRepository;
import dev.alphasolutions.tasks.web.TaskRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public Page<Task> list(TaskStatus status, Pageable pageable) {
        return status == null
                ? repository.findAll(pageable)
                : repository.findByStatus(status, pageable);
    }

    public Task get(Long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    @Transactional
    public Task create(TaskRequest request) {
        Task task = new Task();
        apply(task, request);
        return repository.save(task);
    }

    @Transactional
    public Task update(Long id, TaskRequest request) {
        Task task = get(id);
        apply(task, request);
        return repository.save(task);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new TaskNotFoundException(id);
        }
        repository.deleteById(id);
    }

    private void apply(Task task, TaskRequest request) {
        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setDueDate(request.dueDate());
        // status is optional on create/update; keep the current one if not sent
        if (request.status() != null) {
            task.setStatus(request.status());
        }
    }
}

package com.example.taskmanager.service;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.User;
import com.example.taskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final UserService userService;

    public TaskService(TaskRepository taskRepository, UserService userService) {
        this.taskRepository = taskRepository;
        this.userService = userService;
    }

    public Task save(Task task) {
        if (task.getPriority() == null || task.getPriority().isBlank()) {
            task.setPriority(computeAutoPriority(task));
        }
        return taskRepository.save(task);
    }

    public void delete(Long id) {
        taskRepository.deleteById(id);
    }

    public Task findById(Long id) {
        return taskRepository.findById(id).orElseThrow();
    }

    public List<Task> findByUser(User user) {
        return taskRepository.findByUser(user);
    }

    public List<Task> findPendingByUser(User user) {
        return taskRepository.findByUserAndCompletedFalse(user);
    }

    public void markComplete(Long id) {
        Task t = findById(id);
        t.setCompleted(true);
        taskRepository.save(t);
    }

    public String computeAutoPriority(Task task) {
        LocalDate today = LocalDate.now();
        LocalDate deadline = task.getDeadline();

        long daysToDeadline = deadline == null ? Long.MAX_VALUE :
                ChronoUnit.DAYS.between(today, deadline);

        int score = 0;
        if (daysToDeadline <= 2) score += 5;
        else if (daysToDeadline <= 7) score += 3;
        else score += 1;

        if ("Work".equalsIgnoreCase(task.getCategory())) score += 2;

        if (task.getUser() != null) {
            int pending = taskRepository.findByUserAndCompletedFalse(task.getUser()).size();
            if (pending >= 10) score += 2;
            else if (pending >= 5) score += 1;
        }

        if (score >= 8) return "HIGH";
        if (score >= 4) return "MEDIUM";
        return "LOW";
    }
}

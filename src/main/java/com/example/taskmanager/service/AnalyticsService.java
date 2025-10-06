package com.example.taskmanager.service;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.User;
import com.example.taskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {
    private final TaskRepository taskRepository;

    public AnalyticsService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Map<String, Object> userAnalytics(User user) {
        Map<String, Object> map = new HashMap<>();
        long total = taskRepository.countByUser(user);
        long done = taskRepository.countByUserAndCompletedTrue(user);
        long overdue = taskRepository.findByUserAndDeadlineBeforeAndCompletedFalse(user, LocalDate.now()).size();

        map.put("total", total);
        map.put("completed", done);
        map.put("completionRate", total == 0 ? 0 : (done * 100.0 / total));
        map.put("overdue", overdue);

        Map<String, Long> perCategory = new HashMap<>();
        List<Task> tasks = taskRepository.findByUser(user);
        for (Task t : tasks) {
            String cat = t.getCategory() == null ? "Uncategorized" : t.getCategory();
            perCategory.put(cat, perCategory.getOrDefault(cat, 0L) + 1);
        }
        map.put("perCategory", perCategory);
        return map;
    }
}

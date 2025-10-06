package com.example.taskmanager.controller;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.User;
import com.example.taskmanager.repository.UserRepository;
import com.example.taskmanager.service.AnalyticsService;
import com.example.taskmanager.service.TaskService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/tasks")
public class TaskController {
    private final TaskService taskService;
    private final UserRepository userRepository;
    private final AnalyticsService analyticsService;

    public TaskController(TaskService taskService, UserRepository userRepository, AnalyticsService analyticsService) {
        this.taskService = taskService;
        this.userRepository = userRepository;
        this.analyticsService = analyticsService;
    }

    @GetMapping
    public String listTasks(Authentication auth, Model model) {
        User user = userRepository.findByUsername(auth.getName());
        List<Task> tasks = taskService.findByUser(user);
        model.addAttribute("tasks", tasks);
        model.addAttribute("analytics", analyticsService.userAnalytics(user));
        return "tasks";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("task", new Task());
        model.addAttribute("categories", new String[]{"Work","Personal","Study","Other"});
        return "add-task";
    }

    @PostMapping("/add")
    public String addTask(@ModelAttribute Task task, Authentication auth) {
        User user = userRepository.findByUsername(auth.getName());
        task.setUser(user);
        task.setPriority(taskService.computeAutoPriority(task));
        taskService.save(task);
        return "redirect:/tasks";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Task t = taskService.findById(id);
        model.addAttribute("task", t);
        model.addAttribute("categories", new String[]{"Work","Personal","Study","Other"});
        return "edit-task";
    }

    @PostMapping("/edit/{id}")
    public String editTask(@PathVariable Long id, @ModelAttribute Task task) {
        Task existing = taskService.findById(id);
        existing.setTitle(task.getTitle());
        existing.setDescription(task.getDescription());
        existing.setCategory(task.getCategory());
        existing.setDeadline(task.getDeadline());
        existing.setPriority(taskService.computeAutoPriority(existing));
        taskService.save(existing);
        return "redirect:/tasks";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        taskService.delete(id);
        return "redirect:/tasks";
    }

    @GetMapping("/complete/{id}")
    public String complete(@PathVariable Long id) {
        taskService.markComplete(id);
        return "redirect:/tasks";
    }
}

package com.example.taskmanager.repository;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUser(User user);
    List<Task> findByUserAndCompletedFalse(User user);
    List<Task> findByDeadlineBetweenAndCompletedFalse(LocalDate start, LocalDate end);
    List<Task> findByUserAndDeadlineBeforeAndCompletedFalse(User user, LocalDate date);
    long countByUserAndCompletedTrue(User user);
    long countByUser(User user);
    List<Task> findByUserAndCategory(User user, String category);
}

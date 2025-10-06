package com.example.taskmanager.service;

import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.User;
import com.example.taskmanager.repository.TaskRepository;
import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ReminderService {
    private final TaskRepository taskRepository;
    private final UserService userService;
    private final MailSender mailSender;
    private final Logger log = LoggerFactory.getLogger(ReminderService.class);

    @Value("${task.reminder.enabled:true}")
    private boolean remindersEnabled;

    @Value("${task.reminder.hours-before:24}")
    private int hoursBefore;

    public ReminderService(TaskRepository taskRepository, UserService userService, MailSender mailSender) {
        this.taskRepository = taskRepository;
        this.userService = userService;
        this.mailSender = mailSender;
    }

    // Runs daily at 08:00
    @Scheduled(cron = "0 0 8 * * *")
    public void sendReminders() {
        if (!remindersEnabled) {
            log.info("Reminders disabled.");
            return;
        }

        LocalDate today = LocalDate.now();
        LocalDate target = today.plusDays(1);
        List<Task> tasks = taskRepository.findByDeadlineBetweenAndCompletedFalse(today, target.plusDays(7));

        for (Task t : tasks) {
            if (t.getDeadline() == null) continue;
            long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(today, t.getDeadline());
            if (daysLeft <= Math.max(1, hoursBefore / 24)) {
                sendReminder(t);
            }
        }
    }

    private void sendReminder(Task t) {
        User u = t.getUser();
        String to = u.getUsername();
        String subject = "Reminder: Task '" + t.getTitle() + "' is due on " + t.getDeadline();
        String text = "Hello " + u.getUsername() + ",\n\nYour task '" + t.getTitle() + "' is due on " + t.getDeadline()
                + ".\nPriority: " + t.getPriority() + "\n\nPlease complete it on time.\n\n- TaskManager";

        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setTo(to);
            mail.setSubject(subject);
            mail.setText(text);
            mailSender.send(mail);
            log.info("Sent reminder email to {} for task {}", to, t.getTitle());
        } catch (Exception ex) {
            log.info("Reminder (logged) to {}: {} - {}", to, subject, text);
        }
    }
}

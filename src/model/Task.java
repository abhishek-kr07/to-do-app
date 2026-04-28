package model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Represents a single Task in the To-Do application.
 * Implements Serializable for file persistence.
 * 
 * Fields:
 *  - id:          Unique identifier for each task
 *  - title:       Short name of the task
 *  - description: Detailed description
 *  - priority:    HIGH / MEDIUM / LOW
 *  - status:      PENDING / IN_PROGRESS / COMPLETED
 *  - deadline:    Date and time by which the task should be done
 *  - createdAt:   Timestamp when the task was created
 */
public class Task implements Serializable {

    private static final long serialVersionUID = 1L;

    /** Formatter used for displaying dates in "dd-MM-yyyy HH:mm" format. */
    public static final DateTimeFormatter DISPLAY_FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    // ─── Fields ─────────────────────────────────────────────────────────────
    private final String id;
    private String title;
    private String description;
    private Priority priority;
    private Status status;
    private LocalDateTime deadline;
    private final LocalDateTime createdAt;

    // ─── Constructor ─────────────────────────────────────────────────────────
    /**
     * Constructs a new Task with all required fields.
     *
     * @param title       Short task name (mandatory)
     * @param description Optional details about the task
     * @param priority    Task priority level
     * @param deadline    Deadline date/time (can be null if no deadline)
     */
    public Task(String title, String description, Priority priority, LocalDateTime deadline) {
        this.id          = UUID.randomUUID().toString();
        this.title       = title;
        this.description = description;
        this.priority    = priority;
        this.status      = Status.PENDING;   // New tasks always start as PENDING
        this.deadline    = deadline;
        this.createdAt   = LocalDateTime.now();
    }

    // ─── Getters & Setters ───────────────────────────────────────────────────

    public String getId() { return id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    // ─── Business Logic ──────────────────────────────────────────────────────

    /**
     * Returns true if the task has a deadline that is in the past
     * and the task is not yet completed.
     */
    public boolean isOverdue() {
        return deadline != null
                && LocalDateTime.now().isAfter(deadline)
                && status != Status.COMPLETED;
    }

    /**
     * Returns true if the task has been marked as COMPLETED.
     */
    public boolean isCompleted() {
        return status == Status.COMPLETED;
    }

    /**
     * Returns a human-readable deadline string, or "No Deadline" if null.
     */
    public String getFormattedDeadline() {
        return (deadline == null) ? "No Deadline" : deadline.format(DISPLAY_FORMATTER);
    }

    /**
     * Returns a human-readable creation timestamp.
     */
    public String getFormattedCreatedAt() {
        return createdAt.format(DISPLAY_FORMATTER);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %s | Due: %s",
                priority.getLabel(), title, status.getLabel(),
                isOverdue() ? "OVERDUE" : "On Track", getFormattedDeadline());
    }
}

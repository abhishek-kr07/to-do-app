package manager;

import model.Priority;
import model.Status;
import model.Task;

import java.io.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * TaskManager acts as the central data-access layer for the application.
 * It holds all tasks in an ArrayList and exposes methods to:
 *   - addTask, editTask, deleteTask, markTaskCompleted
 *   - searchTasks, filterTasks
 *   - updateProgress (returns stats)
 *   - sortByPriority, sortByDeadline
 *   - saveToFile, loadFromFile (optional persistence)
 */
public class TaskManager {

    /** Path to the persistence file where tasks are saved. */
    private static final String SAVE_FILE = "tasks.dat";

    /** In-memory list of all tasks. */
    private ArrayList<Task> tasks;

    // ─── Constructor ─────────────────────────────────────────────────────────

    public TaskManager() {
        tasks = new ArrayList<>();
        loadFromFile(); // Attempt to load saved tasks on startup
    }

    // ─── CRUD Operations ─────────────────────────────────────────────────────

    /**
     * Adds a new task to the list and persists immediately.
     *
     * @param task The Task object to add
     */
    public void addTask(Task task) {
        tasks.add(task);
        saveToFile();
    }

    /**
     * Edits an existing task identified by ID with new values.
     * Returns true if found and updated, false otherwise.
     */
    public boolean editTask(String taskId, String newTitle, String newDescription,
                            Priority newPriority, Status newStatus,
                            java.time.LocalDateTime newDeadline) {
        for (Task t : tasks) {
            if (t.getId().equals(taskId)) {
                t.setTitle(newTitle);
                t.setDescription(newDescription);
                t.setPriority(newPriority);
                t.setStatus(newStatus);
                t.setDeadline(newDeadline);
                saveToFile();
                return true;
            }
        }
        return false;
    }

    /**
     * Deletes a task by ID.
     * Returns true if found and deleted, false otherwise.
     */
    public boolean deleteTask(String taskId) {
        boolean removed = tasks.removeIf(t -> t.getId().equals(taskId));
        if (removed) saveToFile();
        return removed;
    }

    /**
     * Marks a task as COMPLETED by ID.
     * Returns true if found, false otherwise.
     */
    public boolean markTaskCompleted(String taskId) {
        for (Task t : tasks) {
            if (t.getId().equals(taskId)) {
                t.setStatus(Status.COMPLETED);
                saveToFile();
                return true;
            }
        }
        return false;
    }

    // ─── Search & Filter ─────────────────────────────────────────────────────

    /**
     * Searches tasks whose title contains the keyword (case-insensitive).
     *
     * @param keyword Search term
     * @return Filtered list of matching tasks
     */
    public List<Task> searchTasks(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>(tasks);
        }
        String lower = keyword.toLowerCase();
        return tasks.stream()
                .filter(t -> t.getTitle().toLowerCase().contains(lower)
                          || t.getDescription().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    /**
     * Filters tasks by status. Pass null to include all statuses.
     *
     * @param status Status to filter by (or null for all)
     * @return Filtered list
     */
    public List<Task> filterByStatus(Status status) {
        if (status == null) return new ArrayList<>(tasks);
        return tasks.stream()
                .filter(t -> t.getStatus() == status)
                .collect(Collectors.toList());
    }

    /**
     * Filters tasks by priority. Pass null to include all priorities.
     *
     * @param priority Priority to filter by (or null for all)
     * @return Filtered list
     */
    public List<Task> filterByPriority(Priority priority) {
        if (priority == null) return new ArrayList<>(tasks);
        return tasks.stream()
                .filter(t -> t.getPriority() == priority)
                .collect(Collectors.toList());
    }

    /**
     * Filters tasks by both status and priority.
     * Pass null for either to skip that filter.
     */
    public List<Task> filterTasks(Status status, Priority priority) {
        return tasks.stream()
                .filter(t -> (status == null || t.getStatus() == status))
                .filter(t -> (priority == null || t.getPriority() == priority))
                .collect(Collectors.toList());
    }

    // ─── Sorting ─────────────────────────────────────────────────────────────

    /**
     * Returns a copy of the task list sorted by priority (HIGH → LOW).
     */
    public List<Task> sortByPriority() {
        return tasks.stream()
                .sorted(Comparator.comparingInt(t -> t.getPriority().ordinal()))
                .collect(Collectors.toList());
    }

    /**
     * Returns a copy of the task list sorted by deadline (earliest first).
     * Tasks with no deadline appear at the end.
     */
    public List<Task> sortByDeadline() {
        return tasks.stream()
                .sorted((a, b) -> {
                    if (a.getDeadline() == null && b.getDeadline() == null) return 0;
                    if (a.getDeadline() == null) return 1;
                    if (b.getDeadline() == null) return -1;
                    return a.getDeadline().compareTo(b.getDeadline());
                })
                .collect(Collectors.toList());
    }

    // ─── Progress Stats ───────────────────────────────────────────────────────

    /**
     * Returns an int array with progress stats:
     *   [0] = total tasks
     *   [1] = completed tasks
     *   [2] = percentage (0-100)
     *   [3] = overdue tasks
     *   [4] = pending tasks
     *   [5] = in-progress tasks
     */
    public int[] updateProgress() {
        int total     = tasks.size();
        int completed = (int) tasks.stream().filter(Task::isCompleted).count();
        int overdue   = (int) tasks.stream().filter(Task::isOverdue).count();
        int pending   = (int) tasks.stream().filter(t -> t.getStatus() == Status.PENDING).count();
        int inProg    = (int) tasks.stream().filter(t -> t.getStatus() == Status.IN_PROGRESS).count();
        int percent   = (total == 0) ? 0 : (completed * 100 / total);
        return new int[]{total, completed, percent, overdue, pending, inProg};
    }

    // ─── Accessors ────────────────────────────────────────────────────────────

    /** Returns the full task list (unmodified). */
    public ArrayList<Task> getAllTasks() {
        return tasks;
    }

    /** Finds a task by its ID. Returns null if not found. */
    public Task findById(String id) {
        return tasks.stream()
                .filter(t -> t.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    // ─── Persistence ─────────────────────────────────────────────────────────

    /**
     * Serializes the task list to a file for persistence between sessions.
     */
    @SuppressWarnings("unchecked")
    public void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new FileOutputStream(SAVE_FILE))) {
            oos.writeObject(tasks);
        } catch (IOException e) {
            // Non-critical: UI will still function without persistence
            System.err.println("Warning: Could not save tasks – " + e.getMessage());
        }
    }

    /**
     * Deserializes the task list from file on startup.
     */
    @SuppressWarnings("unchecked")
    public void loadFromFile() {
        File f = new File(SAVE_FILE);
        if (!f.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            tasks = (ArrayList<Task>) ois.readObject();
        } catch (Exception e) {
            System.err.println("Warning: Could not load tasks – " + e.getMessage());
            tasks = new ArrayList<>();
        }
    }
}

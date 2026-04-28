package ui;

import model.Priority;
import model.Status;
import model.Task;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * TaskTableModel — a custom DefaultTableModel backed by a List<Task>.
 *
 * Column layout:
 *   0: # (row number, read-only)
 *   1: Title
 *   2: Priority
 *   3: Status
 *   4: Deadline
 *   5: Created
 *   6: ID (hidden — used internally to identify a selected row's task)
 */
public class TaskTableModel extends DefaultTableModel {

    private static final String[] COLUMNS =
            {"#", "Title", "Priority", "Status", "Deadline", "Created", "ID"};

    private List<Task> tasks;

    // ─── Constructor ─────────────────────────────────────────────────────────

    public TaskTableModel(List<Task> tasks) {
        super(COLUMNS, 0);
        this.tasks = tasks;
        refresh(tasks);
    }

    // ─── Data Loading ─────────────────────────────────────────────────────────

    /**
     * Clears and re-populates the table from the given task list.
     *
     * @param taskList Updated task list to display
     */
    public void refresh(List<Task> taskList) {
        this.tasks = taskList;
        setRowCount(0); // clear all rows
        int row = 1;
        for (Task t : taskList) {
            addRow(new Object[]{
                    row++,
                    t.getTitle(),
                    t.getPriority().getLabel(),
                    t.getStatus().getLabel(),
                    t.getFormattedDeadline(),
                    t.getFormattedCreatedAt(),
                    t.getId()          // hidden column
            });
        }
    }

    // ─── Accessors ────────────────────────────────────────────────────────────

    /**
     * Returns the Task object corresponding to a given table row index.
     *
     * @param rowIndex Model row index (0-based)
     * @return Task at that row, or null if out of bounds
     */
    public Task getTaskAt(int rowIndex) {
        if (rowIndex < 0 || rowIndex >= tasks.size()) return null;
        return tasks.get(rowIndex);
    }

    // ─── Cell Editability ─────────────────────────────────────────────────────

    /** No cells are directly editable via the table. */
    @Override
    public boolean isCellEditable(int row, int col) {
        return false;
    }
}


/**
 * TaskCellRenderer — colors each row based on task state:
 *   • Overdue    → deep red tint
 *   • Completed  → muted green tint
 *   • HIGH       → red-orange badge for priority column
 *   • MEDIUM     → amber badge for priority column
 *   • LOW        → slate-blue badge for priority column
 */
class TaskCellRenderer extends DefaultTableCellRenderer {

    // Row background tints
    private static final Color ROW_OVERDUE    = new Color(80, 20, 20);
    private static final Color ROW_COMPLETED  = new Color(20, 60, 30);
    private static final Color ROW_DEFAULT    = new Color(28, 28, 45);
    private static final Color ROW_ALT        = new Color(22, 22, 38);
    private static final Color ROW_SELECT     = new Color(80, 70, 180);

    // Priority badge colors
    private static final Color PRI_HIGH   = new Color(220, 60,  60);
    private static final Color PRI_MEDIUM = new Color(220, 150, 30);
    private static final Color PRI_LOW    = new Color(70,  130, 200);

    // Text colors
    private static final Color TEXT_MAIN  = new Color(230, 230, 240);
    private static final Color TEXT_MUTED = new Color(150, 150, 170);

    private final TaskTableModel model;

    public TaskCellRenderer(TaskTableModel model) {
        this.model = model;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {

        super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        Task task = model.getTaskAt(row);
        if (task == null) return this;

        // ── Row background ────────────────────────────────────────────────
        if (isSelected) {
            setBackground(ROW_SELECT);
        } else if (task.isOverdue()) {
            setBackground(ROW_OVERDUE);
        } else if (task.isCompleted()) {
            setBackground(ROW_COMPLETED);
        } else {
            setBackground(row % 2 == 0 ? ROW_DEFAULT : ROW_ALT);
        }

        setForeground(TEXT_MAIN);
        setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // ── Priority column — colored label ──────────────────────────────
        if (column == 2 && value != null) {
            String priStr = value.toString();
            if (priStr.equals(Priority.HIGH.getLabel()))   setForeground(PRI_HIGH);
            else if (priStr.equals(Priority.MEDIUM.getLabel())) setForeground(PRI_MEDIUM);
            else if (priStr.equals(Priority.LOW.getLabel()))    setForeground(PRI_LOW);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
        }

        // ── Completed status — strike-through text ───────────────────────
        if (task.isCompleted() && column == 1) {
            setFont(new Font("Segoe UI", Font.ITALIC, 13));
            setForeground(new Color(120, 180, 120));
        }

        // ── # column — center-align ──────────────────────────────────────
        if (column == 0) {
            setHorizontalAlignment(SwingConstants.CENTER);
            setForeground(TEXT_MUTED);
        } else {
            setHorizontalAlignment(SwingConstants.LEFT);
        }

        // ── Deadline column — red if overdue ─────────────────────────────
        if (column == 4 && task.isOverdue()) {
            setForeground(new Color(255, 100, 100));
            setFont(new Font("Segoe UI", Font.BOLD, 13));
        }

        return this;
    }
}

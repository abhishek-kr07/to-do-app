package ui;

import manager.TaskManager;
import model.Priority;
import model.Status;
import model.Task;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/**
 * TaskDialog — a modal dialog for creating or editing a Task.
 *
 * Used both for "Add Task" and "Edit Task" operations.
 * After the user clicks Save, call {@link #getTask()} to retrieve
 * the created/updated task, or check {@link #isSaved()} to detect cancellation.
 */
public class TaskDialog extends JDialog {

    // ─── UI Components ────────────────────────────────────────────────────────
    private JTextField titleField;
    private JTextArea  descArea;
    private JComboBox<Priority> priorityCombo;
    private JComboBox<Status>   statusCombo;
    private JTextField deadlineField;    // "DD-MM-YYYY HH:MM"
    private JButton    saveBtn;
    private JButton    cancelBtn;

    // ─── State ────────────────────────────────────────────────────────────────
    private boolean saved = false;
    private Task    existingTask;        // null when adding a new task

    // ─── Colors & Fonts (shared with main frame) ─────────────────────────────
    private static final Color BG_DARK     = new Color(18, 18, 30);
    private static final Color BG_CARD     = new Color(28, 28, 45);
    private static final Color ACCENT      = new Color(108, 92, 231);
    private static final Color TEXT_MAIN   = new Color(230, 230, 240);
    private static final Color TEXT_MUTED  = new Color(150, 150, 170);
    private static final Color BORDER_COL  = new Color(50, 50, 75);
    private static final Font  FONT_LABEL  = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font  FONT_INPUT  = new Font("Segoe UI", Font.PLAIN, 13);

    // ─── Constructor ─────────────────────────────────────────────────────────

    /**
     * Creates the dialog.
     *
     * @param parent       Parent JFrame for modality
     * @param title        Dialog window title
     * @param taskToEdit   Existing task to pre-populate fields (null = new task)
     */
    public TaskDialog(JFrame parent, String title, Task taskToEdit) {
        super(parent, title, true);
        this.existingTask = taskToEdit;
        initComponents();
        if (taskToEdit != null) {
            populateFields(taskToEdit);
        }
        pack();
        setMinimumSize(new Dimension(480, 420));
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    // ─── UI Setup ─────────────────────────────────────────────────────────────

    private void initComponents() {
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(0, 0));

        // ── Header ──────────────────────────────────────────────────────────
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 14));
        header.setBackground(BG_CARD);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COL));

        JLabel headerLabel = new JLabel(getTitle());
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        headerLabel.setForeground(TEXT_MAIN);
        header.add(headerLabel);
        add(header, BorderLayout.NORTH);

        // ── Form Panel ──────────────────────────────────────────────────────
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(BG_DARK);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(6, 0, 6, 0);
        gbc.fill    = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Title
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 1;
        form.add(label("Task Title *"), gbc);
        gbc.gridy = 1;
        titleField = styledTextField();
        form.add(titleField, gbc);

        // Description
        gbc.gridy = 2;
        form.add(label("Description"), gbc);
        gbc.gridy = 3;
        descArea = new JTextArea(3, 30);
        descArea.setFont(FONT_INPUT);
        descArea.setBackground(BG_CARD);
        descArea.setForeground(TEXT_MAIN);
        descArea.setCaretColor(TEXT_MAIN);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COL, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(BorderFactory.createEmptyBorder());
        form.add(descScroll, gbc);

        // Priority & Status (side by side)
        gbc.gridy = 4; gbc.gridwidth = 1;
        JPanel rowPanel = new JPanel(new GridLayout(1, 2, 14, 0));
        rowPanel.setBackground(BG_DARK);

        JPanel leftP = new JPanel(new GridLayout(2, 1, 0, 4));
        leftP.setBackground(BG_DARK);
        leftP.add(label("Priority"));
        priorityCombo = styledCombo(Priority.values());
        leftP.add(priorityCombo);

        JPanel rightP = new JPanel(new GridLayout(2, 1, 0, 4));
        rightP.setBackground(BG_DARK);
        rightP.add(label("Status"));
        statusCombo = styledCombo(Status.values());
        rightP.add(statusCombo);

        rowPanel.add(leftP);
        rowPanel.add(rightP);
        form.add(rowPanel, gbc);

        // Deadline
        gbc.gridy = 5;
        form.add(label("Deadline (DD-MM-YYYY HH:MM)"), gbc);
        gbc.gridy = 6;
        deadlineField = styledTextField();
        deadlineField.setToolTipText("Format: DD-MM-YYYY HH:MM  e.g. 25-12-2025 18:30");
        form.add(deadlineField, gbc);

        add(form, BorderLayout.CENTER);

        // ── Button Row ──────────────────────────────────────────────────────
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 14));
        btnRow.setBackground(BG_DARK);
        btnRow.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COL));

        cancelBtn = new JButton("Cancel");
        styleButton(cancelBtn, new Color(60, 60, 85), TEXT_MUTED);
        cancelBtn.addActionListener(e -> dispose());

        saveBtn = new JButton("  Save Task  ");
        styleButton(saveBtn, ACCENT, Color.WHITE);
        saveBtn.addActionListener(e -> onSave());

        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        add(btnRow, BorderLayout.SOUTH);
    }

    /** Pre-fills the dialog fields from an existing task (edit mode). */
    private void populateFields(Task t) {
        titleField.setText(t.getTitle());
        descArea.setText(t.getDescription());
        priorityCombo.setSelectedItem(t.getPriority());
        statusCombo.setSelectedItem(t.getStatus());
        if (t.getDeadline() != null) {
            deadlineField.setText(t.getDeadline().format(Task.DISPLAY_FORMATTER));
        }
    }

    // ─── Action ───────────────────────────────────────────────────────────────

    /**
     * Validates inputs, builds/updates the Task object, sets saved=true, closes dialog.
     */
    private void onSave() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            showError("Task title cannot be empty.");
            titleField.requestFocus();
            return;
        }

        // Parse optional deadline
        LocalDateTime deadline = null;
        String dlStr = deadlineField.getText().trim();
        if (!dlStr.isEmpty()) {
            try {
                deadline = LocalDateTime.parse(dlStr, Task.DISPLAY_FORMATTER);
            } catch (DateTimeParseException ex) {
                showError("Invalid deadline format.\nPlease use: DD-MM-YYYY HH:MM");
                return;
            }
        }

        Priority priority = (Priority) priorityCombo.getSelectedItem();
        Status   status   = (Status)   statusCombo.getSelectedItem();

        if (existingTask == null) {
            // Creating a new task
            existingTask = new Task(title, descArea.getText().trim(), priority, deadline);
            existingTask.setStatus(status);
        } else {
            // Editing existing task
            existingTask.setTitle(title);
            existingTask.setDescription(descArea.getText().trim());
            existingTask.setPriority(priority);
            existingTask.setStatus(status);
            existingTask.setDeadline(deadline);
        }

        saved = true;
        dispose();
    }

    // ─── Accessors ────────────────────────────────────────────────────────────

    /** Returns the task object after the dialog is closed. */
    public Task getTask() { return existingTask; }

    /** Returns true if the user clicked Save (not Cancel). */
    public boolean isSaved() { return saved; }

    // ─── Style Helpers ────────────────────────────────────────────────────────

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_LABEL);
        l.setForeground(TEXT_MUTED);
        return l;
    }

    private JTextField styledTextField() {
        JTextField f = new JTextField();
        f.setFont(FONT_INPUT);
        f.setBackground(BG_CARD);
        f.setForeground(TEXT_MAIN);
        f.setCaretColor(TEXT_MAIN);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COL, 1),
                BorderFactory.createEmptyBorder(6, 9, 6, 9)));
        return f;
    }

    private <T> JComboBox<T> styledCombo(T[] items) {
        JComboBox<T> c = new JComboBox<>(items);
        c.setFont(FONT_INPUT);
        c.setBackground(BG_CARD);
        c.setForeground(TEXT_MAIN);
        c.setBorder(BorderFactory.createLineBorder(BORDER_COL, 1));
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? ACCENT : BG_CARD);
                setForeground(TEXT_MAIN);
                setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return this;
            }
        });
        return c;
    }

    private void styleButton(JButton btn, Color bg, Color fg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validation Error",
                JOptionPane.ERROR_MESSAGE);
    }
}

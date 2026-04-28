package ui;

import manager.TaskManager;
import model.Priority;
import model.Status;
import model.Task;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

/**
 * MainFrame — the primary application window for the To-Do List Manager.
 *
 * Layout:
 *   ┌─────────────────────────────────────────────┐
 *   │             HEADER / BANNER                 │
 *   ├─────────────────────────────────────────────┤
 *   │  [Search bar]  [Status filter] [Pri filter] │
 *   ├───────────────┬─────────────────────────────┤
 *   │               │                             │
 *   │  STATS PANEL  │       TASK TABLE            │
 *   │  (progress)   │                             │
 *   │               │                             │
 *   ├───────────────┴─────────────────────────────┤
 *   │         BOTTOM TOOLBAR (buttons)            │
 *   └─────────────────────────────────────────────┘
 */
public class MainFrame extends JFrame {

    // ─── Color Palette (Dark mode) ────────────────────────────────────────────
    static final Color BG_DARK    = new Color(18, 18, 30);
    static final Color BG_CARD    = new Color(28, 28, 45);
    static final Color BG_SIDEBAR = new Color(23, 23, 38);
    static final Color ACCENT     = new Color(108, 92, 231);
    static final Color ACCENT2    = new Color(162, 135, 255);
    static final Color SUCCESS    = new Color(52, 199, 89);
    static final Color DANGER     = new Color(255, 69,  58);
    static final Color WARNING    = new Color(255, 159, 10);
    static final Color INFO       = new Color(90, 200, 250);
    static final Color TEXT_MAIN  = new Color(230, 230, 240);
    static final Color TEXT_MUTED = new Color(150, 150, 170);
    static final Color BORDER_COL = new Color(50, 50, 75);

    // ─── Fonts ────────────────────────────────────────────────────────────────
    private static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font FONT_LABEL  = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FONT_PLAIN  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    private static final Font FONT_STAT   = new Font("Segoe UI", Font.BOLD, 28);

    // ─── Data ─────────────────────────────────────────────────────────────────
    private final TaskManager manager;
    private List<Task>        displayedTasks;  // current filtered/searched view

    // ─── UI Components ────────────────────────────────────────────────────────
    private JTable           taskTable;
    private TaskTableModel   tableModel;
    private JTextField       searchField;
    private JComboBox<String> statusFilter;
    private JComboBox<String> priorityFilter;
    private JComboBox<String> sortCombo;

    // Stat labels (sidebar)
    private JLabel lblTotal, lblCompleted, lblPending, lblOverdue, lblPercent;
    private JProgressBar progressBar;

    // ─── Constructor ─────────────────────────────────────────────────────────

    public MainFrame() {
        super("✅  TaskFlow — To-Do List Manager");
        manager       = new TaskManager();
        displayedTasks = new ArrayList<>(manager.getAllTasks());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setPreferredSize(new Dimension(1100, 700));
        setMinimumSize(new Dimension(900, 600));
        getContentPane().setBackground(BG_DARK);

        buildUI();
        pack();
        setLocationRelativeTo(null);   // centre on screen
        refreshTable();
        setVisible(true);

        // ── Timer: refresh overdue highlights every 60 seconds ──────────────
        new Timer(60_000, e -> refreshTable()).start();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  UI BUILD
    // ═══════════════════════════════════════════════════════════════════════════

    private void buildUI() {
        setLayout(new BorderLayout(0, 0));
        add(buildHeader(),    BorderLayout.NORTH);
        add(buildCenter(),    BorderLayout.CENTER);
        add(buildToolbar(),   BorderLayout.SOUTH);
    }

    // ─── Header ───────────────────────────────────────────────────────────────

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                // Gradient background
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(35, 20, 80),
                        getWidth(), 0, new Color(18, 18, 50));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        header.setOpaque(true);
        header.setPreferredSize(new Dimension(0, 72));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COL),
                BorderFactory.createEmptyBorder(0, 24, 0, 24)));

        // Left — logo + title
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);

        JLabel logo = new JLabel("✅");
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));

        JPanel titleStack = new JPanel(new GridLayout(2, 1, 0, 0));
        titleStack.setOpaque(false);
        JLabel title = new JLabel("TaskFlow");
        title.setFont(FONT_TITLE);
        title.setForeground(ACCENT2);
        JLabel sub = new JLabel("Personal To-Do & Task Manager");
        sub.setFont(FONT_SMALL);
        sub.setForeground(TEXT_MUTED);
        titleStack.add(title);
        titleStack.add(sub);

        left.add(logo);
        left.add(titleStack);

        // Right — filter row
        JPanel right = buildFilterRow();
        right.setOpaque(false);

        header.add(left,  BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    // ─── Filter Row ───────────────────────────────────────────────────────────

    private JPanel buildFilterRow() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 20));
        panel.setOpaque(false);

        // Search field
        searchField = new JTextField(16);
        searchField.setFont(FONT_PLAIN);
        searchField.setBackground(new Color(40, 40, 60));
        searchField.setForeground(TEXT_MAIN);
        searchField.setCaretColor(TEXT_MAIN);
        searchField.putClientProperty("JTextField.placeholderText", "🔍  Search tasks…");
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COL, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { applyFilters(); }
            public void removeUpdate(DocumentEvent e)  { applyFilters(); }
            public void changedUpdate(DocumentEvent e) { applyFilters(); }
        });
        panel.add(searchField);

        // Status filter
        statusFilter = headerCombo(new String[]{"All Status", "Pending", "In Progress", "Completed"});
        statusFilter.addActionListener(e -> applyFilters());
        panel.add(statusFilter);

        // Priority filter
        priorityFilter = headerCombo(new String[]{"All Priority", "High", "Medium", "Low"});
        priorityFilter.addActionListener(e -> applyFilters());
        panel.add(priorityFilter);

        // Sort combo
        sortCombo = headerCombo(new String[]{"Sort: Default", "Sort: Priority", "Sort: Deadline"});
        sortCombo.addActionListener(e -> applyFilters());
        panel.add(sortCombo);

        return panel;
    }

    // ─── Centre (Sidebar + Table) ─────────────────────────────────────────────

    private JSplitPane buildCenter() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buildSidebar(), buildTablePanel());
        split.setDividerLocation(230);
        split.setDividerSize(2);
        split.setBackground(BORDER_COL);
        split.setBorder(BorderFactory.createEmptyBorder());
        return split;
    }

    // ─── Sidebar (Stats) ──────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(BG_SIDEBAR);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER_COL),
                BorderFactory.createEmptyBorder(18, 14, 18, 14)));

        // ── Section title ────────────────────────────────────────────────
        JLabel sectionTitle = new JLabel("📊  Progress");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sectionTitle.setForeground(ACCENT2);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(sectionTitle);
        sidebar.add(Box.createVerticalStrut(16));

        // ── Progress bar ─────────────────────────────────────────────────
        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(true);
        progressBar.setString("0%");
        progressBar.setFont(new Font("Segoe UI", Font.BOLD, 11));
        progressBar.setForeground(ACCENT);
        progressBar.setBackground(new Color(40, 40, 60));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(200, 22));
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(progressBar);
        sidebar.add(Box.createVerticalStrut(22));

        // ── Stat cards ───────────────────────────────────────────────────
        lblTotal     = statLabel("0", "Total Tasks",     INFO);
        lblCompleted = statLabel("0", "Completed",        SUCCESS);
        lblPending   = statLabel("0", "Pending",          WARNING);
        lblOverdue   = statLabel("0", "Overdue",          DANGER);
        lblPercent   = statLabel("0%","Completion Rate",  ACCENT2);

        for (JPanel card : new JPanel[]{
                wrapStatCard(lblTotal,     "🗂"),
                wrapStatCard(lblCompleted, "✅"),
                wrapStatCard(lblPending,   "⏳"),
                wrapStatCard(lblOverdue,   "🔴"),
                wrapStatCard(lblPercent,   "📈")
        }) {
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(card);
            sidebar.add(Box.createVerticalStrut(10));
        }

        // ── Legend ───────────────────────────────────────────────────────
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(buildLegend());

        return sidebar;
    }

    /** Creates a big number label + subtitle for the stats sidebar. */
    private JLabel statLabel(String value, String subtitle, Color color) {
        JLabel l = new JLabel(value);
        l.setFont(FONT_STAT);
        l.setForeground(color);
        l.putClientProperty("subtitle", subtitle);
        return l;
    }

    /** Wraps a stat label in a card panel with an emoji icon. */
    private JPanel wrapStatCard(JLabel numLabel, String emoji) {
        JPanel card = new JPanel(new BorderLayout(8, 0));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_COL, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));

        JLabel emojiLabel = new JLabel(emoji);
        emojiLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));

        JPanel textPane = new JPanel(new GridLayout(2, 1, 0, 2));
        textPane.setBackground(BG_CARD);
        textPane.add(numLabel);
        String subtitle = (String) numLabel.getClientProperty("subtitle");
        JLabel sub = new JLabel(subtitle != null ? subtitle : "");
        sub.setFont(FONT_SMALL);
        sub.setForeground(TEXT_MUTED);
        textPane.add(sub);

        card.add(emojiLabel, BorderLayout.WEST);
        card.add(textPane,   BorderLayout.CENTER);
        return card;
    }

    /** Builds the color legend at the bottom of the sidebar. */
    private JPanel buildLegend() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(BG_SIDEBAR);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Row Legend");
        title.setFont(new Font("Segoe UI", Font.BOLD, 11));
        title.setForeground(TEXT_MUTED);
        p.add(title);
        p.add(Box.createVerticalStrut(6));
        p.add(legendItem(new Color(80, 20, 20),  "Overdue task"));
        p.add(Box.createVerticalStrut(4));
        p.add(legendItem(new Color(20, 60, 30),  "Completed task"));
        return p;
    }

    private JPanel legendItem(Color col, String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row.setBackground(BG_SIDEBAR);
        JPanel swatch = new JPanel();
        swatch.setBackground(col);
        swatch.setPreferredSize(new Dimension(14, 14));
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SMALL);
        lbl.setForeground(TEXT_MUTED);
        row.add(swatch);
        row.add(lbl);
        return row;
    }

    // ─── Table Panel ──────────────────────────────────────────────────────────

    private JPanel buildTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(BG_DARK);

        // Build model & table
        tableModel = new TaskTableModel(displayedTasks);
        taskTable  = new JTable(tableModel);
        styleTable();

        // Double-click to edit
        taskTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    onEditTask();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(taskTable);
        scroll.setBackground(BG_DARK);
        scroll.getViewport().setBackground(BG_DARK);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setBackground(BG_CARD);

        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    /** Applies all styling to the JTable. */
    private void styleTable() {
        taskTable.setFont(FONT_PLAIN);
        taskTable.setRowHeight(36);
        taskTable.setShowGrid(false);
        taskTable.setIntercellSpacing(new Dimension(0, 1));
        taskTable.setSelectionBackground(new Color(80, 70, 180));
        taskTable.setSelectionForeground(Color.WHITE);
        taskTable.setBackground(BG_DARK);
        taskTable.setForeground(TEXT_MAIN);
        taskTable.setFillsViewportHeight(true);

        // Header
        taskTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        taskTable.getTableHeader().setBackground(new Color(35, 35, 55));
        taskTable.getTableHeader().setForeground(TEXT_MUTED);
        taskTable.getTableHeader().setBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COL));
        taskTable.getTableHeader().setReorderingAllowed(false);

        // Column widths
        TableColumnModel cm = taskTable.getColumnModel();
        cm.getColumn(0).setPreferredWidth(40);  cm.getColumn(0).setMaxWidth(50);
        cm.getColumn(1).setPreferredWidth(260);
        cm.getColumn(2).setPreferredWidth(90);
        cm.getColumn(3).setPreferredWidth(110);
        cm.getColumn(4).setPreferredWidth(140);
        cm.getColumn(5).setPreferredWidth(140);
        // Hide ID column
        cm.getColumn(6).setMinWidth(0);
        cm.getColumn(6).setMaxWidth(0);
        cm.getColumn(6).setWidth(0);

        // Apply custom renderer to all columns
        TaskCellRenderer renderer = new TaskCellRenderer(tableModel);
        for (int i = 0; i < taskTable.getColumnCount(); i++) {
            taskTable.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    // ─── Toolbar ──────────────────────────────────────────────────────────────

    private JPanel buildToolbar() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        toolbar.setBackground(BG_CARD);
        toolbar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COL));

        JButton addBtn      = toolBtn("➕  Add Task",      ACCENT,                    "addTaskBtn");
        JButton editBtn     = toolBtn("✏️  Edit",          new Color(60, 100, 170),   "editTaskBtn");
        JButton deleteBtn   = toolBtn("🗑  Delete",        new Color(150, 40, 40),    "deleteTaskBtn");
        JButton completeBtn = toolBtn("✅  Mark Done",     new Color(40, 120, 70),    "markDoneBtn");
        JButton clearSearch = toolBtn("🔄  Reset Filters", new Color(60, 60, 85),     "resetBtn");

        addBtn.addActionListener(e      -> onAddTask());
        editBtn.addActionListener(e     -> onEditTask());
        deleteBtn.addActionListener(e   -> onDeleteTask());
        completeBtn.addActionListener(e -> onMarkComplete());
        clearSearch.addActionListener(e -> onResetFilters());

        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(deleteBtn);
        toolbar.add(completeBtn);
        toolbar.add(Box.createHorizontalStrut(10));
        toolbar.add(clearSearch);

        // Right side: keyboard hint
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 8));
        right.setOpaque(false);
        JLabel hint = new JLabel("💡 Double-click a row to edit");
        hint.setFont(FONT_SMALL);
        hint.setForeground(TEXT_MUTED);
        right.add(hint);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(BG_CARD);
        wrap.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_COL));
        wrap.add(toolbar, BorderLayout.WEST);
        wrap.add(right,   BorderLayout.EAST);
        return wrap;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  ACTIONS
    // ═══════════════════════════════════════════════════════════════════════════

    /** Opens the Add Task dialog and processes the result. */
    private void onAddTask() {
        TaskDialog dialog = new TaskDialog(this, "➕  Add New Task", null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            manager.addTask(dialog.getTask());
            refreshTable();
            showInfo("Task added successfully!", "Task Added");
        }
    }

    /** Opens the Edit Task dialog for the selected row. */
    private void onEditTask() {
        Task selected = getSelectedTask();
        if (selected == null) {
            showWarning("Please select a task to edit.");
            return;
        }
        TaskDialog dialog = new TaskDialog(this, "✏️  Edit Task", selected);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            Task updated = dialog.getTask();
            manager.editTask(updated.getId(),
                    updated.getTitle(), updated.getDescription(),
                    updated.getPriority(), updated.getStatus(), updated.getDeadline());
            refreshTable();
        }
    }

    /** Deletes the selected task after confirmation. */
    private void onDeleteTask() {
        Task selected = getSelectedTask();
        if (selected == null) {
            showWarning("Please select a task to delete.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "<html>Are you sure you want to delete:<br><b>" + selected.getTitle() + "</b>?</html>",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            manager.deleteTask(selected.getId());
            refreshTable();
            showInfo("Task deleted.", "Deleted");
        }
    }

    /** Marks the selected task as COMPLETED. */
    private void onMarkComplete() {
        Task selected = getSelectedTask();
        if (selected == null) {
            showWarning("Please select a task to mark as completed.");
            return;
        }
        if (selected.isCompleted()) {
            showInfo("This task is already completed.", "Already Done");
            return;
        }
        manager.markTaskCompleted(selected.getId());
        refreshTable();
        showInfo("\"" + selected.getTitle() + "\" marked as completed! 🎉", "Task Completed");
    }

    /** Resets all search and filter fields to defaults. */
    private void onResetFilters() {
        searchField.setText("");
        statusFilter.setSelectedIndex(0);
        priorityFilter.setSelectedIndex(0);
        sortCombo.setSelectedIndex(0);
        applyFilters();
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  FILTER / SORT / REFRESH
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Applies current search keyword and filter selections to produce displayedTasks,
     * then refreshes the table and stats.
     */
    private void applyFilters() {
        String keyword = searchField.getText().trim();

        // Determine status filter
        Status statusSel = null;
        int si = statusFilter.getSelectedIndex();
        if (si == 1) statusSel = Status.PENDING;
        else if (si == 2) statusSel = Status.IN_PROGRESS;
        else if (si == 3) statusSel = Status.COMPLETED;

        // Determine priority filter
        Priority priSel = null;
        int pi = priorityFilter.getSelectedIndex();
        if (pi == 1) priSel = Priority.HIGH;
        else if (pi == 2) priSel = Priority.MEDIUM;
        else if (pi == 3) priSel = Priority.LOW;

        // Start with search results
        List<Task> result = manager.searchTasks(keyword);

        // Apply status filter
        final Status fStatus = statusSel;
        final Priority fPri  = priSel;
        if (fStatus != null)
            result = result.stream().filter(t -> t.getStatus() == fStatus)
                    .collect(java.util.stream.Collectors.toList());
        if (fPri != null)
            result = result.stream().filter(t -> t.getPriority() == fPri)
                    .collect(java.util.stream.Collectors.toList());

        // Apply sort
        int sortIdx = sortCombo.getSelectedIndex();
        if (sortIdx == 1) {
            result.sort(java.util.Comparator.comparingInt(t -> t.getPriority().ordinal()));
        } else if (sortIdx == 2) {
            result.sort((a, b) -> {
                if (a.getDeadline() == null && b.getDeadline() == null) return 0;
                if (a.getDeadline() == null) return 1;
                if (b.getDeadline() == null) return -1;
                return a.getDeadline().compareTo(b.getDeadline());
            });
        }

        displayedTasks = result;
        tableModel.refresh(displayedTasks);
        updateStats();
    }

    /**
     * Refreshes the table from the full manager task list, then applies active filters.
     */
    private void refreshTable() {
        applyFilters();
    }

    /**
     * Pulls progress numbers from TaskManager and updates sidebar widgets.
     */
    private void updateStats() {
        int[] stats = manager.updateProgress();  // [total, completed, %, overdue, pending, inProgress]
        lblTotal.setText(String.valueOf(stats[0]));
        lblCompleted.setText(String.valueOf(stats[1]));
        lblPending.setText(String.valueOf(stats[4]));
        lblOverdue.setText(String.valueOf(stats[3]));
        lblPercent.setText(stats[2] + "%");
        progressBar.setValue(stats[2]);
        progressBar.setString(stats[2] + "%");
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Returns the Task object for the currently selected table row, or null.
     */
    private Task getSelectedTask() {
        int row = taskTable.getSelectedRow();
        if (row < 0) return null;
        return tableModel.getTaskAt(row);
    }

    /** Creates a styled toolbar button. */
    private JButton toolBtn(String text, Color bg, String name) {
        JButton btn = new JButton(text);
        btn.setName(name);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        // Hover effect
        Color hoverBg = bg.brighter();
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { btn.setBackground(hoverBg); }
            @Override public void mouseExited(MouseEvent e)  { btn.setBackground(bg); }
        });
        return btn;
    }

    /** Creates a styled header combo box. */
    private JComboBox<String> headerCombo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        c.setBackground(new Color(40, 40, 60));
        c.setForeground(TEXT_MAIN);
        c.setBorder(BorderFactory.createLineBorder(BORDER_COL, 1));
        c.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setBackground(isSelected ? ACCENT : new Color(40, 40, 60));
                setForeground(TEXT_MAIN);
                setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
                return this;
            }
        });
        return c;
    }

    private void showInfo(String msg, String title) {
        JOptionPane.showMessageDialog(this, msg, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void showWarning(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }
}

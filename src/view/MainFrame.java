// src/view/MainFrame.java
package view;

import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import model.Task;
import model.TaskDAO;

public class MainFrame extends JFrame {

    private JTextField searchField;
    private JComboBox<String> filterCombo;
    private JTable table;
    private TaskTableModel tableModel;
    private TaskDAO taskDAO;

    public MainFrame() {
        setTitle("To-Do List Manager");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        taskDAO = new TaskDAO();

        // TOP PANEL (Search + Filter)
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        topPanel.add(searchField);

        topPanel.add(new JLabel("Filter:"));
        filterCombo = new JComboBox<>(new String[]{
            "All", "Pending", "Done", "Deadline (Nearest)"
        });
        topPanel.add(filterCombo);
        add(topPanel, BorderLayout.NORTH);

        // TABLE
        tableModel = new TaskTableModel(taskDAO.getTasks(null, null, false));
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

// WARNA BARIS: hijau = DONE, merah = telat tapi belum DONE
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                TaskTableModel model = (TaskTableModel) table.getModel();
                model.Task t = null;
                try {
                    t = model.getTaskAt(row);
                } catch (Exception ignored) {
                }

                // Reset warna default dulu
                if (!isSelected) {
                    c.setForeground(Color.BLACK);
                    c.setBackground(Color.WHITE);
                }

                if (t != null) {
                    String status = t.getStatus();
                    LocalDate deadline = t.getDeadline();
                    LocalDate today = LocalDate.now();

                    if (!isSelected) {
                        if ("DONE".equalsIgnoreCase(status)) {
                            // hijau untuk yg selesai
                            c.setBackground(new Color(198, 239, 206)); // hijau muda
                            c.setForeground(new Color(0, 97, 0));      // hijau tua teks
                        } else if (deadline != null && deadline.isBefore(today)) {
                            // merah untuk yg sudah lewat deadline tapi belum selesai
                            c.setBackground(new Color(255, 199, 206)); // merah muda
                            c.setForeground(new Color(156, 0, 6));     // merah tua teks
                        }
                    }
                }

                return c;
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        add(new JScrollPane(table), BorderLayout.CENTER);

        // BOTTOM BUTTON PANEL
        JPanel bottomPanel = new JPanel();
        JButton addBtn = new JButton("Add Task");
        JButton editBtn = new JButton("Edit Task");
        JButton deleteBtn = new JButton("Delete Task");
        JButton doneBtn = new JButton("Mark as Done");
        JButton refreshBtn = new JButton("Refresh");

        bottomPanel.add(addBtn);
        bottomPanel.add(editBtn);
        bottomPanel.add(deleteBtn);
        bottomPanel.add(doneBtn);
        bottomPanel.add(refreshBtn);

        add(bottomPanel, BorderLayout.SOUTH);

        // EVENTS
        // Refresh table awal
        refreshTable();

        // Search realtime
        searchField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                refreshTable();
            }
        });

        // Filter berubah
        filterCombo.addActionListener(e -> refreshTable());

        // Add Task
        addBtn.addActionListener(e -> {
            TaskForm form = new TaskForm(this, null);
            form.setVisible(true);
            Task newTask = form.getTask();
            if (newTask != null) {
                taskDAO.insert(newTask);
                refreshTable();
            }
        });

        // Edit Task
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a task.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Task selected = tableModel.getTaskAt(row);
            TaskForm form = new TaskForm(this, selected);
            form.setVisible(true);
            Task updated = form.getTask();
            if (updated != null) {
                taskDAO.update(updated);
                refreshTable();
            }
        });

        // Delete Task
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a task.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Task selected = tableModel.getTaskAt(row);
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Delete task: " + selected.getTaskName() + "?",
                    "Confirm Delete",
                    JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                taskDAO.delete(selected.getId());
                refreshTable();
            }
        });

        // Mark as Done
        doneBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Please select a task.", "Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Task selected = tableModel.getTaskAt(row);
            taskDAO.markDone(selected.getId());
            refreshTable();
        });

        // Refresh
        refreshBtn.addActionListener(e -> refreshTable());
    }

    private void refreshTable() {
        String keyword = searchField.getText().trim();
        String filter = (String) filterCombo.getSelectedItem();
        String statusFilter = null;
        boolean orderByDeadline = false;

        if ("Pending".equalsIgnoreCase(filter)) {
            statusFilter = "PENDING";
        } else if ("Done".equalsIgnoreCase(filter)) {
            statusFilter = "DONE";
        } else if ("Deadline (Nearest)".equalsIgnoreCase(filter)) {
            // tampilkan semua, tapi urut deadline
            statusFilter = null; // semua status
            orderByDeadline = true;
        } else {
            statusFilter = null;
        }

        List<Task> tasks = taskDAO.getTasks(
                keyword.isEmpty() ? null : keyword,
                statusFilter == null ? "ALL" : statusFilter,
                orderByDeadline
        );
        tableModel.setTasks(tasks);
    }
}

package view;

import model.Task;

import org.jdatepicker.impl.JDatePanelImpl;
import org.jdatepicker.impl.JDatePickerImpl;
import org.jdatepicker.impl.UtilDateModel;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Properties;

public class TaskForm extends JDialog {

    private JTextField taskField;
    private JDatePickerImpl datePicker;
    private JComboBox<String> statusCombo;
    private JButton saveBtn, cancelBtn;
    private Task task;
    private boolean isEditMode;

    public TaskForm(JFrame parent, Task existingTask) {
        super(parent, true);
        this.isEditMode = (existingTask != null);

        setTitle(isEditMode ? "Edit Task" : "Add Task");
        setSize(400, 230);
        setLayout(new GridBagLayout());
        setLocationRelativeTo(parent);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Label + Task Name
        gbc.gridx = 0;
        gbc.gridy = 0;
        add(new JLabel("Task Name:"), gbc);

        taskField = new JTextField();
        gbc.gridx = 1;
        gbc.gridy = 0;
        add(taskField, gbc);

        // Label + Deadline (DatePicker)
        gbc.gridx = 0;
        gbc.gridy = 1;
        add(new JLabel("Deadline:"), gbc);

        UtilDateModel model = new UtilDateModel();
        Properties p = new Properties();
        p.put("text.today", "Today");
        p.put("text.month", "Month");
        p.put("text.year", "Year");

        JDatePanelImpl datePanel = new JDatePanelImpl(model, p);
        datePicker = new JDatePickerImpl(datePanel, new DateLabelFormatter());

        gbc.gridx = 1;
        gbc.gridy = 1;
        add(datePicker, gbc);

        // Status
        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("Status:"), gbc);

        statusCombo = new JComboBox<>(new String[]{"PENDING", "DONE"});
        gbc.gridx = 1;
        gbc.gridy = 2;
        add(statusCombo, gbc);

        // Tombol
        saveBtn = new JButton(isEditMode ? "Update" : "Save");
        cancelBtn = new JButton("Cancel");

        JPanel btnPanel = new JPanel();
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        add(btnPanel, gbc);

        // Jika EDIT → isi data lama
        if (isEditMode && existingTask != null) {
            this.task = existingTask;
            taskField.setText(task.getTaskName());
            if (task.getDeadline() != null) {
                LocalDate ld = task.getDeadline();
                Date d = Date.from(ld.atStartOfDay(ZoneId.systemDefault()).toInstant());
                model.setValue(d);
            }
            statusCombo.setSelectedItem(task.getStatus());
        }

        // Event
        saveBtn.addActionListener(e -> onSave());
        cancelBtn.addActionListener(e -> {
            task = null;
            dispose();
        });
    }

    private void onSave() {
        String name = taskField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Task name is required.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        LocalDate deadline = null;
        try {
            Object val = datePicker.getModel().getValue();
            if (val != null && val instanceof Date) {
                Date d = (Date) val;
                deadline = d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            }
        } catch (Exception e) {
            // boleh null kalau tidak pilih tanggal
        }

        String status = (String) statusCombo.getSelectedItem();

        if (isEditMode && task != null) {
            task.setTaskName(name);
            task.setDeadline(deadline);
            task.setStatus(status);
        } else {
            task = new Task(name, deadline, status);
        }

        dispose();
    }

    public Task getTask() {
        return task;
    }
}

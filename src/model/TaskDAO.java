// src/model/TaskDAO.java
package model;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TaskDAO {

    public List<Task> getTasks(String keyword, String statusFilter, boolean orderByDeadline) {
        List<Task> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT id, task_name, deadline, status FROM tasks WHERE 1=1 ");

        // Search
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND LOWER(task_name) LIKE ? ");
        }

        // Status filter
        if (statusFilter != null && !statusFilter.equals("ALL")) {
            sql.append("AND status = ? ");
        }

        // Order
        if (orderByDeadline) {
            sql.append("ORDER BY deadline ASC NULLS LAST");
        } else {
            sql.append("ORDER BY id DESC");
        }

        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            int index = 1;

            if (keyword != null && !keyword.trim().isEmpty()) {
                ps.setString(index++, "%" + keyword.toLowerCase() + "%");
            }

            if (statusFilter != null && !statusFilter.equals("ALL")) {
                ps.setString(index++, statusFilter);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                int id = rs.getInt("id");
                String taskName = rs.getString("task_name");
                Date d = rs.getDate("deadline");
                LocalDate deadline = (d != null) ? d.toLocalDate() : null;
                String status = rs.getString("status");
                list.add(new Task(id, taskName, deadline, status));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    public void insert(Task task) {
        String sql = "INSERT INTO tasks (task_name, deadline, status) VALUES (?,?,?)";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, task.getTaskName());

            if (task.getDeadline() != null) {
                ps.setDate(2, Date.valueOf(task.getDeadline()));
            } else {
                ps.setNull(2, Types.DATE);
            }

            ps.setString(3, task.getStatus());
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void update(Task task) {
        String sql = "UPDATE tasks SET task_name = ?, deadline = ?, status = ? WHERE id = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, task.getTaskName());

            if (task.getDeadline() != null) {
                ps.setDate(2, Date.valueOf(task.getDeadline()));
            } else {
                ps.setNull(2, Types.DATE);
            }

            ps.setString(3, task.getStatus());
            ps.setInt(4, task.getId());
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void markDone(int id) {
        String sql = "UPDATE tasks SET status = 'DONE' WHERE id = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

package com.trackit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class ItemRepository {

    @Autowired
    private JdbcTemplate jdbc;

    public List<Item> findAll() {
        return jdbc.query("SELECT * FROM items ORDER BY id DESC", new BeanPropertyRowMapper<>(Item.class));
    }


    public Item save(Item item) {
        String sql = "INSERT INTO items (name, description, status, reporter, date) VALUES (?, ?, ?, ?, ?) RETURNING *";
        Item savedItem = jdbc.queryForObject(sql, new BeanPropertyRowMapper<>(Item.class),
                item.getName(), item.getDescription(), item.getStatus(), item.getReporter(), item.getDate());

        logHistory(savedItem.getId(), "Item reported as lost");
        return savedItem;
    }


    public Item updateStatus(int id, String status) {
        String sql = "UPDATE items SET status = ? WHERE id = ? RETURNING *";
        Item updatedItem = jdbc.queryForObject(sql, new BeanPropertyRowMapper<>(Item.class), status, id);

        if ("retrieved".equalsIgnoreCase(status)) {
            logHistory(id, "Item marked as found");
        } else {
            logHistory(id, "Status updated to " + status);
        }
        return updatedItem;
    }

    public void delete(int id) {
        logHistory(id, "Item deleted");
        jdbc.update("DELETE FROM items WHERE id = ?", id);
    }

    public void logHistory(int itemId, String action) {
        String sql = "INSERT INTO item_history (item_id, action, timestamp) VALUES (?, ?, CURRENT_DATE)";
        jdbc.update(sql, itemId, action);
    }

    public List<ItemHistory> getHistory(int itemId) {
        String sql = "SELECT * FROM item_history WHERE item_id = ? ORDER BY timestamp DESC";
        return jdbc.query(sql, new BeanPropertyRowMapper<>(ItemHistory.class), itemId);
    }

    public List<ItemHistory> getAllHistory() {
        throw new UnsupportedOperationException("Unimplemented method 'getAllHistory'");
    }
}
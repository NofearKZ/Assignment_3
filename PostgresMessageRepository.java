package edu.your.repository;

import edu.your.model.Message;
import java.sql.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PostgresMessageRepository implements MessageRepository {
    private final String url;
    private final String user;
    private final String pass;

    public PostgresMessageRepository(String url, String user, String pass) {
        this.url = url; this.user = user; this.pass = pass;
    }

    private Connection getConn() throws SQLException {
        return DriverManager.getConnection(url, user, pass);
    }

    @Override
    public Message create(Message message) throws Exception {
        String sql = "INSERT INTO messages (sender_id, recipient_id, content, created_at, is_read) VALUES (?,?,?,?,?) RETURNING id";
        try (Connection c = getConn();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, message.getSenderId());
            ps.setString(2, message.getRecipientId());
            ps.setString(3, message.getContent());
            ps.setTimestamp(4, Timestamp.from(message.getCreatedAt() == null ? Instant.now() : message.getCreatedAt()));
            ps.setBoolean(5, message.isRead());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                message.setId(String.valueOf(rs.getInt("id")));
            }
            return message;
        }
    }

    @Override
    public Optional<Message> findById(String id) throws Exception {
        String sql = "SELECT * FROM messages WHERE id = ?";
        try (Connection c = getConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(id));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(map(rs));
            return Optional.empty();
        }
    }

    @Override
    public List<Message> findAll() throws Exception {
        String sql = "SELECT * FROM messages ORDER BY created_at DESC";
        List<Message> list = new ArrayList<>();
        try (Connection c = getConn(); Statement st = c.createStatement()) {
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    @Override
    public Message update(Message message) throws Exception {
        String sql = "UPDATE messages SET sender_id=?, recipient_id=?, content=?, created_at=?, is_read=? WHERE id=?";
        try (Connection c = getConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, message.getSenderId());
            ps.setString(2, message.getRecipientId());
            ps.setString(3, message.getContent());
            ps.setTimestamp(4, Timestamp.from(message.getCreatedAt()));
            ps.setBoolean(5, message.isRead());
            ps.setInt(6, Integer.parseInt(message.getId()));
            ps.executeUpdate();
            return message;
        }
    }

    @Override
    public boolean delete(String id) throws Exception {
        String sql = "DELETE FROM messages WHERE id = ?";
        try (Connection c = getConn(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(id));
            return ps.executeUpdate() > 0;
        }
    }

    private Message map(ResultSet rs) throws SQLException {
        Message m = new Message();
        m.setId(String.valueOf(rs.getInt("id")));
        m.setSenderId(rs.getString("sender_id"));
        m.setRecipientId(rs.getString("recipient_id"));
        m.setContent(rs.getString("content"));
        Timestamp t = rs.getTimestamp("created_at");
        if (t != null) m.setCreatedAt(t.toInstant());
        m.setRead(rs.getBoolean("is_read"));
        return m;
    }
}

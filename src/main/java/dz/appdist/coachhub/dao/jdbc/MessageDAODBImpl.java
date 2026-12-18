package dz.appdist.coachhub.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dz.appdist.coachhub.dao.MessageDAO;
import dz.appdist.coachhub.model.Message;
import dz.appdist.coachhub.util.DBConnection;

/**
 * JDBC implementation of MessageDAO.
 */
public class MessageDAODBImpl implements MessageDAO {

    private static final String INSERT_SQL =
            "INSERT INTO messages (link_id, sender_id, body, sent_at, read_at) VALUES (?, ?, ?, ?, ?)";

    private static final String FIND_BY_ID_SQL =
            "SELECT id, link_id, sender_id, body, sent_at, read_at FROM messages WHERE id = ?";

    private static final String FIND_BY_LINK_ID_SQL =
            "SELECT id, link_id, sender_id, body, sent_at, read_at FROM messages WHERE link_id = ? ORDER BY sent_at ASC";

    private static final String FIND_BY_LINK_ID_AFTER_SQL =
            "SELECT id, link_id, sender_id, body, sent_at, read_at FROM messages WHERE link_id = ? AND id > ? ORDER BY sent_at ASC";

    private static final String FIND_UNREAD_BY_LINK_ID_SQL =
            "SELECT id, link_id, sender_id, body, sent_at, read_at FROM messages WHERE link_id = ? AND read_at IS NULL ORDER BY sent_at ASC";

    private static final String FIND_ALL_SQL =
            "SELECT id, link_id, sender_id, body, sent_at, read_at FROM messages ORDER BY sent_at ASC";

    private static final String UPDATE_SQL =
            "UPDATE messages SET read_at = ? WHERE id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM messages WHERE id=?";

    @Override
    public Message findById(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID_SQL)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapMessage(rs);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load chat messages.", e);
        }
        return null;
    }

    @Override
    public List<Message> findByLinkId(int linkId) {
        List<Message> messages = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_LINK_ID_SQL)) {

            stmt.setInt(1, linkId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                messages.add(mapMessage(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load chat messages.", e);
        }
        return messages;
    }

    @Override
    public List<Message> findByLinkIdAfter(int linkId, int afterId) {
        List<Message> messages = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_LINK_ID_AFTER_SQL)) {

            stmt.setInt(1, linkId);
            stmt.setInt(2, afterId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                messages.add(mapMessage(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load chat messages.", e);
        }
        return messages;
    }

    @Override
    public Message findUnreadByLinkId(int linkId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_UNREAD_BY_LINK_ID_SQL)) {

            stmt.setInt(1, linkId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapMessage(rs);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load unread chat messages.", e);
        }
        return null;
    }

    @Override
    public List<Message> findAll() {
        List<Message> messages = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_ALL_SQL);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                messages.add(mapMessage(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }

    @Override
    public void save(Message message) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, message.getLinkId());
            stmt.setInt(2, message.getSenderId());
            stmt.setString(3, message.getBody());
            stmt.setString(4, message.getSentAt());
            stmt.setString(5, message.getReadAt());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    message.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save chat message.", e);
        }
    }

    @Override
    public void update(Message message) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {

            stmt.setString(1, message.getReadAt());
            stmt.setInt(2, message.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private Message mapMessage(ResultSet rs) throws SQLException {
        Message message = new Message();
        message.setId(rs.getInt("id"));
        message.setLinkId(rs.getInt("link_id"));
        message.setSenderId(rs.getInt("sender_id"));
        message.setBody(rs.getString("body"));
        message.setSentAt(rs.getString("sent_at"));
        message.setReadAt(rs.getString("read_at"));
        return message;
    }
}
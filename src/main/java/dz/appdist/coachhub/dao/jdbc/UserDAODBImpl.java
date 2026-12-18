package dz.appdist.coachhub.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import dz.appdist.coachhub.dao.UserDAO;
import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.util.DBConnection;

/**
 * JDBC implementation of UserDAO.
 * Uses PreparedStatement only. No business logic.
 */
public class UserDAODBImpl implements UserDAO {

    private static final String INSERT_SQL =
            "INSERT INTO users (role, first_name, last_name, email, phone, birth_date, height_cm, password_hash, is_active, created_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

    private static final String FIND_BY_EMAIL_SQL =
            "SELECT id, role, first_name, last_name, email, phone, birth_date, height_cm, password_hash, is_active, created_at FROM users WHERE email = ?";

    private static final String FIND_BY_ID_SQL =
            "SELECT id, role, first_name, last_name, email, phone, birth_date, height_cm, password_hash, is_active, created_at FROM users WHERE id = ?";

    private static final String UPDATE_SQL =
            "UPDATE users SET role=?, first_name=?, last_name=?, email=?, phone=?, birth_date=?, height_cm=?, password_hash=?, is_active=?, updated_at=NOW() WHERE id=?";

    private static final String DELETE_SQL =
            "DELETE FROM users WHERE id=?";

    private static final String FIND_ALL_ACTIVE_SQL =
            "SELECT id, role, first_name, last_name, email, phone, birth_date, height_cm, password_hash, is_active, created_at FROM users WHERE is_active=TRUE";

    @Override
    public User findByEmail(String email) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_EMAIL_SQL)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapUser(rs);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not find user by email.", e);
        }
        return null;
    }

    @Override
    public User findById(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID_SQL)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapUser(rs);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not find user by id.", e);
        }
        return null;
    }

    @Override
    public List<User> findAllActive() {
        List<User> users = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_ALL_ACTIVE_SQL);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                users.add(mapUser(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load active users.", e);
        }
        return users;
    }

    @Override
    public void save(User user) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getRole());
            stmt.setString(2, user.getFirstName());
            stmt.setString(3, user.getLastName());
            stmt.setString(4, user.getEmail());
            if (user.getPhone() == null || user.getPhone().isBlank()) {
                stmt.setNull(5, Types.VARCHAR);
            } else {
                stmt.setString(5, user.getPhone());
            }
            if (user.getBirthDate() == null || user.getBirthDate().isBlank()) {
                stmt.setNull(6, Types.DATE);
            } else {
                stmt.setString(6, user.getBirthDate());
            }
            if (user.getHeightCm() <= 0.0) {
                stmt.setNull(7, Types.DECIMAL);
            } else {
                stmt.setDouble(7, user.getHeightCm());
            }
            stmt.setString(8, user.getPasswordHash());
            stmt.setBoolean(9, user.isActive());

            stmt.executeUpdate();

            // Get generated key (id)
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save user.", e);
        }
    }

    @Override
    public void update(User user) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {

            stmt.setString(1, user.getRole());
            stmt.setString(2, user.getFirstName());
            stmt.setString(3, user.getLastName());
            stmt.setString(4, user.getEmail());
            if (user.getPhone() == null || user.getPhone().isBlank()) {
                stmt.setNull(5, Types.VARCHAR);
            } else {
                stmt.setString(5, user.getPhone());
            }
            if (user.getBirthDate() == null || user.getBirthDate().isBlank()) {
                stmt.setNull(6, Types.DATE);
            } else {
                stmt.setString(6, user.getBirthDate());
            }
            if (user.getHeightCm() <= 0.0) {
                stmt.setNull(7, Types.DECIMAL);
            } else {
                stmt.setDouble(7, user.getHeightCm());
            }
            stmt.setString(8, user.getPasswordHash());
            stmt.setBoolean(9, user.isActive());
            stmt.setInt(10, user.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not update user.", e);
        }
    }

    @Override
    public void delete(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not delete user.", e);
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setRole(rs.getString("role"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone") == null ? "" : rs.getString("phone"));
        user.setBirthDate(rs.getString("birth_date") == null ? "" : rs.getString("birth_date"));
        user.setHeightCm(rs.getObject("height_cm") == null ? 0.0 : rs.getDouble("height_cm"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setActive(rs.getBoolean("is_active"));
        user.setCreatedAt(rs.getString("created_at"));
        return user;
    }
}
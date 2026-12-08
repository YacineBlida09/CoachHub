package dz.appdist.coachhub.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dz.appdist.coachhub.dao.CoachingLinkDAO;
import dz.appdist.coachhub.model.CoachingLink;
import dz.appdist.coachhub.util.DBConnection;

/**
 * JDBC implementation of CoachingLinkDAO.
 */
public class CoachingLinkDAODBImpl implements CoachingLinkDAO {

    private static final String INSERT_SQL =
            "INSERT INTO coaching_links (coach_id, trainee_id, status, created_at) VALUES (?, ?, ?, NOW())";

    private static final String FIND_BY_COACH_AND_TRAINEE_SQL =
            "SELECT id, coach_id, trainee_id, status, created_at FROM coaching_links WHERE coach_id = ? AND trainee_id = ?";

    private static final String FIND_BY_ID_SQL =
            "SELECT id, coach_id, trainee_id, status, created_at FROM coaching_links WHERE id = ?";

    private static final String FIND_BY_COACH_ID_SQL =
            "SELECT id, coach_id, trainee_id, status, created_at FROM coaching_links WHERE coach_id = ?";

    private static final String FIND_BY_TRAINEE_ID_SQL =
            "SELECT id, coach_id, trainee_id, status, created_at FROM coaching_links WHERE trainee_id = ?";

    private static final String FIND_BY_STATUS_SQL =
            "SELECT id, coach_id, trainee_id, status, created_at FROM coaching_links WHERE status = ?";

    private static final String UPDATE_SQL =
            "UPDATE coaching_links SET status = ?, updated_at = NOW() WHERE id = ?";

    private static final String DELETE_SQL =
            "DELETE FROM coaching_links WHERE id = ?";

    @Override
    public CoachingLink findByCoachAndTrainee(int coachId, int traineeId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_COACH_AND_TRAINEE_SQL)) {

            stmt.setInt(1, coachId);
            stmt.setInt(2, traineeId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapLink(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public CoachingLink findById(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID_SQL)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapLink(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public List<CoachingLink> findByCoachId(int coachId) {
        List<CoachingLink> links = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_COACH_ID_SQL)) {

            stmt.setInt(1, coachId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                links.add(mapLink(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return links;
    }

    @Override
    public List<CoachingLink> findByTraineeId(int traineeId) {
        List<CoachingLink> links = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_TRAINEE_ID_SQL)) {

            stmt.setInt(1, traineeId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                links.add(mapLink(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return links;
    }

    @Override
    public List<CoachingLink> findByStatus(String status) {
        List<CoachingLink> links = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_STATUS_SQL)) {

            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                links.add(mapLink(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return links;
    }

    @Override
    public void save(CoachingLink link) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, link.getCoachId());
            stmt.setInt(2, link.getTraineeId());
            stmt.setString(3, link.getStatus());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    link.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(CoachingLink link) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {

            stmt.setString(1, link.getStatus());
            stmt.setInt(2, link.getId());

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

    private CoachingLink mapLink(ResultSet rs) throws SQLException {
        CoachingLink link = new CoachingLink();
        link.setId(rs.getInt("id"));
        link.setCoachId(rs.getInt("coach_id"));
        link.setTraineeId(rs.getInt("trainee_id"));
        link.setStatus(rs.getString("status"));
        link.setCreatedAt(rs.getString("created_at"));
        return link;
    }
}
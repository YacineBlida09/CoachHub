package dz.appdist.coachhub.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dz.appdist.coachhub.dao.CoachingLinkDAO;
import dz.appdist.coachhub.model.CoachRecentActivity;
import dz.appdist.coachhub.model.CoachTraineeSummary;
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

    private static final String COUNT_ACTIVE_TRAINEES_BY_COACH_SQL =
            "SELECT COUNT(*) FROM coaching_links cl "
                    + "JOIN users u ON u.id = cl.trainee_id "
                    + "WHERE cl.coach_id = ? AND cl.status = 'ACTIVE' "
                    + "AND u.role = 'TRAINEE' AND u.is_active = TRUE";

    private static final String FIND_ACTIVE_TRAINEES_FOR_DASHBOARD_SQL =
            "SELECT u.id, u.first_name, u.last_name, u.email, cl.status, "
                    + "(SELECT MAX(ws.performed_on) FROM workout_sets ws "
                    + "WHERE ws.trainee_id = u.id) AS last_activity_date "
                    + "FROM coaching_links cl "
                    + "JOIN users u ON u.id = cl.trainee_id "
                    + "WHERE cl.coach_id = ? AND cl.status = 'ACTIVE' "
                    + "AND u.role = 'TRAINEE' AND u.is_active = TRUE "
                    + "ORDER BY u.last_name, u.first_name";

    private static final String FIND_RECENT_WORKOUT_ACTIVITY_BY_COACH_SQL =
            "SELECT u.first_name, u.last_name, ws.performed_on, "
                    + "COUNT(*) AS set_count, "
                    + "GROUP_CONCAT(DISTINCT ws.exercise_name ORDER BY ws.exercise_name "
                    + "SEPARATOR ', ') AS exercises "
                    + "FROM coaching_links cl "
                    + "JOIN users u ON u.id = cl.trainee_id "
                    + "JOIN workout_sets ws ON ws.trainee_id = u.id "
                    + "WHERE cl.coach_id = ? AND cl.status = 'ACTIVE' "
                    + "AND u.role = 'TRAINEE' AND u.is_active = TRUE "
                    + "GROUP BY u.id, u.first_name, u.last_name, ws.performed_on "
                    + "ORDER BY ws.performed_on DESC, u.last_name, u.first_name "
                    + "LIMIT ?";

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
            throw new IllegalStateException("Could not find coaching link.", e);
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
            throw new IllegalStateException("Could not find coaching link.", e);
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
            throw new IllegalStateException("Could not load coaching links.", e);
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
            throw new IllegalStateException("Could not save coaching link.", e);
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
            throw new IllegalStateException("Could not update coaching link.", e);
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

    @Override
    public int countActiveTraineesByCoachId(int coachId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(COUNT_ACTIVE_TRAINEES_BY_COACH_SQL)) {
            stmt.setInt(1, coachId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not count assigned trainees.", e);
        }
    }

    @Override
    public List<CoachTraineeSummary> findActiveTraineesForDashboard(int coachId) {
        List<CoachTraineeSummary> trainees = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(FIND_ACTIVE_TRAINEES_FOR_DASHBOARD_SQL)) {
            stmt.setInt(1, coachId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CoachTraineeSummary trainee = new CoachTraineeSummary();
                    trainee.setTraineeId(rs.getInt("id"));
                    trainee.setFirstName(rs.getString("first_name"));
                    trainee.setLastName(rs.getString("last_name"));
                    trainee.setEmail(rs.getString("email"));
                    trainee.setStatus(rs.getString("status"));
                    trainee.setLastActivityDate(rs.getString("last_activity_date"));
                    trainees.add(trainee);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load assigned trainees.", e);
        }
        return trainees;
    }

    @Override
    public List<CoachRecentActivity> findRecentWorkoutActivityByCoachId(int coachId, int limit) {
        List<CoachRecentActivity> activities = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt =
                     conn.prepareStatement(FIND_RECENT_WORKOUT_ACTIVITY_BY_COACH_SQL)) {
            stmt.setInt(1, coachId);
            stmt.setInt(2, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CoachRecentActivity activity = new CoachRecentActivity();
                    activity.setTraineeName(
                            rs.getString("first_name") + " " + rs.getString("last_name"));
                    activity.setPerformedOn(rs.getString("performed_on"));
                    activity.setSetCount(rs.getInt("set_count"));
                    activity.setExercises(rs.getString("exercises"));
                    activities.add(activity);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load recent trainee workouts.", e);
        }
        return activities;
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
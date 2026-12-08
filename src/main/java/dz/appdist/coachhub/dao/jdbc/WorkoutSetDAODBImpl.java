package dz.appdist.coachhub.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import dz.appdist.coachhub.dao.WorkoutSetDAO;
import dz.appdist.coachhub.model.WorkoutSet;
import dz.appdist.coachhub.util.DBConnection;

/**
 * JDBC implementation of WorkoutSetDAO.
 */
public class WorkoutSetDAODBImpl implements WorkoutSetDAO {

    private static final String INSERT_SQL =
            "INSERT INTO workout_sets (trainee_id, performed_on, exercise_name, weight_kg, reps, rir, unilateral, notes, created_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW())";

    private static final String FIND_BY_ID_SQL =
            "SELECT id, trainee_id, performed_on, exercise_name, weight_kg, reps, rir, unilateral, notes, created_at FROM workout_sets WHERE id = ?";

    private static final String FIND_BY_TRAINEE_AND_EXERCISE_SQL =
            "SELECT id, trainee_id, performed_on, exercise_name, weight_kg, reps, rir, unilateral, notes, created_at FROM workout_sets WHERE trainee_id = ? AND exercise_name = ?";

    private static final String FIND_BY_TRAINEE_ID_SQL =
            "SELECT id, trainee_id, performed_on, exercise_name, weight_kg, reps, rir, unilateral, notes, created_at FROM workout_sets WHERE trainee_id = ? ORDER BY performed_on DESC, id DESC";

    private static final String FIND_BY_TRAINEE_ID_AND_DATE_SQL =
            "SELECT id, trainee_id, performed_on, exercise_name, weight_kg, reps, rir, unilateral, notes, created_at FROM workout_sets WHERE trainee_id = ? AND performed_on BETWEEN ? AND ?";

    private static final String FIND_ALL_SQL =
            "SELECT id, trainee_id, performed_on, exercise_name, weight_kg, reps, rir, unilateral, notes, created_at FROM workout_sets";

    private static final String UPDATE_SQL =
            "UPDATE workout_sets SET performed_on=?, exercise_name=?, weight_kg=?, reps=?, rir=?, unilateral=?, notes=?, updated_at=NOW() WHERE id=?";

    private static final String DELETE_SQL =
            "DELETE FROM workout_sets WHERE id=?";

    private static final String UPDATE_FOR_TRAINEE_SQL =
            "UPDATE workout_sets SET performed_on=?, exercise_name=?, weight_kg=?, reps=?, rir=?, unilateral=?, notes=?, updated_at=NOW() WHERE id=? AND trainee_id=?";

    private static final String DELETE_FOR_TRAINEE_SQL =
            "DELETE FROM workout_sets WHERE id=? AND trainee_id=?";

    private static final String EXISTS_FOR_TRAINEE_SQL =
            "SELECT 1 FROM workout_sets WHERE id=? AND trainee_id=?";

    @Override
    public WorkoutSet findById(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID_SQL)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapSet(rs);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load workout set.", e);
        }
        return null;
    }

    @Override
    public WorkoutSet findByTraineeAndExercise(int traineeId, String exerciseName) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_TRAINEE_AND_EXERCISE_SQL)) {

            stmt.setInt(1, traineeId);
            stmt.setString(2, exerciseName);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapSet(rs);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not find workout set.", e);
        }
        return null;
    }

    @Override
    public List<WorkoutSet> findByTraineeId(int traineeId) {
        List<WorkoutSet> sets = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_TRAINEE_ID_SQL)) {

            stmt.setInt(1, traineeId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                sets.add(mapSet(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load workout sets.", e);
        }
        return sets;
    }

    @Override
    public List<WorkoutSet> findByTraineeIdAndDateRange(int traineeId, String from, String to) {
        List<WorkoutSet> sets = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_TRAINEE_ID_AND_DATE_SQL)) {

            stmt.setInt(1, traineeId);
            stmt.setString(2, from);
            stmt.setString(3, to);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                sets.add(mapSet(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load workout sets.", e);
        }
        return sets;
    }

    @Override
    public List<WorkoutSet> findAll() {
        List<WorkoutSet> sets = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(FIND_ALL_SQL)) {

            while (rs.next()) {
                sets.add(mapSet(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load workout sets.", e);
        }
        return sets;
    }

    @Override
    public void save(WorkoutSet set) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, set.getTraineeId());
            stmt.setString(2, set.getPerformedOn());
            stmt.setString(3, set.getExerciseName());
            stmt.setDouble(4, set.getWeightKg());
            stmt.setInt(5, set.getReps());
            stmt.setObject(6, set.getRir(), Types.INTEGER);
            stmt.setBoolean(7, set.isUnilateral());
            stmt.setString(8, set.getNotes());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    set.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save workout set.", e);
        }
    }

    @Override
    public void update(WorkoutSet set) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {

            stmt.setString(1, set.getPerformedOn());
            stmt.setString(2, set.getExerciseName());
            stmt.setDouble(3, set.getWeightKg());
            stmt.setInt(4, set.getReps());
            stmt.setObject(5, set.getRir(), Types.INTEGER);
            stmt.setBoolean(6, set.isUnilateral());
            stmt.setString(7, set.getNotes());
            stmt.setInt(8, set.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not update workout set.", e);
        }
    }

    @Override
    public void delete(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not delete workout set.", e);
        }
    }

    @Override
    public boolean updateForTrainee(WorkoutSet set, int traineeId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_FOR_TRAINEE_SQL)) {

            stmt.setString(1, set.getPerformedOn());
            stmt.setString(2, set.getExerciseName());
            stmt.setDouble(3, set.getWeightKg());
            stmt.setInt(4, set.getReps());
            stmt.setObject(5, set.getRir(), Types.INTEGER);
            stmt.setBoolean(6, set.isUnilateral());
            stmt.setString(7, set.getNotes());
            stmt.setInt(8, set.getId());
            stmt.setInt(9, traineeId);
            int updatedRows = stmt.executeUpdate();
            return updatedRows == 1 || existsForTrainee(conn, set.getId(), traineeId);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not update workout set.", e);
        }
    }

    @Override
    public boolean deleteForTrainee(int id, int traineeId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_FOR_TRAINEE_SQL)) {

            stmt.setInt(1, id);
            stmt.setInt(2, traineeId);
            return stmt.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new IllegalStateException("Could not delete workout set.", e);
        }
    }

    private boolean existsForTrainee(Connection conn, int id, int traineeId) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(EXISTS_FOR_TRAINEE_SQL)) {
            stmt.setInt(1, id);
            stmt.setInt(2, traineeId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    private WorkoutSet mapSet(ResultSet rs) throws SQLException {
        WorkoutSet set = new WorkoutSet();
        set.setId(rs.getInt("id"));
        set.setTraineeId(rs.getInt("trainee_id"));
        set.setPerformedOn(rs.getString("performed_on"));
        set.setExerciseName(rs.getString("exercise_name"));
        set.setWeightKg(rs.getDouble("weight_kg"));
        set.setReps(rs.getInt("reps"));
        set.setRir(rs.getObject("rir", Integer.class));
        set.setUnilateral(rs.getBoolean("unilateral"));
        set.setNotes(rs.getString("notes"));
        return set;
    }
}
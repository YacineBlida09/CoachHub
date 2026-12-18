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
import dz.appdist.coachhub.model.ExerciseFrequency;
import dz.appdist.coachhub.model.WorkoutSet;
import dz.appdist.coachhub.model.WeeklyWorkoutCount;
import dz.appdist.coachhub.model.WorkoutSession;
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

    private static final String COUNT_SETS_BY_TRAINEE_SQL =
            "SELECT COUNT(*) FROM workout_sets WHERE trainee_id=?";

    private static final String COUNT_SESSIONS_BY_TRAINEE_SQL =
            "SELECT COUNT(DISTINCT performed_on) FROM workout_sets WHERE trainee_id=?";

    private static final String COUNT_SESSIONS_BY_RANGE_SQL =
            "SELECT COUNT(DISTINCT performed_on) FROM workout_sets "
                    + "WHERE trainee_id=? AND performed_on BETWEEN ? AND ?";

    private static final String FIND_RECENT_SESSIONS_SQL =
            "SELECT performed_on, COUNT(*) AS set_count, "
                    + "GROUP_CONCAT(DISTINCT exercise_name ORDER BY exercise_name SEPARATOR ', ') AS exercises "
                    + "FROM workout_sets WHERE trainee_id=? "
                    + "GROUP BY performed_on ORDER BY performed_on DESC LIMIT ?";

    private static final String FIND_EXERCISE_FREQUENCIES_SQL =
            "SELECT exercise_name, COUNT(*) AS set_count FROM workout_sets "
                    + "WHERE trainee_id=? GROUP BY exercise_name "
                    + "ORDER BY set_count DESC, exercise_name ASC LIMIT ?";

    private static final String FIND_WEEKLY_ACTIVITY_SQL =
            "SELECT MIN(performed_on) AS week_start, "
                    + "COUNT(DISTINCT performed_on) AS session_count "
                    + "FROM workout_sets WHERE trainee_id=? AND performed_on>=? "
                    + "GROUP BY YEARWEEK(performed_on, 1) "
                    + "ORDER BY week_start ASC";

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

        @Override
        public int countSetsByTraineeId(int traineeId) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(COUNT_SETS_BY_TRAINEE_SQL)) {
                stmt.setInt(1, traineeId);
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not count workout sets.", e);
            }
        }

        @Override
        public int countSessionsByTraineeId(int traineeId) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(COUNT_SESSIONS_BY_TRAINEE_SQL)) {
                stmt.setInt(1, traineeId);
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not count workout sessions.", e);
            }
        }

        @Override
        public int countSessionsByTraineeIdAndDateRange(int traineeId, String from, String to) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(COUNT_SESSIONS_BY_RANGE_SQL)) {
                stmt.setInt(1, traineeId);
                stmt.setString(2, from);
                stmt.setString(3, to);
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not count weekly workout sessions.", e);
            }
        }

        @Override
        public List<WorkoutSession> findRecentSessionsByTraineeId(int traineeId, int limit) {
            List<WorkoutSession> sessions = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(FIND_RECENT_SESSIONS_SQL)) {
                stmt.setInt(1, traineeId);
                stmt.setInt(2, limit);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        sessions.add(new WorkoutSession(
                                rs.getString("performed_on"),
                                rs.getInt("set_count"),
                                rs.getString("exercises")
                        ));
                    }
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load recent workout sessions.", e);
            }
            return sessions;
        }

        @Override
        public List<ExerciseFrequency> findExerciseFrequenciesByTraineeId(int traineeId, int limit) {
            List<ExerciseFrequency> frequencies = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(FIND_EXERCISE_FREQUENCIES_SQL)) {
                stmt.setInt(1, traineeId);
                stmt.setInt(2, limit);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        frequencies.add(new ExerciseFrequency(
                                rs.getString("exercise_name"),
                                rs.getInt("set_count")
                        ));
                    }
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load exercise frequencies.", e);
            }
            return frequencies;
        }

        @Override
        public List<WeeklyWorkoutCount> findWeeklyActivityByTraineeId(int traineeId, String from) {
            List<WeeklyWorkoutCount> weekly = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(FIND_WEEKLY_ACTIVITY_SQL)) {
                stmt.setInt(1, traineeId);
                stmt.setString(2, from);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        String weekStart = rs.getString("week_start");
                        weekly.add(new WeeklyWorkoutCount(
                                weekStart,
                                weekStart,
                                rs.getInt("session_count")
                        ));
                    }
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load weekly workout activity.", e);
            }
            return weekly;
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
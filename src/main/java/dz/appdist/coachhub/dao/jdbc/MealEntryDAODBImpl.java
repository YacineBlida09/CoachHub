package dz.appdist.coachhub.dao.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import dz.appdist.coachhub.dao.MealEntryDAO;
import dz.appdist.coachhub.model.MealEntry;
import dz.appdist.coachhub.model.NutritionSummary;
import dz.appdist.coachhub.util.DBConnection;

/**
 * JDBC implementation of MealEntryDAO.
 */
public class MealEntryDAODBImpl implements MealEntryDAO {

    private static final String INSERT_SQL =
            "INSERT INTO meal_entries (trainee_id, eaten_at, meal_type, description, calories, protein_g, carbs_g, fat_g, notes, created_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

    private static final String FIND_BY_ID_SQL =
            "SELECT id, trainee_id, eaten_at, meal_type, description, calories, protein_g, carbs_g, fat_g, notes, created_at FROM meal_entries WHERE id = ?";

    private static final String FIND_BY_TRAINEE_AND_DATE_SQL =
            "SELECT id, trainee_id, eaten_at, meal_type, description, calories, protein_g, carbs_g, fat_g, notes, created_at FROM meal_entries WHERE trainee_id = ? AND eaten_at = ?";

    private static final String FIND_BY_TRAINEE_ID_SQL =
            "SELECT id, trainee_id, eaten_at, meal_type, description, calories, protein_g, carbs_g, fat_g, notes, created_at FROM meal_entries WHERE trainee_id = ? ORDER BY eaten_at DESC, id DESC";

    private static final String FIND_BY_TRAINEE_ID_AND_TYPE_SQL =
            "SELECT id, trainee_id, eaten_at, meal_type, description, calories, protein_g, carbs_g, fat_g, notes, created_at FROM meal_entries WHERE trainee_id = ? AND meal_type = ?";

    private static final String FIND_BY_TRAINEE_ID_AND_DATE_RANGE_SQL =
            "SELECT id, trainee_id, eaten_at, meal_type, description, calories, protein_g, carbs_g, fat_g, notes, created_at FROM meal_entries WHERE trainee_id = ? AND eaten_at BETWEEN ? AND ?";

    private static final String FIND_ALL_SQL =
            "SELECT id, trainee_id, eaten_at, meal_type, description, calories, protein_g, carbs_g, fat_g, notes, created_at FROM meal_entries";

    private static final String UPDATE_SQL =
            "UPDATE meal_entries SET eaten_at=?, meal_type=?, description=?, calories=?, protein_g=?, carbs_g=?, fat_g=?, notes=?, updated_at=NOW() WHERE id=?";

    private static final String DELETE_SQL =
            "DELETE FROM meal_entries WHERE id=?";

    private static final String UPDATE_FOR_TRAINEE_SQL =
            "UPDATE meal_entries SET eaten_at=?, meal_type=?, description=?, calories=?, protein_g=?, carbs_g=?, fat_g=?, notes=?, updated_at=NOW() WHERE id=? AND trainee_id=?";

    private static final String DELETE_FOR_TRAINEE_SQL =
            "DELETE FROM meal_entries WHERE id=? AND trainee_id=?";

    private static final String EXISTS_FOR_TRAINEE_SQL =
            "SELECT 1 FROM meal_entries WHERE id=? AND trainee_id=?";

    private static final String COUNT_BY_TRAINEE_SQL =
            "SELECT COUNT(*) FROM meal_entries WHERE trainee_id=?";

    private static final String FIND_NUTRITION_BY_RANGE_SQL =
            "SELECT COUNT(*) AS meal_count, COALESCE(SUM(calories),0) AS calories, "
                    + "COALESCE(SUM(protein_g),0) AS protein_g, "
                    + "COALESCE(SUM(carbs_g),0) AS carbs_g, "
                    + "COALESCE(SUM(fat_g),0) AS fat_g "
                    + "FROM meal_entries "
                    + "WHERE trainee_id=? AND eaten_at>=? AND eaten_at<?";

    private static final String FIND_RECENT_BY_TRAINEE_SQL =
            "SELECT id, trainee_id, eaten_at, meal_type, description, calories, "
                    + "protein_g, carbs_g, fat_g, notes, created_at "
                    + "FROM meal_entries WHERE trainee_id=? "
                    + "ORDER BY eaten_at DESC, id DESC LIMIT ?";

    @Override
    public MealEntry findById(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_ID_SQL)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapEntry(rs);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load meal entry.", e);
        }
        return null;
    }

    @Override
    public MealEntry findByTraineeAndDate(int traineeId, String eatenAt) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_TRAINEE_AND_DATE_SQL)) {

            stmt.setInt(1, traineeId);
            stmt.setString(2, eatenAt);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapEntry(rs);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not find meal entry.", e);
        }
        return null;
    }

    @Override
    public List<MealEntry> findByTraineeId(int traineeId) {
        List<MealEntry> entries = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_TRAINEE_ID_SQL)) {

            stmt.setInt(1, traineeId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                entries.add(mapEntry(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load meal entries.", e);
        }
        return entries;
    }

    @Override
    public List<MealEntry> findByTraineeIdAndType(int traineeId, String mealType) {
        List<MealEntry> entries = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_TRAINEE_ID_AND_TYPE_SQL)) {

            stmt.setInt(1, traineeId);
            stmt.setString(2, mealType);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                entries.add(mapEntry(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load meal entries.", e);
        }
        return entries;
    }

    @Override
    public List<MealEntry> findByTraineeIdAndDateRange(int traineeId, String from, String to) {
        List<MealEntry> entries = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(FIND_BY_TRAINEE_ID_AND_DATE_RANGE_SQL)) {

            stmt.setInt(1, traineeId);
            stmt.setString(2, from);
            stmt.setString(3, to);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                entries.add(mapEntry(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load meal entries.", e);
        }
        return entries;
    }

    @Override
    public List<MealEntry> findAll() {
        List<MealEntry> entries = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(FIND_ALL_SQL)) {

            while (rs.next()) {
                entries.add(mapEntry(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not load meal entries.", e);
        }
        return entries;
    }

    @Override
    public void save(MealEntry entry) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, entry.getTraineeId());
            stmt.setString(2, entry.getEatenAt());
            stmt.setString(3, entry.getMealType());
            stmt.setString(4, entry.getDescription());
            stmt.setInt(5, entry.getCalories());
            stmt.setDouble(6, entry.getProteinG());
            stmt.setDouble(7, entry.getCarbsG());
            stmt.setDouble(8, entry.getFatG());
            stmt.setString(9, entry.getNotes());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    entry.setId(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Could not save meal entry.", e);
        }
    }

    @Override
    public void update(MealEntry entry) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_SQL)) {

            stmt.setString(1, entry.getEatenAt());
            stmt.setString(2, entry.getMealType());
            stmt.setString(3, entry.getDescription());
            stmt.setInt(4, entry.getCalories());
            stmt.setDouble(5, entry.getProteinG());
            stmt.setDouble(6, entry.getCarbsG());
            stmt.setDouble(7, entry.getFatG());
            stmt.setString(8, entry.getNotes());
            stmt.setInt(9, entry.getId());

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not update meal entry.", e);
        }
    }

    @Override
    public void delete(int id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(DELETE_SQL)) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Could not delete meal entry.", e);
        }
    }

    @Override
    public boolean updateForTrainee(MealEntry entry, int traineeId) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_FOR_TRAINEE_SQL)) {

            stmt.setString(1, entry.getEatenAt());
            stmt.setString(2, entry.getMealType());
            stmt.setString(3, entry.getDescription());
            stmt.setInt(4, entry.getCalories());
            stmt.setDouble(5, entry.getProteinG());
            stmt.setDouble(6, entry.getCarbsG());
            stmt.setDouble(7, entry.getFatG());
            stmt.setString(8, entry.getNotes());
            stmt.setInt(9, entry.getId());
            stmt.setInt(10, traineeId);
            int updatedRows = stmt.executeUpdate();
            return updatedRows == 1 || existsForTrainee(conn, entry.getId(), traineeId);
        } catch (SQLException e) {
            throw new IllegalStateException("Could not update meal entry.", e);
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
            throw new IllegalStateException("Could not delete meal entry.", e);
        }

        @Override
        public int countByTraineeId(int traineeId) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(COUNT_BY_TRAINEE_SQL)) {
                stmt.setInt(1, traineeId);
                try (ResultSet rs = stmt.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not count meals.", e);
            }
        }

        @Override
        public NutritionSummary findNutritionByTraineeIdAndDateRange(
                int traineeId, String from, String to) {
            NutritionSummary summary = new NutritionSummary();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(FIND_NUTRITION_BY_RANGE_SQL)) {
                stmt.setInt(1, traineeId);
                stmt.setString(2, from);
                stmt.setString(3, to);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        summary.setMealCount(rs.getInt("meal_count"));
                        summary.setCalories(rs.getInt("calories"));
                        summary.setProteinG(rs.getDouble("protein_g"));
                        summary.setCarbsG(rs.getDouble("carbs_g"));
                        summary.setFatG(rs.getDouble("fat_g"));
                    }
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load nutrition totals.", e);
            }
            return summary;
        }

        @Override
        public List<MealEntry> findRecentByTraineeId(int traineeId, int limit) {
            List<MealEntry> entries = new ArrayList<>();
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(FIND_RECENT_BY_TRAINEE_SQL)) {
                stmt.setInt(1, traineeId);
                stmt.setInt(2, limit);
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        entries.add(mapEntry(rs));
                    }
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Could not load recent meals.", e);
            }
            return entries;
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

    private MealEntry mapEntry(ResultSet rs) throws SQLException {
        MealEntry entry = new MealEntry();
        entry.setId(rs.getInt("id"));
        entry.setTraineeId(rs.getInt("trainee_id"));
        entry.setEatenAt(rs.getString("eaten_at"));
        entry.setMealType(rs.getString("meal_type"));
        entry.setDescription(rs.getString("description"));
        entry.setCalories(rs.getInt("calories"));
        entry.setProteinG(rs.getDouble("protein_g"));
        entry.setCarbsG(rs.getDouble("carbs_g"));
        entry.setFatG(rs.getDouble("fat_g"));
        entry.setNotes(rs.getString("notes"));
        return entry;
    }
}
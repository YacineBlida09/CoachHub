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
            "SELECT id, trainee_id, eaten_at, meal_type, description, calories, protein_g, carbs_g, fat_g, notes, created_at FROM meal_entries WHERE trainee_id = ?";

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
            e.printStackTrace();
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
            e.printStackTrace();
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
            e.printStackTrace();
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
            e.printStackTrace();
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
            e.printStackTrace();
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
            e.printStackTrace();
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
            e.printStackTrace();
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
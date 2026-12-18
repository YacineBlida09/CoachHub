package dz.appdist.coachhub.dao;

import java.util.List;

import dz.appdist.coachhub.model.MealEntry;
import dz.appdist.coachhub.model.NutritionSummary;

/**
 * Interface for MealEntry DAO operations.
 */
public interface MealEntryDAO {
    MealEntry findById(int id);
    MealEntry findByTraineeAndDate(int traineeId, String eatenAt);
    List<MealEntry> findByTraineeId(int traineeId);
    List<MealEntry> findByTraineeIdAndType(int traineeId, String mealType);
    List<MealEntry> findByTraineeIdAndDateRange(int traineeId, String from, String to);
    List<MealEntry> findAll();
    void save(MealEntry entry);
    void update(MealEntry entry);
    void delete(int id);
    boolean updateForTrainee(MealEntry entry, int traineeId);
    boolean deleteForTrainee(int id, int traineeId);
    int countByTraineeId(int traineeId);
    NutritionSummary findNutritionByTraineeIdAndDateRange(int traineeId, String from, String to);
    List<MealEntry> findRecentByTraineeId(int traineeId, int limit);
}
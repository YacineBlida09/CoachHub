package dz.appdist.coachhub.dao;

import java.util.List;

import dz.appdist.coachhub.model.WorkoutSet;

/**
 * Interface for WorkoutSet DAO operations.
 */
public interface WorkoutSetDAO {
    WorkoutSet findById(int id);
    WorkoutSet findByTraineeAndExercise(int traineeId, String exerciseName);
    List<WorkoutSet> findByTraineeId(int traineeId);
    List<WorkoutSet> findByTraineeIdAndDateRange(int traineeId, String from, String to);
    List<WorkoutSet> findAll();
    void save(WorkoutSet set);
    void update(WorkoutSet set);
    void delete(int id);
    boolean updateForTrainee(WorkoutSet set, int traineeId);
    boolean deleteForTrainee(int id, int traineeId);
}
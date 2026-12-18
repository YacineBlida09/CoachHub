package dz.appdist.coachhub.dao;

import java.util.List;

import dz.appdist.coachhub.model.WorkoutSet;
import dz.appdist.coachhub.model.ExerciseFrequency;
import dz.appdist.coachhub.model.WeeklyWorkoutCount;
import dz.appdist.coachhub.model.WorkoutSession;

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
    int countSetsByTraineeId(int traineeId);
    int countSessionsByTraineeId(int traineeId);
    int countSessionsByTraineeIdAndDateRange(int traineeId, String from, String to);
    List<WorkoutSession> findRecentSessionsByTraineeId(int traineeId, int limit);
    List<ExerciseFrequency> findExerciseFrequenciesByTraineeId(int traineeId, int limit);
    List<WeeklyWorkoutCount> findWeeklyActivityByTraineeId(int traineeId, String from);
}
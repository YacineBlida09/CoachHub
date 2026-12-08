package dz.appdist.coachhub.dao;

import java.util.List;

import dz.appdist.coachhub.model.CoachingLink;

/**
 * Interface for CoachingLink DAO operations.
 */
public interface CoachingLinkDAO {
    CoachingLink findByCoachAndTrainee(int coachId, int traineeId);
    CoachingLink findById(int id);
    List<CoachingLink> findByCoachId(int coachId);
    List<CoachingLink> findByTraineeId(int traineeId);
    List<CoachingLink> findByStatus(String status);
    void save(CoachingLink link);
    void update(CoachingLink link);
    void delete(int id);
}
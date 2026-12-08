package dz.appdist.coachhub.model;

/**
 * Domain bean representing a coaching link between a COACH and a TRAINEE.
 */
public class CoachingLink {
    private int id;
    private int coachId;
    private int traineeId;
    private String status;    // "PENDING", "ACTIVE", "ENDED"
    private String createdAt;

    // Default constructor
    public CoachingLink() {}

    // All-args constructor
    public CoachingLink(int id, int coachId, int traineeId, String status, String createdAt) {
        this.id = id;
        this.coachId = coachId;
        this.traineeId = traineeId;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCoachId() { return coachId; }
    public void setCoachId(int coachId) { this.coachId = coachId; }

    public int getTraineeId() { return traineeId; }
    public void setTraineeId(int traineeId) { this.traineeId = traineeId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "CoachingLink{id=" + id + ", coachId=" + coachId + ", traineeId=" + traineeId +
                ", status='" + status + "'}";
    }
}
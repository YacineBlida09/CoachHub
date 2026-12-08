package dz.appdist.coachhub.model;

/**
 * Domain bean representing a chat message between coach and trainee.
 */
public class Message {
    private int id;
    private int linkId;
    private int senderId;
    private String body;
    private String sentAt;
    private String readAt; // nullable

    // Default constructor
    public Message() {}

    // All-args constructor
    public Message(int id, int linkId, int senderId, String body, String sentAt, String readAt) {
        this.id = id;
        this.linkId = linkId;
        this.senderId = senderId;
        this.body = body;
        this.sentAt = sentAt;
        this.readAt = readAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getLinkId() { return linkId; }
    public void setLinkId(int linkId) { this.linkId = linkId; }

    public int getSenderId() { return senderId; }
    public void setSenderId(int senderId) { this.senderId = senderId; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public String getSentAt() { return sentAt; }
    public void setSentAt(String sentAt) { this.sentAt = sentAt; }

    public String getReadAt() { return readAt; }
    public void setReadAt(String readAt) { this.readAt = readAt; }

    @Override
    public String toString() {
        return "Message{id=" + id + ", body='" + body.substring(0, Math.min(30, body.length())) + "..." + "}";
    }
}
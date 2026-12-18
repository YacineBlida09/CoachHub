package dz.appdist.coachhub.model;

public class ChatConversation {
    private int linkId;
    private String participantName;

    public ChatConversation() {
    }

    public ChatConversation(int linkId, String participantName) {
        this.linkId = linkId;
        this.participantName = participantName;
    }

    public int getLinkId() { return linkId; }
    public void setLinkId(int linkId) { this.linkId = linkId; }

    public String getParticipantName() { return participantName; }
    public void setParticipantName(String participantName) { this.participantName = participantName; }
}

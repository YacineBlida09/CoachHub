package dz.appdist.coachhub.model;

import java.util.List;

public class TraineeChatPageData {
    private List<ChatConversation> conversations;
    private int selectedLinkId;
    private String selectedParticipantName;

    public List<ChatConversation> getConversations() { return conversations; }
    public void setConversations(List<ChatConversation> conversations) {
        this.conversations = conversations;
    }

    public int getSelectedLinkId() { return selectedLinkId; }
    public void setSelectedLinkId(int selectedLinkId) { this.selectedLinkId = selectedLinkId; }

    public String getSelectedParticipantName() { return selectedParticipantName; }
    public void setSelectedParticipantName(String selectedParticipantName) {
        this.selectedParticipantName = selectedParticipantName;
    }
}

package dz.appdist.coachhub.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import dz.appdist.coachhub.dao.CoachingLinkDAO;
import dz.appdist.coachhub.dao.MessageDAO;
import dz.appdist.coachhub.dao.UserDAO;
import dz.appdist.coachhub.model.ChatConversation;
import dz.appdist.coachhub.model.CoachingLink;
import dz.appdist.coachhub.model.Message;
import dz.appdist.coachhub.model.TraineeChatPageData;
import dz.appdist.coachhub.model.User;

public class ChatService {
    private static final DateTimeFormatter MESSAGE_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CoachingLinkDAO coachingLinkDAO;
    private final MessageDAO messageDAO;
    private final UserDAO userDAO;

    public ChatService(
            CoachingLinkDAO coachingLinkDAO,
            MessageDAO messageDAO,
            UserDAO userDAO) {
        this.coachingLinkDAO = coachingLinkDAO;
        this.messageDAO = messageDAO;
        this.userDAO = userDAO;
    }

    public TraineeChatPageData getTraineePage(User trainee, int requestedLinkId) {
        requireRole(trainee, "TRAINEE");
        List<ChatConversation> conversations = new ArrayList<>();
        for (CoachingLink link : coachingLinkDAO.findByTraineeId(trainee.getId())) {
            if (!"ACTIVE".equals(link.getStatus())) {
                continue;
            }
            User coach = userDAO.findById(link.getCoachId());
            if (coach != null && coach.isActive() && "COACH".equals(coach.getRole())) {
                conversations.add(new ChatConversation(
                        link.getId(), coach.getFirstName() + " " + coach.getLastName()));
            }
        }

        int selectedLinkId = 0;
        String selectedParticipantName = null;
        if (requestedLinkId > 0) {
            ChatConversation selected = conversations.stream()
                    .filter(conversation -> conversation.getLinkId() == requestedLinkId)
                    .findFirst()
                    .orElse(null);
            if (selected == null) {
                throw new SecurityException("Conversation unavailable.");
            }
            selectedLinkId = requestedLinkId;
            selectedParticipantName = selected.getParticipantName();
        } else if (conversations.size() == 1) {
            selectedLinkId = conversations.get(0).getLinkId();
            selectedParticipantName = conversations.get(0).getParticipantName();
        }

        TraineeChatPageData page = new TraineeChatPageData();
        page.setConversations(conversations);
        page.setSelectedLinkId(selectedLinkId);
        page.setSelectedParticipantName(selectedParticipantName);
        return page;
    }

    public List<Message> getMessages(User actor, int linkId, int afterId) {
        if (afterId < 0) {
            throw new IllegalArgumentException("Identifiant de message invalide.");
        }
        CoachingLink link = requireParticipant(actor, linkId, false);
        return messageDAO.findByLinkIdAfter(link.getId(), afterId);
    }

    public Message sendMessage(User actor, int linkId, String body) {
        CoachingLink link = requireParticipant(actor, linkId, true);
        String text = body == null ? "" : body.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Le message ne peut pas etre vide.");
        }
        if (text.length() > 2000) {
            throw new IllegalArgumentException("Le message ne peut pas depasser 2000 caracteres.");
        }

        Message message = new Message();
        message.setLinkId(link.getId());
        message.setSenderId(actor.getId());
        message.setBody(text);
        message.setSentAt(LocalDateTime.now().format(MESSAGE_DATE_FORMAT));
        messageDAO.save(message);
        return message;
    }

    private CoachingLink requireParticipant(User actor, int linkId, boolean requireActive) {
        if (actor == null || actor.getId() <= 0
                || !("COACH".equals(actor.getRole()) || "TRAINEE".equals(actor.getRole()))) {
            throw new SecurityException("Acces refuse.");
        }
        CoachingLink link = linkId > 0 ? coachingLinkDAO.findById(linkId) : null;
        if (link == null || !isParticipant(actor, link)) {
            throw new SecurityException("Acces refuse.");
        }
        boolean readableStatus = "ACTIVE".equals(link.getStatus())
                || (!requireActive && "ENDED".equals(link.getStatus()));
        if (!readableStatus) {
            throw new SecurityException("Acces refuse.");
        }
        return link;
    }

    private boolean isParticipant(User actor, CoachingLink link) {
        return ("COACH".equals(actor.getRole()) && link.getCoachId() == actor.getId())
                || ("TRAINEE".equals(actor.getRole()) && link.getTraineeId() == actor.getId());
    }

    private void requireRole(User user, String role) {
        if (user == null || user.getId() <= 0 || !role.equals(user.getRole())) {
            throw new SecurityException("Acces refuse.");
        }
    }
}

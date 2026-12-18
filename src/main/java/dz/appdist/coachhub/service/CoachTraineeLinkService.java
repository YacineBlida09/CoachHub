package dz.appdist.coachhub.service;

import java.util.Locale;

import dz.appdist.coachhub.dao.CoachingLinkDAO;
import dz.appdist.coachhub.dao.UserDAO;
import dz.appdist.coachhub.model.CoachingLink;
import dz.appdist.coachhub.model.User;

public class CoachTraineeLinkService {
    private final UserDAO userDAO;
    private final CoachingLinkDAO coachingLinkDAO;

    public CoachTraineeLinkService(UserDAO userDAO, CoachingLinkDAO coachingLinkDAO) {
        this.userDAO = userDAO;
        this.coachingLinkDAO = coachingLinkDAO;
    }

    public ServiceResult<User> linkTrainee(User coach, String email) {
        if (coach == null || coach.getId() <= 0 || !"COACH".equals(coach.getRole())) {
            return ServiceResult.failure("coach", "Un compte coach est requis.");
        }

        String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        if (!normalizedEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return ServiceResult.failure("email", "Adresse e-mail invalide.");
        }

        User trainee = userDAO.findByEmail(normalizedEmail);
        if (trainee == null) {
            return ServiceResult.failure("email", "Aucun compte ne correspond a cette adresse e-mail.");
        }
        if (trainee.getId() == coach.getId()) {
            return ServiceResult.failure("email", "Vous ne pouvez pas vous ajouter vous-meme.");
        }
        if (!"TRAINEE".equals(trainee.getRole())) {
            return ServiceResult.failure("email", "Cette adresse appartient a un coach, pas a un trainee.");
        }
        if (!trainee.isActive()) {
            return ServiceResult.failure("email", "Ce compte trainee est inactif.");
        }

        CoachingLink existing = coachingLinkDAO.findByCoachAndTrainee(
                coach.getId(), trainee.getId());
        if (existing != null && "ACTIVE".equals(existing.getStatus())) {
            return ServiceResult.failure("email", "Ce trainee est deja lie a votre compte.");
        }

        if (existing == null) {
            existing = new CoachingLink();
            existing.setCoachId(coach.getId());
            existing.setTraineeId(trainee.getId());
            existing.setStatus("ACTIVE");
            coachingLinkDAO.save(existing);
        } else {
            existing.setStatus("ACTIVE");
            coachingLinkDAO.update(existing);
        }
        return ServiceResult.success(trainee);
    }
}

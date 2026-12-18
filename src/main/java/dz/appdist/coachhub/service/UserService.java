package dz.appdist.coachhub.service;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Map;

import dz.appdist.coachhub.dao.UserDAO;
import dz.appdist.coachhub.model.User;
import dz.appdist.coachhub.util.PasswordUtil;

public class UserService {
    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = userDAO;
    }

    public ServiceResult<User> register(Map<String, String> params) {
        ServiceResult<User> result = validateIdentity(params, true);
        if (!result.isSuccess()) {
            return result;
        }

        String email = params.get("email").trim().toLowerCase(Locale.ROOT);
        if (userDAO.findByEmail(email) != null) {
            return ServiceResult.failure("email", "Cette adresse e-mail est deja utilisee.");
        }

        User user = new User();
        user.setRole(params.get("role"));
        user.setFirstName(params.get("firstName").trim());
        user.setLastName(params.get("lastName").trim());
        user.setEmail(email);
        user.setPhone(params.get("phone") == null ? "" : params.get("phone").trim());
        user.setBirthDate(params.get("birthDate") == null ? "" : params.get("birthDate"));
        user.setHeightCm(parseHeight(params));
        user.setPasswordHash(PasswordUtil.hash(params.get("password")));
        user.setActive(true);
        userDAO.save(user);
        return ServiceResult.success(user);
    }

    public ServiceResult<User> login(Map<String, String> params) {
        String email = value(params, "email").trim().toLowerCase(Locale.ROOT);
        String password = value(params, "password");
        if (email.isEmpty() || password.isEmpty()) {
            return ServiceResult.failure("login", "E-mail et mot de passe requis.");
        }

        User user = userDAO.findByEmail(email);
        if (user == null || !user.isActive() || !PasswordUtil.verify(password, user.getPasswordHash())) {
            return ServiceResult.failure("login", "Identifiants incorrects.");
        }
        return ServiceResult.success(user);
    }

    public ServiceResult<User> updateProfile(User actor, Map<String, String> params) {
        ServiceResult<User> result = validateIdentity(params, false);
        if (!result.isSuccess()) {
            return result;
        }

        String email = params.get("email").trim().toLowerCase(Locale.ROOT);
        User existing = userDAO.findByEmail(email);
        if (existing != null && existing.getId() != actor.getId()) {
            return ServiceResult.failure("email", "Cette adresse e-mail est deja utilisee.");
        }

        String password = value(params, "password");
        if (!password.isEmpty()) {
            if (!password.equals(value(params, "confirmPassword"))) {
                return ServiceResult.failure("confirmPassword", "Les mots de passe ne correspondent pas.");
            }
            if (password.length() < 8) {
                return ServiceResult.failure("password", "Au moins 8 caracteres.");
            }
        }

        User updated = new User(
                actor.getId(),
                actor.getRole(),
                params.get("firstName").trim(),
                params.get("lastName").trim(),
                email,
                params.get("phone") == null ? "" : params.get("phone").trim(),
                params.get("birthDate") == null ? "" : params.get("birthDate"),
                parseHeight(params),
                actor.getPasswordHash(),
                actor.getCreatedAt(),
                actor.isActive()
        );
        if (!password.isEmpty()) {
            updated.setPasswordHash(PasswordUtil.hash(password));
        }
        userDAO.update(updated);
        return ServiceResult.success(updated);
    }

    public User findProfile(int id) {
        return userDAO.findById(id);
    }

    private ServiceResult<User> validateIdentity(Map<String, String> params, boolean registration) {
        ServiceResult<User> result = new ServiceResult<>();
        String firstName = value(params, "firstName").trim();
        String lastName = value(params, "lastName").trim();
        String email = value(params, "email").trim();
        String phone = value(params, "phone").trim();
        String birthDate = value(params, "birthDate").trim();
        String password = value(params, "password");
        String confirmPassword = value(params, "confirmPassword");

        if (!firstName.matches("[\\p{L}][\\p{L} '-]*")) {
            result.getErrors().put("firstName", "Prenom alphabetique requis.");
        }
        if (!lastName.matches("[\\p{L}][\\p{L} '-]*")) {
            result.getErrors().put("lastName", "Nom alphabetique requis.");
        }
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            result.getErrors().put("email", "Adresse e-mail invalide.");
        }
        if (!phone.isEmpty() && !phone.matches("\\d{8,20}")) {
            result.getErrors().put("phone", "Telephone: 8 a 20 chiffres.");
        }
        if (!birthDate.isEmpty()) {
            try {
                if (LocalDate.parse(birthDate).isAfter(LocalDate.now())) {
                    result.getErrors().put("birthDate", "La date ne peut pas etre future.");
                }
            } catch (Exception exception) {
                result.getErrors().put("birthDate", "Date invalide.");
            }
        }
        String heightText = value(params, "heightCm").trim();
        if (!heightText.isEmpty()) {
            try {
                double height = Double.parseDouble(heightText);
                if (height < 50.0 || height > 250.0) {
                    result.getErrors().put("heightCm", "Taille entre 50 et 250 cm.");
                }
            } catch (Exception exception) {
                result.getErrors().put("heightCm", "Taille decimale invalide.");
            }
        }
        if (registration) {
            if (!"COACH".equals(params.get("role")) && !"TRAINEE".equals(params.get("role"))) {
                result.getErrors().put("role", "Selectionnez un role.");
            }
            if (password.length() < 8) {
                result.getErrors().put("password", "Au moins 8 caracteres.");
            } else if (!password.equals(confirmPassword)) {
                result.getErrors().put("confirmPassword", "Les mots de passe ne correspondent pas.");
            }
        }
        return result;
    }

    private double parseHeight(Map<String, String> params) {
        try {
            return Double.parseDouble(value(params, "heightCm"));
        } catch (Exception exception) {
            return 0.0;
        }
    }

    private String value(Map<String, String> params, String name) {
        String value = params.get(name);
        return value == null ? "" : value;
    }
}

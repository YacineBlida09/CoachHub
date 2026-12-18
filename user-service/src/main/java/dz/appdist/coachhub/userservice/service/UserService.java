package dz.appdist.coachhub.userservice.service;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

import dz.appdist.coachhub.userservice.dto.UserRequest;
import dz.appdist.coachhub.userservice.dto.UserResponse;
import dz.appdist.coachhub.userservice.exception.DuplicateEmailException;
import dz.appdist.coachhub.userservice.exception.UserNotFoundException;
import dz.appdist.coachhub.userservice.model.User;
import dz.appdist.coachhub.userservice.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<UserResponse> findAll() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UserResponse findById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        return toResponse(user);
    }

    public UserResponse create(UserRequest request) {
        String email = normalizeEmail(request.getEmail());
        validateUniqueEmail(email, null);

        User user = new User();
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setEmail(email);
        user.setRole(request.getRole().trim().toUpperCase());
        user.setCreatedAt(Instant.now());
        return toResponse(userRepository.save(user));
    }

    public UserResponse update(String id, UserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        String email = normalizeEmail(request.getEmail());
        validateUniqueEmail(email, id);

        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setEmail(email);
        user.setRole(request.getRole().trim().toUpperCase());
        return toResponse(userRepository.save(user));
    }

    public void delete(String id) {
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException(id);
        }
        userRepository.deleteById(id);
    }

    private void validateUniqueEmail(String email, String currentId) {
        userRepository.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentId == null || !currentId.equals(existing.getId())) {
                throw new DuplicateEmailException(email);
            }
        });
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}

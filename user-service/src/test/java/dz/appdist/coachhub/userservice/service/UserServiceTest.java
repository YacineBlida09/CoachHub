package dz.appdist.coachhub.userservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import dz.appdist.coachhub.userservice.dto.UserRequest;
import dz.appdist.coachhub.userservice.dto.UserResponse;
import dz.appdist.coachhub.userservice.exception.DuplicateEmailException;
import dz.appdist.coachhub.userservice.exception.UserNotFoundException;
import dz.appdist.coachhub.userservice.model.User;
import dz.appdist.coachhub.userservice.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @Test
    void createNormalizesEmailAndSavesUser() {
        UserRequest request = request("Marie", "Martin", "Marie@Example.com", "TRAINEE");
        when(userRepository.findByEmailIgnoreCase("marie@example.com")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId("user-1");
            return user;
        });

        UserResponse response = new UserService(userRepository).create(request);

        assertEquals("marie@example.com", response.getEmail());
        assertEquals("TRAINEE", response.getRole());
    }

    @Test
    void createRejectsDuplicateEmail() {
        UserRequest request = request("Marie", "Martin", "Marie@Example.com", "TRAINEE");
        User existing = new User();
        existing.setId("existing");
        existing.setEmail("marie@example.com");
        when(userRepository.findByEmailIgnoreCase("marie@example.com"))
                .thenReturn(Optional.of(existing));

        assertThrows(DuplicateEmailException.class,
                () -> new UserService(userRepository).create(request));
    }

    @Test
    void findByIdRejectsMissingUser() {
        when(userRepository.findById("missing")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> new UserService(userRepository).findById("missing"));
    }

    private UserRequest request(String firstName, String lastName, String email, String role) {
        UserRequest request = new UserRequest();
        request.setFirstName(firstName);
        request.setLastName(lastName);
        request.setEmail(email);
        request.setRole(role);
        return request;
    }
}

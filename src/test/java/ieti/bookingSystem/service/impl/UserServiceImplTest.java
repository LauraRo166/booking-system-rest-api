package ieti.bookingSystem.service.impl;

import ieti.bookingSystem.model.User;
import ieti.bookingSystem.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("1", "John", "john@example.com", "Doe", "password123");
    }

    @Test
    @DisplayName("Should create user successfully")
    void createUser_Success() {
        // Arrange
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // Act
        User createdUser = userService.createUser(testUser);

        // Assert
        assertNotNull(createdUser);
        assertEquals("1", createdUser.getId());
        assertEquals("John", createdUser.getName());
        assertEquals("john@example.com", createdUser.getEmail());
        verify(userRepository, times(1)).save(testUser);
    }

    @Test
    @DisplayName("Should create user with all fields populated")
    void createUser_WithAllFields() {
        // Arrange
        User newUser = new User(null, "Jane", "jane@example.com", "Smith", "securePass");
        User savedUser = new User("2", "Jane", "jane@example.com", "Smith", "securePass");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        User result = userService.createUser(newUser);

        // Assert
        assertNotNull(result);
        assertEquals("2", result.getId());
        assertEquals("Jane", result.getName());
        assertEquals("Smith", result.getLastName());
        assertEquals("jane@example.com", result.getEmail());
        verify(userRepository).save(newUser);
    }

    @Test
    @DisplayName("Should return user when found by ID")
    void getUserById_UserExists() {
        // Arrange
        when(userRepository.findById("1")).thenReturn(Optional.of(testUser));

        // Act
        User foundUser = userService.getUserById("1");

        // Assert
        assertNotNull(foundUser);
        assertEquals("1", foundUser.getId());
        assertEquals("John", foundUser.getName());
        verify(userRepository, times(1)).findById("1");
    }

    @Test
    @DisplayName("Should return null when user not found by ID")
    void getUserById_UserNotFound() {
        // Arrange
        when(userRepository.findById("999")).thenReturn(Optional.empty());

        // Act
        User foundUser = userService.getUserById("999");

        // Assert
        assertNull(foundUser);
        verify(userRepository, times(1)).findById("999");
    }

    @Test
    @DisplayName("Should return all users")
    void getAllUsers_ReturnsUserList() {
        // Arrange
        User user2 = new User("2", "Jane", "jane@example.com", "Smith", "pass456");
        List<User> users = Arrays.asList(testUser, user2);
        when(userRepository.findAll()).thenReturn(users);

        // Act
        List<User> result = userService.getAllUsers();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("John", result.get(0).getName());
        assertEquals("Jane", result.get(1).getName());
        verify(userRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should update user successfully when user exists")
    void updateUser_UserExists() {
        // Arrange
        User updatedUser = new User(null, "John Updated", "johnupdated@example.com", "Doe Updated", "newPassword");
        User savedUser = new User("1", "John Updated", "johnupdated@example.com", "Doe Updated", "newPassword");

        when(userRepository.existsById("1")).thenReturn(true);
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        // Act
        User result = userService.updateUser("1", updatedUser);

        // Assert
        assertNotNull(result);
        assertEquals("1", result.getId());
        assertEquals("John Updated", result.getName());
        assertEquals("johnupdated@example.com", result.getEmail());
        verify(userRepository).existsById("1");
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Should return null when updating non-existent user")
    void updateUser_UserNotFound() {
        // Arrange
        User updatedUser = new User(null, "John Updated", "johnupdated@example.com", "Doe Updated", "newPassword");
        when(userRepository.existsById("999")).thenReturn(false);

        // Act
        User result = userService.updateUser("999", updatedUser);

        // Assert
        assertNull(result);
        verify(userRepository).existsById("999");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Should delete user by ID")
    void deleteUser_Success() {
        // Arrange
        doNothing().when(userRepository).deleteById("1");

        // Act
        userService.deleteUser("1");

        // Assert
        verify(userRepository, times(1)).deleteById("1");
    }
}

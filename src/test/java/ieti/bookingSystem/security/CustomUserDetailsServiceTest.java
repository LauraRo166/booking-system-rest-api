package ieti.bookingSystem.security;

import ieti.bookingSystem.model.User;
import ieti.bookingSystem.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User("1", "John", "john@example.com", "Doe", "encodedPassword123");
    }

    @Test
    @DisplayName("Should load user by username (email) successfully")
    void loadUserByUsername_Success() {
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(testUser));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("john@example.com");

        assertNotNull(userDetails);
        assertEquals("john@example.com", userDetails.getUsername());
        assertEquals("encodedPassword123", userDetails.getPassword());
        verify(userRepository, times(1)).findByEmail("john@example.com");
    }

    @Test
    @DisplayName("Should throw UsernameNotFoundException when user not found")
    void loadUserByUsername_UserNotFound() {
        when(userRepository.findByEmail("nonexistent@example.com")).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername("nonexistent@example.com")
        );

        assertTrue(exception.getMessage().contains("nonexistent@example.com"));
        verify(userRepository, times(1)).findByEmail("nonexistent@example.com");
    }

    @Test
    @DisplayName("Should return UserDetails with empty authorities")
    void loadUserByUsername_EmptyAuthorities() {
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(testUser));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("john@example.com");

        assertNotNull(userDetails.getAuthorities());
        assertTrue(userDetails.getAuthorities().isEmpty());
    }

    @Test
    @DisplayName("Should return UserDetails with correct email as username")
    void loadUserByUsername_CorrectEmail() {
        User userWithDifferentEmail = new User("2", "Jane", "jane.doe@test.org", "Doe", "pass456");
        when(userRepository.findByEmail("jane.doe@test.org")).thenReturn(Optional.of(userWithDifferentEmail));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("jane.doe@test.org");

        assertEquals("jane.doe@test.org", userDetails.getUsername());
        verify(userRepository).findByEmail("jane.doe@test.org");
    }

    @Test
    @DisplayName("Should return UserDetails with correct password")
    void loadUserByUsername_CorrectPassword() {
        User userWithSpecificPassword = new User("3", "Test", "test@example.com", "User", "mySecurePassword!");
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(userWithSpecificPassword));

        UserDetails userDetails = customUserDetailsService.loadUserByUsername("test@example.com");

        assertEquals("mySecurePassword!", userDetails.getPassword());
    }

    @Test
    @DisplayName("Should throw exception with descriptive message")
    void loadUserByUsername_ExceptionMessage() {
        String email = "unknown@domain.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> customUserDetailsService.loadUserByUsername(email)
        );

        assertTrue(exception.getMessage().contains("User not found"));
        assertTrue(exception.getMessage().contains(email));
    }

    @Test
    @DisplayName("Should call repository only once")
    void loadUserByUsername_RepositoryCalledOnce() {
        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(testUser));

        customUserDetailsService.loadUserByUsername("john@example.com");

        verify(userRepository, times(1)).findByEmail("john@example.com");
        verifyNoMoreInteractions(userRepository);
    }
}

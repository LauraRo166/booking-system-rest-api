package ieti.bookingSystem.service;

import ieti.bookingSystem.model.User;
import java.util.List;

public interface UserService {

    // Create
    User createUser(User user);

    // Read
    User getUserById(String id);

    List<User> getAllUsers();

    // Update
    User updateUser(String id, User user);

    // Delete
    void deleteUser(String id);
}


package ieti.bookingSystem.service.impl;

import ieti.bookingSystem.model.User;
import ieti.bookingSystem.service.UserService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    private final Map<String, User> usersMap = new HashMap<>();

    // Create
    @Override
    public User createUser(User user) {
        usersMap.put(user.getId(), user);
        return user;
    }

    // Read
    @Override
    public User getUserById(String id) {
        return usersMap.get(id);
    }

    @Override
    public List<User> getAllUsers() {
        return new ArrayList<>(usersMap.values());
    }

    // Update
    @Override
    public User updateUser(String id, User user) {
        if (usersMap.containsKey(id)) {
            user.setId(id);
            usersMap.put(id, user);
            return user;
        }
        return null;
    }

    // Delete
    @Override
    public void deleteUser(String id) {
        usersMap.remove(id);
    }
}


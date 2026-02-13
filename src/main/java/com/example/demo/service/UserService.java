package com.example.demo.service;

import com.example.demo.model.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.web.client.RestTemplate;
import jakarta.annotation.PostConstruct;
import java.util.*;

@Service
public class UserService {
    private final TreeMap<Long, User> users = new TreeMap<>(); 
    private final RestTemplate restTemplate = new RestTemplate();

    @PostConstruct
    public void init() {
        String url = "https://jsonplaceholder.typicode.com/users";
        User[] externalUsers = restTemplate.getForObject(url, User[].class);
        if (externalUsers != null) {
            Arrays.stream(externalUsers).forEach(user -> users.put(user.getId(), user));
        }
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    public User getUserById(Long id) {
        return Optional.ofNullable(users.get(id))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND"));
    }

    public User createUser(User user) {
        boolean exists = users.values().stream()
                .anyMatch(u -> u.getUsername().equalsIgnoreCase(user.getUsername()));
        
        if (exists) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "USER_IS_EXIST");
        }

        long nextId = users.isEmpty() ? 1 : users.lastKey() + 1;
        user.setId(nextId);
        users.put(nextId, user);
        return user;
    }

    public User updateUser(Long id, User userDetails) {
        User user = getUserById(id);
        user.setName(userDetails.getName());
        user.setUsername(userDetails.getUsername());
        user.setEmail(userDetails.getEmail());
        user.setPhone(userDetails.getPhone());
        user.setWebsite(userDetails.getWebsite());
        return user;
    }

    public void deleteUser(Long id) {
        if (!users.containsKey(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND");
        }
        users.remove(id);
    }
}

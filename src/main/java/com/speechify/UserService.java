package com.speechify;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;

public class UserService {
    private ClientRepository clientRepository;
    private UserRepository userRepository;
    private LRUCache<User> userLRUCache;


    public UserService(UserRepository userRepository, ClientRepository clientRepository, CacheLimits cacheLimits) {
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.userLRUCache=LRUCacheProvider.createLRUCache(cacheLimits);
    }

    public CompletableFuture<Boolean> addUser(
            String firstname,
            String surname,
            String email,
            LocalDate dateOfBirth,
            String clientId) {


            if (firstname == null || surname == null || email == null) {
                return CompletableFuture.completedFuture(false);
            }


            // Check age
            int age = Period.between(dateOfBirth, LocalDate.now()).getYears();
            if (age < 21) {
                return CompletableFuture.completedFuture(false);
            }


            // Get client
            clientRepository = new ClientRepository();
            return clientRepository.getById(clientId).thenCompose(client -> {
                if (client.isEmpty()) {
                    System.err.println("Client not found");
                    return CompletableFuture.completedFuture(false);
                }

                // Create user
                User user = new User();
                user.setId(UUID.randomUUID().toString());
                user.setClient(client.get());
                user.setDateOfBirth(dateOfBirth);
                user.setEmail(email);
                user.setFirstname(firstname);
                user.setSurname(surname);

                // Set credit limit based on client
                if ("VeryImportantClient".equals(client.get().getName())) {
                    user.setHasCreditLimit(false);
                } else if ("ImportantClient".equals(client.get().getName())) {
                    user.setHasCreditLimit(true);
                    user.setCreditLimit(10000 * 2);
                } else {
                    user.setHasCreditLimit(true);
                    user.setCreditLimit(10000);
                }

                return userRepository.save(user).thenApply(saved -> {
                    if (saved) userLRUCache.set(user.getId(), user);
                    return saved;
                });
            });

    }

    public CompletableFuture<Boolean> updateUser(User user) {
        return userRepository.update(user).thenApply(saved -> {
            if (saved) userLRUCache.set(user.getId(), user);
            return saved;
        });
    }

    public CompletableFuture<List<User>> getAllUsers() {
        return userRepository.findAll().thenApply(users -> {
            users.forEach(u->userLRUCache.set(u.getId(),u));
            return users;
        });
    }

    public CompletableFuture<Optional<User>> getUserByEmail(String email) {

        return userRepository.findByEmail(email).thenApply(user->{
            user.ifPresent(u->userLRUCache.set(u.getId(),u));
            return user;
        });
    }
} 
package com.speechify;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public class UserRepository {
    private static final String DB_FILE = "db.json";
    private final ObjectMapper objectMapper;

    public UserRepository() {
        this.objectMapper = new ObjectMapper();
    }

    public CompletableFuture<Boolean> save(User user){
        return CompletableFuture.supplyAsync(() -> {
            try{
                File dbFile = new File(DB_FILE);

                ObjectNode root = (ObjectNode) objectMapper.readTree(dbFile);
                ArrayNode users = (ArrayNode) root.get("users");

                users.add(objectMapper.valueToTree(user));
                objectMapper.writeValue(dbFile, root);
                return true;
            }catch (IOException ex){
                return false;
            }
        });
    }

    public CompletableFuture<Boolean> update(User user){
        return CompletableFuture.supplyAsync(() -> {
            try{
                File dbFile = new File(DB_FILE);

                ObjectNode root = (ObjectNode) objectMapper.readTree(dbFile);
                ArrayNode users = (ArrayNode) root.get("users");

                for (int i = 0; i < users.size(); i++) {
                    ObjectNode userNode = (ObjectNode) users.get(i);
                    if (userNode.get("id").asText().equals(user.getId())) {
                        users.set(i, objectMapper.valueToTree(user));
                        objectMapper.writeValue(dbFile, root);
                        return true;
                    }
                }
            }catch (IOException ex){
                return false;
            }
            return false;
        });
    }

    public CompletableFuture<List<User>> findAll(){
        return CompletableFuture.supplyAsync(() -> {
            try{
                File dbFile = new File(DB_FILE);

                ObjectNode root = (ObjectNode) objectMapper.readTree(dbFile);
                ArrayNode users = (ArrayNode) root.get("users");

                List<User> userList = new ArrayList<>();

                for (int i = 0; i < users.size(); i++) {
                    User user = objectMapper.treeToValue(users.get(i), User.class);
                    userList.add(user);
                }
                return userList;
            }catch (IOException ex){
                return List.of();
            }
        });
    }

    public CompletableFuture<Optional<User>> findByEmail(String email){
        return CompletableFuture.supplyAsync(() -> {
            try{
                File dbFile = new File(DB_FILE);

                ObjectNode root = (ObjectNode) objectMapper.readTree(dbFile);
                ArrayNode users = (ArrayNode) root.get("users");

                for (int i = 0; i < users.size(); i++) {
                    ObjectNode userNode = (ObjectNode) users.get(i);
                    if (userNode.get("email").asText().equals(email)) {
                        return Optional.of(objectMapper.treeToValue(userNode, User.class));
                    }
                }

                //test
                //test1
                //test2
                return Optional.empty();
            }catch (IOException ex){
                return Optional.empty();
            }
        });
    }

}

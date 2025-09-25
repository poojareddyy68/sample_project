package com.speechify;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.ArrayNode;

public class ClientRepository {
    private static final String DB_FILE = "db.json";
    private final ObjectMapper objectMapper;

    public ClientRepository() {
        this.objectMapper = new ObjectMapper();
    }

    public CompletableFuture<Optional<Client>> getById(String id) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                File dbFile = new File(DB_FILE);
                if (!dbFile.exists()) {
                    return Optional.empty();
                }

                ObjectNode root = (ObjectNode) objectMapper.readTree(dbFile);
                ArrayNode clients = (ArrayNode) root.get("clients");
                
                for (JsonNode clientNode : clients) {
                    if (id.equals(clientNode.get("id").asText())) {
                        return Optional.of(new Client(clientNode.get("id").asText(),clientNode.get("name").asText()));
                    }
                }
                return Optional.empty();
            } catch (IOException e) {
                return Optional.empty();
            }
        });
    }

    public CompletableFuture<List<Client>> getAll() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                File dbFile = new File(DB_FILE);
                if (!dbFile.exists()) {
                    return List.of();
                }

                ObjectNode root = (ObjectNode) objectMapper.readTree(dbFile);
                ArrayNode clients = (ArrayNode) root.get("clients");
                List<Client> clientList = new ArrayList<>();

                for (JsonNode clientNode: clients) {
                    clientList.add(new Client(clientNode.get("id").asText(),clientNode.get("name").asText()));
                }
                return clientList;
            } catch (IOException e) {
                return List.of();
            }
        });
    }
} 
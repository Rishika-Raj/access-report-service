package com.example.github.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GitHubService {

    @Value("${github.token}")
    private String token;

    @Value("${github.org}")
    private String org;

    private final WebClient webClient;

    public GitHubService(WebClient webClient) {
        this.webClient = webClient;
    }

    public Map<String, List<String>> generateAccessReport() {
        List<String> repos = getRepositories();
        Map<String, List<String>> userAccessMap = new ConcurrentHashMap<>();

        repos.parallelStream().forEach(repo -> {
            List<String> users = getCollaborators(repo);

            for (String user : users) {
                userAccessMap
                        .computeIfAbsent(user, k -> Collections.synchronizedList(new ArrayList<>()))
                        .add(repo);
            }
        });

        return userAccessMap;
    }

    private List<String> getRepositories() {
        List<String> repos = new ArrayList<>();
        int page = 1;

        while (true) {
            List<JsonNode> response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/orgs/{org}/repos")
                            .queryParam("per_page", 100)
                            .queryParam("page", page)
                            .build(org))
                    .headers(h -> h.setBearerAuth(token))
                    .retrieve()
                    .bodyToFlux(JsonNode.class)
                    .collectList()
                    .block();

            if (response == null || response.isEmpty()) break;

            for (JsonNode repo : response) {
                repos.add(repo.get("name").asText());
            }

            page++;
        }

        return repos;
    }

    private List<String> getCollaborators(String repo) {
        List<String> users = new ArrayList<>();
        int page = 1;

        while (true) {
            List<JsonNode> response = webClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/repos/{org}/{repo}/collaborators")
                            .queryParam("per_page", 100)
                            .queryParam("page", page)
                            .build(org, repo))
                    .headers(h -> h.setBearerAuth(token))
                    .retrieve()
                    .bodyToFlux(JsonNode.class)
                    .collectList()
                    .block();

            if (response == null || response.isEmpty()) break;

            for (JsonNode user : response) {
                users.add(user.get("login").asText());
            }

            page++;
        }

        return users;
    }
}

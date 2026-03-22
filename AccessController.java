package com.example.github.controller;

import com.example.github.service.GitHubService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AccessController {

    private final GitHubService gitHubService;

    public AccessController(GitHubService gitHubService) {
        this.gitHubService = gitHubService;
    }

    @GetMapping("/access-report")
    public Map<String, List<String>> getAccessReport() {
        return gitHubService.generateAccessReport();
    }
}

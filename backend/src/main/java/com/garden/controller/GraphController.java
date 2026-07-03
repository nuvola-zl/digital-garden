package com.garden.controller;

import com.garden.entity.dto.Result;
import com.garden.service.GraphService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/graph")
@RequiredArgsConstructor
public class GraphController {

    private final GraphService graphService;

    @GetMapping("/nodes")
    public Result<List<Map<String, Object>>> getAllNodes() {
        return Result.success(graphService.getCurrentUserNodes());
    }

    @GetMapping("/relations")
    public Result<List<Map<String, Object>>> getAllRelations() {
        return Result.success(graphService.getCurrentUserRelations());
    }

    @GetMapping("/neighbors/{noteId}")
    public Result<List<Map<String, Object>>> getNeighbors(@PathVariable UUID noteId) {
        return Result.success(graphService.getNeighbors(noteId));
    }

    @GetMapping("/path")
    public Result<Map<String, Object>> shortestPath(@RequestParam UUID from, @RequestParam UUID to) {
        return Result.success(graphService.findShortestPath(from, to));
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.success(graphService.getGraphStats());
    }

    @GetMapping("/isolated")
    public Result<List<Map<String, Object>>> isolatedNodes() {
        return Result.success(graphService.findIsolatedNodes());
    }
}

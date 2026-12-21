package com.lunchbox_backend.app.controller;

import com.lunchbox_backend.app.dto.ApiResponse;
import com.lunchbox_backend.app.model.Lunch;
import com.lunchbox_backend.app.service.LunchServices;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lunches")
@RequiredArgsConstructor
public class LunchController {

    private final LunchServices lunchServices;

    @PostMapping
    public ResponseEntity<ApiResponse<Lunch>> createLunch(@RequestBody Lunch lunch) {
        Lunch created = lunchServices.createLunch(lunch);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Lunch item added", created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Lunch>> getLunchById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("Lunch fetched", lunchServices.getLunchById(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Lunch>>> getAllLunches() {
        return ResponseEntity.ok(ApiResponse.success("All lunches fetched", lunchServices.getAllLunches()));
    }

    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<Lunch>>> getAvailableLunches() {
        return ResponseEntity.ok(ApiResponse.success("Available lunches fetched", lunchServices.getAvailableLunches()));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<Lunch>>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(ApiResponse.success("Category lunches fetched", lunchServices.getLunchesByCategory(category)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Lunch>> updateLunch(@PathVariable String id, @RequestBody Lunch lunch) {
        return ResponseEntity.ok(ApiResponse.success("Lunch updated", lunchServices.updateLunch(id, lunch)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLunch(@PathVariable String id) {
        lunchServices.deleteLunch(id);
        return ResponseEntity.ok(ApiResponse.success("Lunch deleted", null));
    }
}
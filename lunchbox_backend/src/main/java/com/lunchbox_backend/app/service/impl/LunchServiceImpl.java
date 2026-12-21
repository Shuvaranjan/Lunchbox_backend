package com.lunchbox_backend.app.service.impl;

import com.lunchbox_backend.app.exception.ResourceNotFoundException;
import com.lunchbox_backend.app.model.Lunch;
import com.lunchbox_backend.app.repository.LunchRepository;
import com.lunchbox_backend.app.service.LunchServices;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LunchServiceImpl implements LunchServices {

    private final LunchRepository lunchRepository;

    @Override
    public Lunch createLunch(Lunch lunch) {
        return lunchRepository.save(lunch);
    }

    @Override
    public Lunch getLunchById(String id) {
        return lunchRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lunch not found with id: " + id));
    }

    @Override
    public List<Lunch> getAllLunches() {
        return lunchRepository.findAll();
    }

    @Override
    public List<Lunch> getAvailableLunches() {
        return lunchRepository.findByAvailableTrue();
    }

    @Override
    public List<Lunch> getLunchesByCategory(String category) {
        return lunchRepository.findByCategoryIgnoreCase(category);
    }

    @Override
    public Lunch updateLunch(String id, Lunch updatedLunch) {
        Lunch existingLunch = getLunchById(id);
        existingLunch.setTitle(updatedLunch.getTitle());
        existingLunch.setDescription(updatedLunch.getDescription());
        existingLunch.setPrice(updatedLunch.getPrice());
        existingLunch.setCategory(updatedLunch.getCategory());
        existingLunch.setItems(updatedLunch.getItems());
        existingLunch.setImageUrl(updatedLunch.getImageUrl());
        existingLunch.setAvailable(updatedLunch.isAvailable());
        return lunchRepository.save(existingLunch);
    }

    @Override
    public void deleteLunch(String id) {
        Lunch existingLunch = getLunchById(id);
        lunchRepository.delete(existingLunch);
    }
}
package com.lunchbox_backend.app.service;

import com.lunchbox_backend.app.model.Lunch;
import java.util.List;

public interface LunchServices {
    Lunch createLunch(Lunch lunch);
    Lunch getLunchById(String id);
    List<Lunch> getAllLunches();
    List<Lunch> getAvailableLunches();
    List<Lunch> getLunchesByCategory(String category);
    Lunch updateLunch(String id, Lunch lunch);
    void deleteLunch(String id);
}
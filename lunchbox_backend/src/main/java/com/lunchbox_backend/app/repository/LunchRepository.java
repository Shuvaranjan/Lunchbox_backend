package com.lunchbox_backend.app.repository;

import com.lunchbox_backend.app.model.Lunch;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LunchRepository extends MongoRepository<Lunch, String> {
    List<Lunch> findByAvailableTrue();
    List<Lunch> findByCategoryIgnoreCase(String category);
}
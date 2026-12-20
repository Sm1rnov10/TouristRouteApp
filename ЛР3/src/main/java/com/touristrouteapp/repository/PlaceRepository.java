package com.touristrouteapp.repository;

import com.touristrouteapp.entity.Place;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlaceRepository extends JpaRepository<Place, Long> {
}
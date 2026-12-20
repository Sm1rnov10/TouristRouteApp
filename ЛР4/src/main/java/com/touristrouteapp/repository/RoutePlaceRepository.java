package com.touristrouteapp.repository;

import com.touristrouteapp.entity.RoutePlace;
import com.touristrouteapp.entity.RoutePlaceId;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RoutePlaceRepository
        extends JpaRepository<RoutePlace, RoutePlaceId> {

    List<RoutePlace> findByRoute_IdOrderByVisitOrderAsc(Long routeId);

    @Query("SELECT DISTINCT rp.route.id FROM RoutePlace rp " +
            "WHERE rp.place.id = :placeId")
    List<Long> findRouteIdsByPlaceId(@Param("placeId") Long placeId);
}

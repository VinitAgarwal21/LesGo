package com.citycompanion.activity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.UUID;

public interface ActivityRepository extends JpaRepository<Activity, UUID> {
    List<Activity> findAllByStatusOrderByStartTimeAsc(String status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select activity from Activity activity where activity.id = :id")
    java.util.Optional<Activity> findByIdForUpdate(@Param("id") UUID id);

    @Query(value = """
        SELECT id FROM activities
        WHERE status = 'ACTIVE'
          AND location IS NOT NULL
          AND ST_DWithin(location,
              ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
              :radiusMeters)
        ORDER BY ST_Distance(location,
              ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography)
        """, nativeQuery = true)
    List<UUID> findNearbyIds(@Param("latitude") double latitude,
                             @Param("longitude") double longitude,
                             @Param("radiusMeters") double radiusMeters);
}

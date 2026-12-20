package com.citycompanion.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);

    @Query(value = """
        SELECT * FROM users u
        WHERE u.location IS NOT NULL
          AND u.notifications_enabled = true
          AND ST_DWithin(u.location,
              ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
              :radiusMeters)
        """, nativeQuery = true)
    List<User> findNear(@Param("latitude") double latitude,
                       @Param("longitude") double longitude,
                       @Param("radiusMeters") double radiusMeters);
}

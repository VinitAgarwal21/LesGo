package com.citycompanion.joinrequest;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JoinRequestRepository extends JpaRepository<JoinRequest, UUID> {
    List<JoinRequest> findAllByActivityIdOrderByCreatedAtAsc(UUID activityId);
    boolean existsByActivityIdAndRequesterId(UUID activityId, UUID requesterId);
}
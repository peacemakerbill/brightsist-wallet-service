package com.brightsist.wallet.repositories;

import com.brightsist.wallet.models.ScheduledTopup;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ScheduledTopupRepository extends MongoRepository<ScheduledTopup, String> {
    List<ScheduledTopup> findByUserIdOrderByCreatedAtDesc(String userId);

    Optional<ScheduledTopup> findByIdAndUserId(String id, String userId);

    List<ScheduledTopup> findByActiveTrueAndNextRunAtBefore(LocalDateTime time);
}

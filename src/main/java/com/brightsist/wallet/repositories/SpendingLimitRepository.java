package com.brightsist.wallet.repositories;

import com.brightsist.wallet.models.SpendingLimit;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SpendingLimitRepository extends MongoRepository<SpendingLimit, String> {
    Optional<SpendingLimit> findByUserId(String userId);
}

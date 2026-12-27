package com.brightsist.wallet.repositories;

import com.brightsist.wallet.models.UnmatchedPayment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface UnmatchedPaymentRepository extends MongoRepository<UnmatchedPayment, String> {

    Page<UnmatchedPayment> findAllByOrderByFirstSeenAtDesc(Pageable pageable);
}

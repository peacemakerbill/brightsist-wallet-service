package com.brightsist.wallet.repositories;

import com.brightsist.wallet.models.RemovedStaffWallet;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RemovedStaffWalletRepository extends MongoRepository<RemovedStaffWallet, String> {
}

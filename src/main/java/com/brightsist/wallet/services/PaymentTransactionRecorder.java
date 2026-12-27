package com.brightsist.wallet.services;

import com.brightsist.wallet.models.Payment;
import com.brightsist.wallet.models.Transaction;
import com.brightsist.wallet.models.enums.Currency;
import com.brightsist.wallet.models.enums.TransactionStatus;
import com.brightsist.wallet.models.enums.TransactionType;
import com.brightsist.wallet.repositories.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Records the Transaction row for a confirmed payment - mirrors
 * DepositTransactionRecorder/DisbursementTransactionRecorder exactly.
 */
@Service
@RequiredArgsConstructor
public class PaymentTransactionRecorder {

    private final TransactionRepository transactionRepository;

    public void record(Payment payment) {
        Transaction tx = new Transaction();
        tx.setUserId(payment.getUserId());
        tx.setWalletId(payment.getWalletId());
        tx.setType(TransactionType.PAYMENT);
        tx.setStatus(TransactionStatus.COMPLETED);
        tx.setAmount(payment.getAmount());
        tx.setCurrency(Currency.USD);
        tx.setDescription("Payment to " + payment.getService()
                + (payment.getDescription() != null && !payment.getDescription().isBlank() ? " - " + payment.getDescription() : ""));
        tx.setReference(payment.getReference());
        transactionRepository.save(tx);
    }
}
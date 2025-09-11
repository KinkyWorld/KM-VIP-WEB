package com.vipkm.giftcard.repository;

import com.vipkm.giftcard.entity.WalletLedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface WalletLedgerRepository extends JpaRepository<WalletLedgerEntry, Long> {

  @Query("select coalesce(sum(case when w.entryType='CREDIT' then w.amountCents else -w.amountCents end),0) " +
         "from WalletLedgerEntry w where w.userId = :userId")
  Long computeBalanceCents(Long userId);
}
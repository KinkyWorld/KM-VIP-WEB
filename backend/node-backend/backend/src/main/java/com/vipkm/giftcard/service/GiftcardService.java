// ...existing imports
import com.vipkm.giftcard.dto.UseKeyDtos.*;

  // (append to existing GiftcardService)
  public UseKeyResponse useKey(UseKeyRequest req) {
    var rk = keyRepo.findByKeyValue(req.redemptionKey())
      .orElseThrow(() -> new IllegalArgumentException("Key not found"));
    var now = java.time.LocalDateTime.now();
    if (rk.getExpiresAt() != null && now.isAfter(rk.getExpiresAt())) {
      rk.setStatus("EXPIRED");
      keyRepo.save(rk);
      audit("B.KEY_EXPIRED", req.userId(), "key=" + rk.getKeyValue());
      throw new IllegalStateException("Key expired");
    }
    if (!"VALIDATED".equals(rk.getStatus()) && !"PENDING".equals(rk.getStatus())) {
      throw new IllegalStateException("Key not valid for use");
    }
    // If amountCap exists, ensure fare <= cap
    if (rk.getAmountCapCents() != null && req.fareCents() > rk.getAmountCapCents()) {
      throw new IllegalStateException("Fare exceeds key cap");
    }
    // Check balance coverage (append-only debit)
    var balance = walletLedgers.computeBalanceCents(req.userId());
    if (balance < req.fareCents()) {
      audit("B.INSUFFICIENT_BALANCE", req.userId(), "fare="+req.fareCents());
      throw new IllegalStateException("Insufficient wallet balance");
    }
    walletLedgers.save(WalletLedgerEntry.builder()
      .userId(req.userId())
      .entryType("DEBIT")
      .amountCents(req.fareCents())
      .currency(CURRENCY)
      .description("Trip fare (E4.useKey)")
      .build());
    rk.setStatus("USED");
    keyRepo.save(rk);
    var newBal = walletLedgers.computeBalanceCents(req.userId());
    audit("B.KEY_USED", req.userId(), "key=" + rk.getKeyValue() + ", fare=" + req.fareCents());
    return new UseKeyResponse(req.userId(), rk.getKeyValue(), rk.getStatus(), newBal, CURRENCY);
  }
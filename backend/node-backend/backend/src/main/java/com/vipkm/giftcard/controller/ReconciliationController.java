package com.vipkm.giftcard.controller;

/*
 * Propósito: Reconciliar ledger (append-only) y devolver balance por usuario.
 * Módulo: B – Giftcard & Wallet
 * Seguridad: Solo admins en prod; dev abierto para pruebas.
 * Accesibilidad: N/A
 */
import com.vipkm.giftcard.repository.WalletLedgerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/giftcard/reconcile")
@RequiredArgsConstructor
public class ReconciliationController {

  private final WalletLedgerRepository wallet;

  @GetMapping("/{userId}")
  public ResponseEntity<?> reconcile(@PathVariable Long userId) {
    var balance = wallet.computeBalanceCents(userId);
    return ResponseEntity.ok(new ReconcileView(userId, balance == null ? 0L : balance, "EUR"));
  }

  record ReconcileView(Long userId, Long balanceCents, String currency) {}
}
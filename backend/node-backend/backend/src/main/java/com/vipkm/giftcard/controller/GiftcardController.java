// ...existing imports
import com.vipkm.giftcard.dto.UseKeyDtos.*;

  // (append to existing controller)
  @PostMapping("/use-key")
  public ResponseEntity<UseKeyResponse> useKey(@Valid @RequestBody UseKeyRequest req) {
    return ResponseEntity.ok(svc.useKey(req));
  }
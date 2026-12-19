package org.hiero.base.protocol.data;

import com.hedera.hashgraph.sdk.Hbar;
import com.hedera.hashgraph.sdk.PrivateKey;
import com.hedera.hashgraph.sdk.TokenId;
import java.time.Duration;
import java.util.Objects;
import org.jspecify.annotations.NonNull;

/**
 * Request to unpause a token. Must be signed by the token pause key.
 *
 * @param maxTransactionFee the max transaction fee
 * @param transactionValidDuration the transaction valid duration
 * @param tokenId the token to unpause
 * @param pauseKey the pause key of the token
 */
public record TokenUnpauseRequest(
    @NonNull Hbar maxTransactionFee,
    @NonNull Duration transactionValidDuration,
    @NonNull TokenId tokenId,
    @NonNull PrivateKey pauseKey)
    implements TransactionRequest {
  public TokenUnpauseRequest {
    Objects.requireNonNull(maxTransactionFee, "maxTransactionFee must not be null");
    Objects.requireNonNull(transactionValidDuration, "transactionValidDuration must not be null");
    Objects.requireNonNull(tokenId, "tokenId must not be null");
    Objects.requireNonNull(pauseKey, "pauseKey must not be null");
  }

  @NonNull
  public static TokenUnpauseRequest of(@NonNull TokenId tokenId, @NonNull PrivateKey pauseKey) {
    return new TokenUnpauseRequest(
        TransactionRequest.DEFAULT_MAX_TRANSACTION_FEE,
        TransactionRequest.DEFAULT_TRANSACTION_VALID_DURATION,
        tokenId,
        pauseKey);
  }

  @NonNull
  public static TokenUnpauseRequest of(@NonNull String tokenId, @NonNull PrivateKey pauseKey) {
    Objects.requireNonNull(tokenId, "tokenId must not be null");
    return of(TokenId.fromString(tokenId), pauseKey);
  }
}

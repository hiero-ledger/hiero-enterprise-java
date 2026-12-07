package org.hiero.base.test;

import com.hedera.hashgraph.sdk.CustomFee;
import com.hedera.hashgraph.sdk.CustomFixedFee;
import com.hedera.hashgraph.sdk.CustomRoyaltyFee;
import com.hedera.hashgraph.sdk.Hbar;
import com.hedera.hashgraph.sdk.PrivateKey;
import com.hedera.hashgraph.sdk.Status;
import com.hedera.hashgraph.sdk.TokenId;
import com.hedera.hashgraph.sdk.TokenType;
import java.util.List;
import org.hiero.base.HieroException;
import org.hiero.base.data.Account;
import org.hiero.base.implementation.ProtocolLayerClientImpl;
import org.hiero.base.protocol.ProtocolLayerClient;
import org.hiero.base.protocol.data.AccountCreateRequest;
import org.hiero.base.protocol.data.AccountCreateResult;
import org.hiero.base.protocol.data.TokenAssociateRequest;
import org.hiero.base.protocol.data.TokenBurnRequest;
import org.hiero.base.protocol.data.TokenCreateRequest;
import org.hiero.base.protocol.data.TokenCreateResult;
import org.hiero.base.protocol.data.TokenDeleteRequest;
import org.hiero.base.protocol.data.TokenDeleteResult;
import org.hiero.base.protocol.data.TokenFeeScheduleUpdateRequest;
import org.hiero.base.protocol.data.TokenFeeScheduleUpdateResult;
import org.hiero.base.protocol.data.TokenFreezeRequest;
import org.hiero.base.protocol.data.TokenFreezeResult;
import org.hiero.base.protocol.data.TokenGrantKycRequest;
import org.hiero.base.protocol.data.TokenGrantKycResult;
import org.hiero.base.protocol.data.TokenMintRequest;
import org.hiero.base.protocol.data.TokenMintResult;
import org.hiero.base.protocol.data.TokenPauseRequest;
import org.hiero.base.protocol.data.TokenPauseResult;
import org.hiero.base.protocol.data.TokenRevokeKycRequest;
import org.hiero.base.protocol.data.TokenRevokeKycResult;
import org.hiero.base.protocol.data.TokenTransferRequest;
import org.hiero.base.protocol.data.TokenUnfreezeRequest;
import org.hiero.base.protocol.data.TokenUnfreezeResult;
import org.hiero.base.protocol.data.TokenUnpauseRequest;
import org.hiero.base.protocol.data.TokenUnpauseResult;
import org.hiero.base.protocol.data.TokenUpdateNftsRequest;
import org.hiero.base.protocol.data.TokenUpdateNftsResult;
import org.hiero.base.protocol.data.TokenUpdateRequest;
import org.hiero.base.protocol.data.TokenUpdateResult;
import org.hiero.base.protocol.data.TokenWipeRequest;
import org.hiero.base.protocol.data.TokenWipeResult;
import org.hiero.base.test.config.HieroTestContext;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class ProtocolLayerClientTokenTests {

  private static HieroTestContext hieroTestContext;

  private static ProtocolLayerClient protocolLayerClient;

  @BeforeAll
  static void init() {
    hieroTestContext = new HieroTestContext();
    protocolLayerClient = new ProtocolLayerClientImpl(hieroTestContext);
  }

  @Test
  void testBurnNft() throws Exception {
    // given
    final TokenCreateRequest tokenCreateRequest =
        TokenCreateRequest.of(
            "Test NFT",
            "TST",
            TokenType.NON_FUNGIBLE_UNIQUE,
            hieroTestContext.getOperatorAccount());
    final TokenCreateResult tokenCreateResult =
        protocolLayerClient.executeTokenCreateTransaction(tokenCreateRequest);
    final TokenId tokenId = tokenCreateResult.tokenId();

    final TokenMintRequest tokenMintRequest =
        TokenMintRequest.of(
            tokenId,
            hieroTestContext.getOperatorAccount().privateKey(),
            "https://example.com/metadata");
    final TokenMintResult tokenMintResult =
        protocolLayerClient.executeMintTokenTransaction(tokenMintRequest);
    final Long serial = tokenMintResult.serials().get(0);

    // when
    final TokenBurnRequest tokenBurnRequest =
        TokenBurnRequest.of(tokenId, serial, hieroTestContext.getOperatorAccount().privateKey());

    // then
    Assertions.assertDoesNotThrow(
        () -> protocolLayerClient.executeBurnTokenTransaction(tokenBurnRequest));
  }

  @Test
  void testWipeNft() throws Exception {
    // given — create wipeable NFT type, mint, transfer off treasury, then wipe
    final Account operator = hieroTestContext.getOperatorAccount();
    final TokenCreateRequest tokenCreateRequest =
        TokenCreateRequest.of(
            "Wipe NFT",
            "WIP",
            operator.accountId(),
            operator.privateKey(),
            TokenType.NON_FUNGIBLE_UNIQUE,
            operator.privateKey(),
            null,
            operator.privateKey());
    final TokenId tokenId =
        protocolLayerClient.executeTokenCreateTransaction(tokenCreateRequest).tokenId();

    final Long serial =
        protocolLayerClient
            .executeMintTokenTransaction(
                TokenMintRequest.of(
                    tokenId, operator.privateKey(), "https://example.com/wipe-metadata"))
            .serials()
            .get(0);

    final AccountCreateResult accountCreateResult =
        protocolLayerClient.executeAccountCreateTransaction(AccountCreateRequest.of(Hbar.from(2)));
    final Account holder = accountCreateResult.newAccount();

    protocolLayerClient.executeTokenAssociateTransaction(
        TokenAssociateRequest.of(tokenId, holder.accountId(), holder.privateKey()));
    protocolLayerClient.executeTransferTransaction(
        TokenTransferRequest.of(
            tokenId,
            List.of(serial),
            operator.accountId(),
            holder.accountId(),
            operator.privateKey()));

    // when
    final TokenWipeRequest wipeRequest =
        TokenWipeRequest.of(tokenId, holder.accountId(), serial, operator.privateKey());
    final TokenWipeResult wipeResult = protocolLayerClient.executeWipeTokenTransaction(wipeRequest);

    // then
    Assertions.assertNotNull(wipeResult);
    Assertions.assertNotNull(wipeResult.transactionId());
    Assertions.assertNotNull(wipeResult.totalSupply());
  }

  @Test
  void testFreezeAndUnfreezeNftAccount() throws Exception {
    // given — create NFT type with freeze key, associate holder account
    final Account operator = hieroTestContext.getOperatorAccount();
    final TokenCreateRequest tokenCreateRequest =
        TokenCreateRequest.of(
            "Freeze NFT",
            "FRZ",
            operator.accountId(),
            operator.privateKey(),
            TokenType.NON_FUNGIBLE_UNIQUE,
            operator.privateKey(),
            null,
            null,
            operator.privateKey());
    final TokenId tokenId =
        protocolLayerClient.executeTokenCreateTransaction(tokenCreateRequest).tokenId();

    final AccountCreateResult accountCreateResult =
        protocolLayerClient.executeAccountCreateTransaction(AccountCreateRequest.of(Hbar.from(2)));
    final Account holder = accountCreateResult.newAccount();

    protocolLayerClient.executeTokenAssociateTransaction(
        TokenAssociateRequest.of(tokenId, holder.accountId(), holder.privateKey()));

    // when — freeze then unfreeze
    final TokenFreezeRequest freezeRequest =
        TokenFreezeRequest.of(tokenId, holder.accountId(), operator.privateKey());
    final TokenFreezeResult freezeResult =
        protocolLayerClient.executeTokenFreezeTransaction(freezeRequest);

    final TokenUnfreezeRequest unfreezeRequest =
        TokenUnfreezeRequest.of(tokenId, holder.accountId(), operator.privateKey());
    final TokenUnfreezeResult unfreezeResult =
        protocolLayerClient.executeTokenUnfreezeTransaction(unfreezeRequest);

    // then
    Assertions.assertNotNull(freezeResult);
    Assertions.assertNotNull(freezeResult.transactionId());
    Assertions.assertEquals(Status.SUCCESS, freezeResult.status());
    Assertions.assertNotNull(unfreezeResult);
    Assertions.assertNotNull(unfreezeResult.transactionId());
    Assertions.assertEquals(Status.SUCCESS, unfreezeResult.status());
  }

  @Test
  void testGrantAndRevokeKycNftAccount() throws Exception {
    // given — create NFT type with KYC key, associate holder account
    final Account operator = hieroTestContext.getOperatorAccount();
    final TokenCreateRequest tokenCreateRequest =
        TokenCreateRequest.of(
            "KYC NFT",
            "KYC",
            operator.accountId(),
            operator.privateKey(),
            TokenType.NON_FUNGIBLE_UNIQUE,
            operator.privateKey(),
            null,
            null,
            null,
            operator.privateKey());
    final TokenId tokenId =
        protocolLayerClient.executeTokenCreateTransaction(tokenCreateRequest).tokenId();

    final AccountCreateResult accountCreateResult =
        protocolLayerClient.executeAccountCreateTransaction(AccountCreateRequest.of(Hbar.from(2)));
    final Account holder = accountCreateResult.newAccount();

    protocolLayerClient.executeTokenAssociateTransaction(
        TokenAssociateRequest.of(tokenId, holder.accountId(), holder.privateKey()));

    // when — grant then revoke KYC
    final TokenGrantKycRequest grantKycRequest =
        TokenGrantKycRequest.of(tokenId, holder.accountId(), operator.privateKey());
    final TokenGrantKycResult grantKycResult =
        protocolLayerClient.executeTokenGrantKycTransaction(grantKycRequest);

    final TokenRevokeKycRequest revokeKycRequest =
        TokenRevokeKycRequest.of(tokenId, holder.accountId(), operator.privateKey());
    final TokenRevokeKycResult revokeKycResult =
        protocolLayerClient.executeTokenRevokeKycTransaction(revokeKycRequest);

    // then
    Assertions.assertNotNull(grantKycResult);
    Assertions.assertNotNull(grantKycResult.transactionId());
    Assertions.assertEquals(Status.SUCCESS, grantKycResult.status());
    Assertions.assertNotNull(revokeKycResult);
    Assertions.assertNotNull(revokeKycResult.transactionId());
    Assertions.assertEquals(Status.SUCCESS, revokeKycResult.status());
  }

  @Test
  void testUpdateNftFeeSchedule() throws Exception {
    // given — create NFT type with fee schedule key
    final Account operator = hieroTestContext.getOperatorAccount();
    final TokenCreateRequest tokenCreateRequest =
        TokenCreateRequest.of(
            "Fee NFT",
            "FEE",
            operator.accountId(),
            operator.privateKey(),
            TokenType.NON_FUNGIBLE_UNIQUE,
            operator.privateKey(),
            null,
            null,
            null,
            null,
            operator.privateKey());
    final TokenId tokenId =
        protocolLayerClient.executeTokenCreateTransaction(tokenCreateRequest).tokenId();

    final List<CustomFee> customFees =
        List.of(
            new CustomRoyaltyFee()
                .setNumerator(1)
                .setDenominator(10)
                .setFallbackFee(new CustomFixedFee().setHbarAmount(Hbar.from(1)))
                .setFeeCollectorAccountId(operator.accountId()),
            new CustomFixedFee()
                .setHbarAmount(Hbar.from(1))
                .setFeeCollectorAccountId(operator.accountId()));

    // when — set fees, then remove them again
    final TokenFeeScheduleUpdateResult updateResult =
        protocolLayerClient.executeTokenFeeScheduleUpdateTransaction(
            TokenFeeScheduleUpdateRequest.of(tokenId, customFees, operator.privateKey()));
    final TokenFeeScheduleUpdateResult clearResult =
        protocolLayerClient.executeTokenFeeScheduleUpdateTransaction(
            TokenFeeScheduleUpdateRequest.of(tokenId, List.of(), operator.privateKey()));

    // then
    Assertions.assertNotNull(updateResult);
    Assertions.assertNotNull(updateResult.transactionId());
    Assertions.assertEquals(Status.SUCCESS, updateResult.status());
    Assertions.assertNotNull(clearResult);
    Assertions.assertEquals(Status.SUCCESS, clearResult.status());
  }

  @Test
  void testUpdateNftFeeScheduleWithoutFeeScheduleKeyFails() throws Exception {
    // given — NFT type created without a fee schedule key
    final TokenCreateRequest tokenCreateRequest =
        TokenCreateRequest.of(
            "NoFeeKey NFT",
            "NFK",
            TokenType.NON_FUNGIBLE_UNIQUE,
            hieroTestContext.getOperatorAccount());
    final TokenId tokenId =
        protocolLayerClient.executeTokenCreateTransaction(tokenCreateRequest).tokenId();

    final TokenFeeScheduleUpdateRequest request =
        TokenFeeScheduleUpdateRequest.of(
            tokenId,
            List.of(new CustomFixedFee().setHbarAmount(Hbar.from(1))),
            hieroTestContext.getOperatorAccount().privateKey());

    // then
    Assertions.assertThrows(
        HieroException.class,
        () -> protocolLayerClient.executeTokenFeeScheduleUpdateTransaction(request));
  }

  @Test
  void testPauseNft() throws Exception {
    // given
    final Account operator = hieroTestContext.getOperatorAccount();

    final TokenCreateRequest tokenCreateRequest =
        TokenCreateRequest.of(
            "Pause NFT",
            "PAUSE",
            operator.accountId(),
            operator.privateKey(),
            TokenType.NON_FUNGIBLE_UNIQUE,
            operator.privateKey(),
            null,
            null,
            null,
            null,
            null,
            operator.privateKey());
    final TokenId tokenId =
        protocolLayerClient.executeTokenCreateTransaction(tokenCreateRequest).tokenId();
    // when
    final TokenPauseRequest pauseRequest = TokenPauseRequest.of(tokenId, operator.privateKey());
    final TokenPauseResult pauseResult =
        protocolLayerClient.executeTokenPauseTransaction(pauseRequest);

    // then
    Assertions.assertNotNull(pauseResult);
    Assertions.assertNotNull(pauseResult.transactionId());
    Assertions.assertEquals(Status.SUCCESS, pauseResult.status());
  }

  @Test
  void testUnpauseNft() throws Exception {
    // given
    final Account operator = hieroTestContext.getOperatorAccount();

    final TokenCreateRequest tokenCreateRequest =
        TokenCreateRequest.of(
            "Unpause NFT",
            "UNPAUSE",
            operator.accountId(),
            operator.privateKey(),
            TokenType.NON_FUNGIBLE_UNIQUE,
            operator.privateKey(),
            null,
            null,
            null,
            null,
            null,
            operator.privateKey());
    final TokenId tokenId =
        protocolLayerClient.executeTokenCreateTransaction(tokenCreateRequest).tokenId();
    final TokenPauseRequest pauseRequest = TokenPauseRequest.of(tokenId, operator.privateKey());
    protocolLayerClient.executeTokenPauseTransaction(pauseRequest);
    // when
    final TokenUnpauseRequest unpauseRequest =
        TokenUnpauseRequest.of(tokenId, operator.privateKey());
    final TokenUnpauseResult unpauseResult =
        protocolLayerClient.executeTokenUnpauseTransaction(unpauseRequest);
    // then
    Assertions.assertNotNull(unpauseResult);
    Assertions.assertNotNull(unpauseResult.transactionId());
    Assertions.assertEquals(Status.SUCCESS, unpauseResult.status());
  }

  @Test
  void testPauseNftWithoutPauseKeyFails() throws Exception {
    // given: NFT type without a pause key
    final TokenCreateRequest tokenCreateRequest =
        TokenCreateRequest.of(
            "NoPauseKey NFT",
            "NPK",
            TokenType.NON_FUNGIBLE_UNIQUE,
            hieroTestContext.getOperatorAccount());
    final TokenId tokenId =
        protocolLayerClient.executeTokenCreateTransaction(tokenCreateRequest).tokenId();
    final TokenPauseRequest request =
        TokenPauseRequest.of(tokenId, hieroTestContext.getOperatorAccount().privateKey());
    // then
    Assertions.assertThrows(
        HieroException.class, () -> protocolLayerClient.executeTokenPauseTransaction(request));
  }

  @Test
  void testDeleteNftType() throws Exception {
    // given — create an empty NFT type (no minted serials)
    final TokenCreateRequest tokenCreateRequest =
        TokenCreateRequest.of(
            "Delete NFT",
            "DEL",
            TokenType.NON_FUNGIBLE_UNIQUE,
            hieroTestContext.getOperatorAccount());
    final TokenCreateResult tokenCreateResult =
        protocolLayerClient.executeTokenCreateTransaction(tokenCreateRequest);
    final TokenId tokenId = tokenCreateResult.tokenId();

    // when
    final TokenDeleteRequest tokenDeleteRequest =
        TokenDeleteRequest.of(tokenId, hieroTestContext.getOperatorAccount().privateKey());
    final TokenDeleteResult tokenDeleteResult =
        protocolLayerClient.executeTokenDeleteTransaction(tokenDeleteRequest);

    // then
    Assertions.assertNotNull(tokenDeleteResult);
    Assertions.assertNotNull(tokenDeleteResult.transactionId());
  }

  @Test
  void testUpdateNftType() throws Exception {
    // given
    final TokenCreateRequest tokenCreateRequest =
        TokenCreateRequest.of(
            "Update NFT",
            "UPD",
            TokenType.NON_FUNGIBLE_UNIQUE,
            hieroTestContext.getOperatorAccount());
    final TokenCreateResult tokenCreateResult =
        protocolLayerClient.executeTokenCreateTransaction(tokenCreateRequest);
    final TokenId tokenId = tokenCreateResult.tokenId();

    // when
    final TokenUpdateRequest tokenUpdateRequest =
        TokenUpdateRequest.of(
            tokenId, hieroTestContext.getOperatorAccount().privateKey(), "Updated NFT", "UNFT");
    final TokenUpdateResult tokenUpdateResult =
        protocolLayerClient.executeTokenUpdateTransaction(tokenUpdateRequest);

    // then
    Assertions.assertNotNull(tokenUpdateResult);
    Assertions.assertNotNull(tokenUpdateResult.transactionId());
    Assertions.assertEquals(Status.SUCCESS, tokenUpdateResult.status());
  }

  @Test
  void testUpdateNftMetadata() throws Exception {
    // given — mint stays in treasury so supply key can update metadata (HIP-850)
    final TokenCreateRequest tokenCreateRequest =
        TokenCreateRequest.of(
            "Meta NFT",
            "META",
            TokenType.NON_FUNGIBLE_UNIQUE,
            hieroTestContext.getOperatorAccount());
    final TokenCreateResult tokenCreateResult =
        protocolLayerClient.executeTokenCreateTransaction(tokenCreateRequest);
    final TokenId tokenId = tokenCreateResult.tokenId();

    final TokenMintRequest tokenMintRequest =
        TokenMintRequest.of(
            tokenId, hieroTestContext.getOperatorAccount().privateKey(), "https://example.com/old");
    final TokenMintResult tokenMintResult =
        protocolLayerClient.executeMintTokenTransaction(tokenMintRequest);
    final Long serial = tokenMintResult.serials().get(0);

    // when
    final byte[] updatedMetadata = "https://example.com/new".getBytes();
    final TokenUpdateNftsRequest updateRequest =
        TokenUpdateNftsRequest.of(
            tokenId, serial, updatedMetadata, hieroTestContext.getOperatorAccount().privateKey());
    final TokenUpdateNftsResult updateResult =
        protocolLayerClient.executeTokenUpdateNftsTransaction(updateRequest);

    // then
    Assertions.assertNotNull(updateResult);
    Assertions.assertNotNull(updateResult.transactionId());
    Assertions.assertEquals(Status.SUCCESS, updateResult.status());
  }

  @Test
  void testUpdateNftMetadataWithMetadataKey() throws Exception {
    // given — create with a dedicated metadata key, then transfer out of treasury
    final PrivateKey metadataKey = PrivateKey.generateECDSA();
    final Account operator = hieroTestContext.getOperatorAccount();
    final TokenCreateRequest tokenCreateRequest =
        TokenCreateRequest.of(
            "MetaKey NFT",
            "MKEY",
            operator.accountId(),
            operator.privateKey(),
            TokenType.NON_FUNGIBLE_UNIQUE,
            operator.privateKey(),
            metadataKey);
    final TokenCreateResult tokenCreateResult =
        protocolLayerClient.executeTokenCreateTransaction(tokenCreateRequest);
    final TokenId tokenId = tokenCreateResult.tokenId();

    final TokenMintRequest tokenMintRequest =
        TokenMintRequest.of(tokenId, operator.privateKey(), "https://example.com/old");
    final TokenMintResult tokenMintResult =
        protocolLayerClient.executeMintTokenTransaction(tokenMintRequest);
    final Long serial = tokenMintResult.serials().get(0);

    final Account receiver =
        protocolLayerClient
            .executeAccountCreateTransaction(AccountCreateRequest.of(Hbar.from(1L)))
            .newAccount();
    protocolLayerClient.executeTokenAssociateTransaction(
        TokenAssociateRequest.of(tokenId, receiver.accountId(), receiver.privateKey()));
    protocolLayerClient.executeTransferTransaction(
        TokenTransferRequest.of(
            tokenId, serial, operator.accountId(), receiver.accountId(), operator.privateKey()));

    // when — update using the metadata key after transfer out of treasury
    final byte[] updatedMetadata = "https://example.com/new".getBytes();
    final TokenUpdateNftsRequest updateRequest =
        TokenUpdateNftsRequest.of(tokenId, serial, updatedMetadata, metadataKey);
    final TokenUpdateNftsResult updateResult =
        protocolLayerClient.executeTokenUpdateNftsTransaction(updateRequest);

    // then
    Assertions.assertNotNull(updateResult);
    Assertions.assertNotNull(updateResult.transactionId());
    Assertions.assertEquals(Status.SUCCESS, updateResult.status());
  }
}

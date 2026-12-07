package org.hiero.base.test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.hedera.hashgraph.sdk.AccountId;
import com.hedera.hashgraph.sdk.CustomFee;
import com.hedera.hashgraph.sdk.CustomFixedFee;
import com.hedera.hashgraph.sdk.CustomFractionalFee;
import com.hedera.hashgraph.sdk.CustomRoyaltyFee;
import com.hedera.hashgraph.sdk.Hbar;
import com.hedera.hashgraph.sdk.PrivateKey;
import com.hedera.hashgraph.sdk.PublicKey;
import com.hedera.hashgraph.sdk.TokenId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.LongStream;
import org.hiero.base.HieroException;
import org.hiero.base.data.Account;
import org.hiero.base.implementation.NftClientImpl;
import org.hiero.base.protocol.ProtocolLayerClient;
import org.hiero.base.protocol.data.NftAllowanceApproveRequest;
import org.hiero.base.protocol.data.NftAllowanceApproveResult;
import org.hiero.base.protocol.data.NftApprovedTransferRequest;
import org.hiero.base.protocol.data.NftApprovedTransferResult;
import org.hiero.base.protocol.data.TokenAirdropRequest;
import org.hiero.base.protocol.data.TokenAirdropResult;
import org.hiero.base.protocol.data.TokenAssociateRequest;
import org.hiero.base.protocol.data.TokenAssociateResult;
import org.hiero.base.protocol.data.TokenBurnRequest;
import org.hiero.base.protocol.data.TokenBurnResult;
import org.hiero.base.protocol.data.TokenCancelAirdropRequest;
import org.hiero.base.protocol.data.TokenCancelAirdropResult;
import org.hiero.base.protocol.data.TokenCreateRequest;
import org.hiero.base.protocol.data.TokenCreateResult;
import org.hiero.base.protocol.data.TokenDeleteRequest;
import org.hiero.base.protocol.data.TokenDeleteResult;
import org.hiero.base.protocol.data.TokenDissociateRequest;
import org.hiero.base.protocol.data.TokenDissociateResult;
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
import org.hiero.base.protocol.data.TokenRejectRequest;
import org.hiero.base.protocol.data.TokenRejectResult;
import org.hiero.base.protocol.data.TokenRevokeKycRequest;
import org.hiero.base.protocol.data.TokenRevokeKycResult;
import org.hiero.base.protocol.data.TokenTransferRequest;
import org.hiero.base.protocol.data.TokenTransferResult;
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
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

public class NftClientImplTest {
  ProtocolLayerClient protocolLayerClient;
  Account operationalAccount;
  NftClientImpl nftClientImpl;

  ArgumentCaptor<TokenCreateRequest> tokenRequestCaptor =
      ArgumentCaptor.forClass(TokenCreateRequest.class);
  ArgumentCaptor<TokenTransferRequest> tokenTransferCaptor =
      ArgumentCaptor.forClass(TokenTransferRequest.class);
  ArgumentCaptor<TokenAirdropRequest> tokenAirdropCaptor =
      ArgumentCaptor.forClass(TokenAirdropRequest.class);
  ArgumentCaptor<TokenCancelAirdropRequest> tokenCancelAirdropCaptor =
      ArgumentCaptor.forClass(TokenCancelAirdropRequest.class);
  ArgumentCaptor<TokenRejectRequest> tokenRejectCaptor =
      ArgumentCaptor.forClass(TokenRejectRequest.class);
  ArgumentCaptor<NftApprovedTransferRequest> nftApprovedTransferCaptor =
      ArgumentCaptor.forClass(NftApprovedTransferRequest.class);
  ArgumentCaptor<TokenBurnRequest> tokenBurnCaptor =
      ArgumentCaptor.forClass(TokenBurnRequest.class);
  ArgumentCaptor<TokenWipeRequest> tokenWipeCaptor =
      ArgumentCaptor.forClass(TokenWipeRequest.class);
  ArgumentCaptor<TokenAssociateRequest> tokenAssociateCaptor =
      ArgumentCaptor.forClass(TokenAssociateRequest.class);
  ArgumentCaptor<TokenDissociateRequest> tokenDissociateCaptor =
      ArgumentCaptor.forClass(TokenDissociateRequest.class);
  ArgumentCaptor<TokenFreezeRequest> tokenFreezeCaptor =
      ArgumentCaptor.forClass(TokenFreezeRequest.class);
  ArgumentCaptor<TokenUnfreezeRequest> tokenUnfreezeCaptor =
      ArgumentCaptor.forClass(TokenUnfreezeRequest.class);
  ArgumentCaptor<TokenGrantKycRequest> tokenGrantKycCaptor =
      ArgumentCaptor.forClass(TokenGrantKycRequest.class);
  ArgumentCaptor<TokenRevokeKycRequest> tokenRevokeKycCaptor =
      ArgumentCaptor.forClass(TokenRevokeKycRequest.class);
  ArgumentCaptor<TokenMintRequest> tokenMintCaptor =
      ArgumentCaptor.forClass(TokenMintRequest.class);

  @BeforeEach
  public void setup() {
    protocolLayerClient = Mockito.mock(ProtocolLayerClient.class);
    operationalAccount = Mockito.mock(Account.class);
    nftClientImpl = new NftClientImpl(protocolLayerClient, operationalAccount);
  }

  @Test
  void testCreateNftWithNameAndSymbol() throws HieroException {
    // mock
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final AccountId accountId = AccountId.fromString("1.2.3");
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final TokenCreateResult tokenCreateResult = mock(TokenCreateResult.class);

    // given
    final String name = "TOKEN";
    final String symbol = "NFT";

    // when
    when(operationalAccount.privateKey()).thenReturn(privateKey);
    when(operationalAccount.accountId()).thenReturn(accountId);
    when(protocolLayerClient.executeTokenCreateTransaction(any(TokenCreateRequest.class)))
        .thenReturn(tokenCreateResult);
    when(tokenCreateResult.tokenId()).thenReturn(tokenId);

    final TokenId result = nftClientImpl.createNftType(name, symbol);

    // then
    // 1st for treasuryKey and 2nd for supplier Key
    verify(operationalAccount, times(2)).privateKey();
    verify(operationalAccount, times(1)).accountId();
    verify(protocolLayerClient, times(1))
        .executeTokenCreateTransaction(tokenRequestCaptor.capture());

    TokenCreateRequest tokenCreateRequest = tokenRequestCaptor.getValue();

    Assertions.assertEquals(privateKey, tokenCreateRequest.treasuryKey());
    Assertions.assertEquals(privateKey, tokenCreateRequest.supplyKey());
    Assertions.assertEquals(accountId, tokenCreateRequest.treasuryAccountId());
    Assertions.assertEquals(name, tokenCreateRequest.name());
    Assertions.assertEquals(symbol, tokenCreateRequest.symbol());
    Assertions.assertEquals(tokenId, result);
  }

  @Test
  void testCreateNftWithNameSymbolAndSupplier() throws HieroException {
    // mock
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final AccountId accountId = AccountId.fromString("1.2.3");
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final TokenCreateResult tokenCreateResult = Mockito.mock(TokenCreateResult.class);

    // given
    final String name = "TOKEN";
    final String symbol = "NFT";
    final PrivateKey supplierKey = PrivateKey.generateECDSA();

    // when
    when(operationalAccount.privateKey()).thenReturn(privateKey);
    when(operationalAccount.accountId()).thenReturn(accountId);
    when(protocolLayerClient.executeTokenCreateTransaction(any(TokenCreateRequest.class)))
        .thenReturn(tokenCreateResult);
    when(tokenCreateResult.tokenId()).thenReturn(tokenId);

    final TokenId result = nftClientImpl.createNftType(name, symbol, supplierKey);

    // then
    verify(operationalAccount, times(1)).privateKey();
    verify(operationalAccount, times(1)).accountId();
    verify(protocolLayerClient, times(1))
        .executeTokenCreateTransaction(tokenRequestCaptor.capture());

    TokenCreateRequest tokenCreateRequest = tokenRequestCaptor.getValue();

    Assertions.assertEquals(privateKey, tokenCreateRequest.treasuryKey());
    Assertions.assertEquals(supplierKey, tokenCreateRequest.supplyKey());
    Assertions.assertEquals(accountId, tokenCreateRequest.treasuryAccountId());
    Assertions.assertEquals(name, tokenCreateRequest.name());
    Assertions.assertEquals(symbol, tokenCreateRequest.symbol());

    Assertions.assertEquals(tokenId, result);
  }

  @Test
  void testCreateNftWithNameSymbolTreasuryAccountIdAndKey() throws HieroException {
    // mock
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final TokenCreateResult tokenCreateResult = Mockito.mock(TokenCreateResult.class);

    // given
    final String name = "TOKEN";
    final String symbol = "NFT";
    final PrivateKey treasuryKey = PrivateKey.generateECDSA();
    final AccountId accountId = AccountId.fromString("1.2.3");

    // when
    when(operationalAccount.privateKey()).thenReturn(privateKey);
    when(protocolLayerClient.executeTokenCreateTransaction(any(TokenCreateRequest.class)))
        .thenReturn(tokenCreateResult);
    when(tokenCreateResult.tokenId()).thenReturn(tokenId);

    final TokenId result = nftClientImpl.createNftType(name, symbol, accountId, treasuryKey);

    // then
    verify(operationalAccount, times(1)).privateKey();
    verify(protocolLayerClient, times(1))
        .executeTokenCreateTransaction(tokenRequestCaptor.capture());

    TokenCreateRequest tokenCreateRequest = tokenRequestCaptor.getValue();

    Assertions.assertEquals(treasuryKey, tokenCreateRequest.treasuryKey());
    Assertions.assertEquals(privateKey, tokenCreateRequest.supplyKey());
    Assertions.assertEquals(accountId, tokenCreateRequest.treasuryAccountId());
    Assertions.assertEquals(name, tokenCreateRequest.name());
    Assertions.assertEquals(symbol, tokenCreateRequest.symbol());

    Assertions.assertEquals(tokenId, result);
  }

  @Test
  void testCreateNftWithAllParam() throws HieroException {
    // mock
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final TokenCreateResult tokenCreateResult = Mockito.mock(TokenCreateResult.class);

    // given
    final String name = "TOKEN";
    final String symbol = "NFT";
    final PrivateKey supplierKey = PrivateKey.generateECDSA();
    final PrivateKey treasuryKey = PrivateKey.generateECDSA();
    final AccountId accountId = AccountId.fromString("1.2.3");

    // when
    when(protocolLayerClient.executeTokenCreateTransaction(any(TokenCreateRequest.class)))
        .thenReturn(tokenCreateResult);
    when(tokenCreateResult.tokenId()).thenReturn(tokenId);

    final TokenId result =
        nftClientImpl.createNftType(name, symbol, accountId, treasuryKey, supplierKey);

    // then
    verify(protocolLayerClient, times(1))
        .executeTokenCreateTransaction(tokenRequestCaptor.capture());

    TokenCreateRequest tokenCreateRequest = tokenRequestCaptor.getValue();

    Assertions.assertEquals(treasuryKey, tokenCreateRequest.treasuryKey());
    Assertions.assertEquals(supplierKey, tokenCreateRequest.supplyKey());
    Assertions.assertEquals(accountId, tokenCreateRequest.treasuryAccountId());
    Assertions.assertEquals(name, tokenCreateRequest.name());
    Assertions.assertEquals(symbol, tokenCreateRequest.symbol());
    Assertions.assertNull(tokenCreateRequest.metadataKey());

    Assertions.assertEquals(tokenId, result);
  }

  @Test
  void testCreateNftWithMetadataKey() throws HieroException {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final TokenCreateResult tokenCreateResult = Mockito.mock(TokenCreateResult.class);

    final String name = "TOKEN";
    final String symbol = "NFT";
    final PrivateKey supplierKey = PrivateKey.generateECDSA();
    final PrivateKey treasuryKey = PrivateKey.generateECDSA();
    final PrivateKey metadataKey = PrivateKey.generateECDSA();
    final AccountId accountId = AccountId.fromString("1.2.3");

    when(protocolLayerClient.executeTokenCreateTransaction(any(TokenCreateRequest.class)))
        .thenReturn(tokenCreateResult);
    when(tokenCreateResult.tokenId()).thenReturn(tokenId);

    final TokenId result =
        nftClientImpl.createNftType(name, symbol, accountId, treasuryKey, supplierKey, metadataKey);

    verify(protocolLayerClient, times(1))
        .executeTokenCreateTransaction(tokenRequestCaptor.capture());

    TokenCreateRequest tokenCreateRequest = tokenRequestCaptor.getValue();

    Assertions.assertEquals(treasuryKey, tokenCreateRequest.treasuryKey());
    Assertions.assertEquals(supplierKey, tokenCreateRequest.supplyKey());
    Assertions.assertEquals(metadataKey, tokenCreateRequest.metadataKey());
    Assertions.assertEquals(accountId, tokenCreateRequest.treasuryAccountId());
    Assertions.assertEquals(name, tokenCreateRequest.name());
    Assertions.assertEquals(symbol, tokenCreateRequest.symbol());
    Assertions.assertEquals(tokenId, result);
  }

  @Test
  void testCreateNftWithSupplierAndMetadataKey() throws HieroException {
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final AccountId accountId = AccountId.fromString("1.2.3");
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final TokenCreateResult tokenCreateResult = Mockito.mock(TokenCreateResult.class);

    final String name = "TOKEN";
    final String symbol = "NFT";
    final PrivateKey supplierKey = PrivateKey.generateECDSA();
    final PrivateKey metadataKey = PrivateKey.generateECDSA();

    when(operationalAccount.privateKey()).thenReturn(privateKey);
    when(operationalAccount.accountId()).thenReturn(accountId);
    when(protocolLayerClient.executeTokenCreateTransaction(any(TokenCreateRequest.class)))
        .thenReturn(tokenCreateResult);
    when(tokenCreateResult.tokenId()).thenReturn(tokenId);

    final TokenId result = nftClientImpl.createNftType(name, symbol, supplierKey, metadataKey);

    verify(protocolLayerClient, times(1))
        .executeTokenCreateTransaction(tokenRequestCaptor.capture());

    TokenCreateRequest tokenCreateRequest = tokenRequestCaptor.getValue();

    Assertions.assertEquals(privateKey, tokenCreateRequest.treasuryKey());
    Assertions.assertEquals(supplierKey, tokenCreateRequest.supplyKey());
    Assertions.assertEquals(metadataKey, tokenCreateRequest.metadataKey());
    Assertions.assertEquals(accountId, tokenCreateRequest.treasuryAccountId());
    Assertions.assertEquals(tokenId, result);
  }

  @Test
  void testCreateNftWithKycKey() throws HieroException {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final TokenCreateResult tokenCreateResult = Mockito.mock(TokenCreateResult.class);

    final String name = "TOKEN";
    final String symbol = "NFT";
    final PrivateKey supplierKey = PrivateKey.generateECDSA();
    final PrivateKey treasuryKey = PrivateKey.generateECDSA();
    final PrivateKey kycKey = PrivateKey.generateECDSA();
    final AccountId accountId = AccountId.fromString("1.2.3");

    when(protocolLayerClient.executeTokenCreateTransaction(any(TokenCreateRequest.class)))
        .thenReturn(tokenCreateResult);
    when(tokenCreateResult.tokenId()).thenReturn(tokenId);

    final TokenId result =
        nftClientImpl.createNftType(
            name, symbol, accountId, treasuryKey, supplierKey, null, kycKey);

    verify(protocolLayerClient, times(1))
        .executeTokenCreateTransaction(tokenRequestCaptor.capture());

    TokenCreateRequest tokenCreateRequest = tokenRequestCaptor.getValue();

    Assertions.assertEquals(kycKey, tokenCreateRequest.kycKey());
    Assertions.assertNull(tokenCreateRequest.metadataKey());
    Assertions.assertEquals(supplierKey, tokenCreateRequest.supplyKey());
    Assertions.assertEquals(tokenId, result);
  }

  @Test
  void testCreateNftWithSupplierAndKycKey() throws HieroException {
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final AccountId accountId = AccountId.fromString("1.2.3");
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final TokenCreateResult tokenCreateResult = Mockito.mock(TokenCreateResult.class);

    final String name = "TOKEN";
    final String symbol = "NFT";
    final PrivateKey supplierKey = PrivateKey.generateECDSA();
    final PrivateKey kycKey = PrivateKey.generateECDSA();

    when(operationalAccount.privateKey()).thenReturn(privateKey);
    when(operationalAccount.accountId()).thenReturn(accountId);
    when(protocolLayerClient.executeTokenCreateTransaction(any(TokenCreateRequest.class)))
        .thenReturn(tokenCreateResult);
    when(tokenCreateResult.tokenId()).thenReturn(tokenId);

    final TokenId result = nftClientImpl.createNftType(name, symbol, supplierKey, null, kycKey);

    verify(protocolLayerClient, times(1))
        .executeTokenCreateTransaction(tokenRequestCaptor.capture());

    TokenCreateRequest tokenCreateRequest = tokenRequestCaptor.getValue();

    Assertions.assertEquals(kycKey, tokenCreateRequest.kycKey());
    Assertions.assertNull(tokenCreateRequest.metadataKey());
    Assertions.assertNull(tokenCreateRequest.feeScheduleKey());
    Assertions.assertEquals(supplierKey, tokenCreateRequest.supplyKey());
    Assertions.assertEquals(tokenId, result);
  }

  @Test
  void testCreateNftWithFeeScheduleKey() throws HieroException {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final TokenCreateResult tokenCreateResult = Mockito.mock(TokenCreateResult.class);

    final String name = "TOKEN";
    final String symbol = "NFT";
    final PrivateKey supplierKey = PrivateKey.generateECDSA();
    final PrivateKey treasuryKey = PrivateKey.generateECDSA();
    final PrivateKey feeScheduleKey = PrivateKey.generateECDSA();
    final AccountId accountId = AccountId.fromString("1.2.3");

    when(protocolLayerClient.executeTokenCreateTransaction(any(TokenCreateRequest.class)))
        .thenReturn(tokenCreateResult);
    when(tokenCreateResult.tokenId()).thenReturn(tokenId);

    final TokenId result =
        nftClientImpl.createNftType(
            name, symbol, accountId, treasuryKey, supplierKey, null, null, feeScheduleKey);

    verify(protocolLayerClient, times(1))
        .executeTokenCreateTransaction(tokenRequestCaptor.capture());

    TokenCreateRequest tokenCreateRequest = tokenRequestCaptor.getValue();

    Assertions.assertEquals(feeScheduleKey, tokenCreateRequest.feeScheduleKey());
    Assertions.assertNull(tokenCreateRequest.kycKey());
    Assertions.assertNull(tokenCreateRequest.metadataKey());
    Assertions.assertEquals(supplierKey, tokenCreateRequest.supplyKey());
    Assertions.assertEquals(accountId, tokenCreateRequest.treasuryAccountId());
    Assertions.assertEquals(tokenId, result);
  }

  @Test
  void testCreateNftWithSupplierAndFeeScheduleKey() throws HieroException {
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final AccountId accountId = AccountId.fromString("1.2.3");
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final TokenCreateResult tokenCreateResult = Mockito.mock(TokenCreateResult.class);

    final String name = "TOKEN";
    final String symbol = "NFT";
    final PrivateKey supplierKey = PrivateKey.generateECDSA();
    final PrivateKey feeScheduleKey = PrivateKey.generateECDSA();

    when(operationalAccount.privateKey()).thenReturn(privateKey);
    when(operationalAccount.accountId()).thenReturn(accountId);
    when(protocolLayerClient.executeTokenCreateTransaction(any(TokenCreateRequest.class)))
        .thenReturn(tokenCreateResult);
    when(tokenCreateResult.tokenId()).thenReturn(tokenId);

    final TokenId result =
        nftClientImpl.createNftType(name, symbol, supplierKey, null, null, feeScheduleKey);

    verify(protocolLayerClient, times(1))
        .executeTokenCreateTransaction(tokenRequestCaptor.capture());

    TokenCreateRequest tokenCreateRequest = tokenRequestCaptor.getValue();

    Assertions.assertEquals(feeScheduleKey, tokenCreateRequest.feeScheduleKey());
    Assertions.assertEquals(accountId, tokenCreateRequest.treasuryAccountId());
    Assertions.assertEquals(privateKey, tokenCreateRequest.treasuryKey());
    Assertions.assertEquals(supplierKey, tokenCreateRequest.supplyKey());
    Assertions.assertEquals(tokenId, result);
  }

  @Test
  void testCreateNftForNullParam() {
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.createNftType((String) null, null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.createNftType(null, null, (PrivateKey) null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.createNftType(null, null, (AccountId) null, (PrivateKey) null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.createNftType(null, null, (AccountId) null, null, (PrivateKey) null));
    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.createNftType(
                null, null, (AccountId) null, null, (PrivateKey) null, (PrivateKey) null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.createNftType(null, null, (PrivateKey) null, (PrivateKey) null));
  }

  @Test
  void testTransferNft() throws HieroException {
    // mock
    final TokenTransferResult tokenTransferResult = Mockito.mock(TokenTransferResult.class);

    // given
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final long serialNumber = 1L;
    final AccountId fromAccount = AccountId.fromString("1.2.3");
    final AccountId toAccount = AccountId.fromString("4.5.6");
    final PrivateKey fromAccountKey = PrivateKey.generateECDSA();

    // when
    when(protocolLayerClient.executeTransferTransaction(any(TokenTransferRequest.class)))
        .thenReturn(tokenTransferResult);
    nftClientImpl.transferNft(tokenId, serialNumber, fromAccount, fromAccountKey, toAccount);

    // then
    verify(protocolLayerClient, times(1)).executeTransferTransaction(tokenTransferCaptor.capture());

    final TokenTransferRequest request = tokenTransferCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(List.of(serialNumber), request.serials());
    Assertions.assertEquals(fromAccount, request.sender());
    Assertions.assertEquals(toAccount, request.receiver());
    Assertions.assertEquals(fromAccountKey, request.senderKey());
  }

  @Test
  void testTransferNfts() throws HieroException {
    // mock
    final TokenTransferResult tokenTransferResult = Mockito.mock(TokenTransferResult.class);

    // given
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final List<Long> serialNumbers = List.of(1L, 2L);
    final AccountId fromAccount = AccountId.fromString("1.2.3");
    final AccountId toAccount = AccountId.fromString("4.5.6");
    final PrivateKey fromAccountKey = PrivateKey.generateECDSA();

    // when
    when(protocolLayerClient.executeTransferTransaction(any(TokenTransferRequest.class)))
        .thenReturn(tokenTransferResult);
    nftClientImpl.transferNfts(tokenId, serialNumbers, fromAccount, fromAccountKey, toAccount);

    // then
    verify(protocolLayerClient, times(1)).executeTransferTransaction(tokenTransferCaptor.capture());

    final TokenTransferRequest request = tokenTransferCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(serialNumbers, request.serials());
    Assertions.assertEquals(fromAccount, request.sender());
    Assertions.assertEquals(toAccount, request.receiver());
    Assertions.assertEquals(fromAccountKey, request.senderKey());
  }

  @Test
  void testTransferNftThrowsExceptionForInvalidTokenId() throws HieroException {
    // given
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId fromAccount = AccountId.fromString("1.2.3");
    final AccountId toAccount = AccountId.fromString("4.5.6");
    final PrivateKey fromAccountKey = PrivateKey.generateECDSA();
    final long serial = 1L;

    // when
    when(protocolLayerClient.executeTransferTransaction(any(TokenTransferRequest.class)))
        .thenThrow(
            new HieroException("Failed to execute transaction of type TokenTransferTransaction"));

    // then
    Assertions.assertThrows(
        HieroException.class,
        () -> nftClientImpl.transferNft(tokenId, serial, fromAccount, fromAccountKey, toAccount));
  }

  @Test
  void testTransferNftThrowsExceptionForInvalidSerial() {
    final String e1Message = "serial must be positive";
    final String e2Message = "either amount or serial must be provided";

    // given
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId fromAccount = AccountId.fromString("1.2.3");
    final AccountId toAccount = AccountId.fromString("4.5.6");
    final PrivateKey fromAccountKey = PrivateKey.generateECDSA();
    final long serial = -1L;

    IllegalArgumentException e1 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () ->
                nftClientImpl.transferNft(tokenId, serial, fromAccount, fromAccountKey, toAccount));
    Assertions.assertEquals(e1Message, e1.getMessage());

    IllegalArgumentException e2 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () ->
                nftClientImpl.transferNfts(
                    tokenId, List.of(), fromAccount, fromAccountKey, toAccount));
    Assertions.assertEquals(e2Message, e2.getMessage());
  }

  @Test
  void testTransferNftNullParams() {
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.transferNft(null, 1L, null, null, null));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.transferNfts(null, null, null, null, null));
  }

  @Test
  void testAirdropNft() throws HieroException {
    final TokenAirdropResult tokenAirdropResult = Mockito.mock(TokenAirdropResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final long serialNumber = 1L;
    final AccountId fromAccount = AccountId.fromString("1.2.3");
    final AccountId toAccount = AccountId.fromString("4.5.6");
    final PrivateKey fromAccountKey = PrivateKey.generateECDSA();

    when(protocolLayerClient.executeTokenAirdropTransaction(any(TokenAirdropRequest.class)))
        .thenReturn(tokenAirdropResult);
    nftClientImpl.airdropNft(tokenId, serialNumber, fromAccount, fromAccountKey, toAccount);

    verify(protocolLayerClient, times(1))
        .executeTokenAirdropTransaction(tokenAirdropCaptor.capture());

    final TokenAirdropRequest request = tokenAirdropCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(Map.of(serialNumber, toAccount), request.serialToReceiver());
    Assertions.assertEquals(fromAccount, request.sender());
    Assertions.assertEquals(fromAccountKey, request.senderKey());
  }

  @Test
  void testAirdropNfts() throws HieroException {
    final TokenAirdropResult tokenAirdropResult = Mockito.mock(TokenAirdropResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final List<Long> serialNumbers = List.of(1L, 2L);
    final AccountId fromAccount = AccountId.fromString("1.2.3");
    final AccountId toAccount = AccountId.fromString("4.5.6");
    final PrivateKey fromAccountKey = PrivateKey.generateECDSA();

    when(protocolLayerClient.executeTokenAirdropTransaction(any(TokenAirdropRequest.class)))
        .thenReturn(tokenAirdropResult);
    nftClientImpl.airdropNfts(tokenId, serialNumbers, fromAccount, fromAccountKey, toAccount);

    verify(protocolLayerClient, times(1))
        .executeTokenAirdropTransaction(tokenAirdropCaptor.capture());

    final TokenAirdropRequest request = tokenAirdropCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(Map.of(1L, toAccount, 2L, toAccount), request.serialToReceiver());
    Assertions.assertEquals(fromAccount, request.sender());
    Assertions.assertEquals(fromAccountKey, request.senderKey());
  }

  @Test
  void testAirdropNftsToMultipleReceivers() throws HieroException {
    final TokenAirdropResult tokenAirdropResult = Mockito.mock(TokenAirdropResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId fromAccount = AccountId.fromString("1.2.3");
    final AccountId toAccount1 = AccountId.fromString("4.5.6");
    final AccountId toAccount2 = AccountId.fromString("7.8.9");
    final PrivateKey fromAccountKey = PrivateKey.generateECDSA();
    final Map<Long, AccountId> serialNumberToAccountId = Map.of(1L, toAccount1, 2L, toAccount2);

    when(protocolLayerClient.executeTokenAirdropTransaction(any(TokenAirdropRequest.class)))
        .thenReturn(tokenAirdropResult);
    nftClientImpl.airdropNfts(tokenId, serialNumberToAccountId, fromAccount, fromAccountKey);

    verify(protocolLayerClient, times(1))
        .executeTokenAirdropTransaction(tokenAirdropCaptor.capture());

    final TokenAirdropRequest request = tokenAirdropCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(serialNumberToAccountId, request.serialToReceiver());
    Assertions.assertEquals(fromAccount, request.sender());
    Assertions.assertEquals(fromAccountKey, request.senderKey());
  }

  @Test
  void testAirdropNftThrowsExceptionForInvalidTokenId() throws HieroException {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId fromAccount = AccountId.fromString("1.2.3");
    final AccountId toAccount = AccountId.fromString("4.5.6");
    final PrivateKey fromAccountKey = PrivateKey.generateECDSA();
    final long serial = 1L;

    when(protocolLayerClient.executeTokenAirdropTransaction(any(TokenAirdropRequest.class)))
        .thenThrow(new HieroException("Failed to execute token airdrop transaction"));

    Assertions.assertThrows(
        HieroException.class,
        () -> nftClientImpl.airdropNft(tokenId, serial, fromAccount, fromAccountKey, toAccount));
  }

  @Test
  void testAirdropNftThrowsExceptionForInvalidSerial() {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId fromAccount = AccountId.fromString("1.2.3");
    final AccountId toAccount = AccountId.fromString("4.5.6");
    final PrivateKey fromAccountKey = PrivateKey.generateECDSA();

    IllegalArgumentException e1 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> nftClientImpl.airdropNft(tokenId, -1L, fromAccount, fromAccountKey, toAccount));
    Assertions.assertEquals("serial must be positive", e1.getMessage());

    IllegalArgumentException e2 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () ->
                nftClientImpl.airdropNfts(
                    tokenId, List.of(), fromAccount, fromAccountKey, toAccount));
    Assertions.assertEquals("serials must not be empty", e2.getMessage());

    IllegalArgumentException e3 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> nftClientImpl.airdropNfts(tokenId, Map.of(), fromAccount, fromAccountKey));
    Assertions.assertEquals("serialToReceiver must not be empty", e3.getMessage());
  }

  @Test
  void testAirdropNftNullParams() {
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.airdropNft(null, 1L, null, null, null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.airdropNfts(null, (List<Long>) null, null, null, null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.airdropNfts(null, (Map<Long, AccountId>) null, null, null));
  }

  @Test
  void testCancelAirdropNft() throws HieroException {
    final TokenCancelAirdropResult tokenCancelAirdropResult =
        Mockito.mock(TokenCancelAirdropResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final long serialNumber = 1L;
    final AccountId fromAccount = AccountId.fromString("1.2.3");
    final AccountId toAccount = AccountId.fromString("4.5.6");
    final PrivateKey fromAccountKey = PrivateKey.generateECDSA();

    when(protocolLayerClient.executeTokenCancelAirdropTransaction(
            any(TokenCancelAirdropRequest.class)))
        .thenReturn(tokenCancelAirdropResult);
    nftClientImpl.cancelAirdropNft(tokenId, serialNumber, fromAccount, fromAccountKey, toAccount);

    verify(protocolLayerClient, times(1))
        .executeTokenCancelAirdropTransaction(tokenCancelAirdropCaptor.capture());

    final TokenCancelAirdropRequest request = tokenCancelAirdropCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(Map.of(serialNumber, toAccount), request.serialToReceiver());
    Assertions.assertEquals(fromAccount, request.sender());
    Assertions.assertEquals(fromAccountKey, request.senderKey());
  }

  @Test
  void testCancelAirdropNfts() throws HieroException {
    final TokenCancelAirdropResult tokenCancelAirdropResult =
        Mockito.mock(TokenCancelAirdropResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final List<Long> serialNumbers = List.of(1L, 2L);
    final AccountId fromAccount = AccountId.fromString("1.2.3");
    final AccountId toAccount = AccountId.fromString("4.5.6");
    final PrivateKey fromAccountKey = PrivateKey.generateECDSA();

    when(protocolLayerClient.executeTokenCancelAirdropTransaction(
            any(TokenCancelAirdropRequest.class)))
        .thenReturn(tokenCancelAirdropResult);
    nftClientImpl.cancelAirdropNfts(tokenId, serialNumbers, fromAccount, fromAccountKey, toAccount);

    verify(protocolLayerClient, times(1))
        .executeTokenCancelAirdropTransaction(tokenCancelAirdropCaptor.capture());

    final TokenCancelAirdropRequest request = tokenCancelAirdropCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(Map.of(1L, toAccount, 2L, toAccount), request.serialToReceiver());
    Assertions.assertEquals(fromAccount, request.sender());
    Assertions.assertEquals(fromAccountKey, request.senderKey());
  }

  @Test
  void testCancelAirdropNftsToMultipleReceivers() throws HieroException {
    final TokenCancelAirdropResult tokenCancelAirdropResult =
        Mockito.mock(TokenCancelAirdropResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId fromAccount = AccountId.fromString("1.2.3");
    final AccountId toAccount1 = AccountId.fromString("4.5.6");
    final AccountId toAccount2 = AccountId.fromString("7.8.9");
    final PrivateKey fromAccountKey = PrivateKey.generateECDSA();
    final Map<Long, AccountId> serialNumberToAccountId = Map.of(1L, toAccount1, 2L, toAccount2);

    when(protocolLayerClient.executeTokenCancelAirdropTransaction(
            any(TokenCancelAirdropRequest.class)))
        .thenReturn(tokenCancelAirdropResult);
    nftClientImpl.cancelAirdropNfts(tokenId, serialNumberToAccountId, fromAccount, fromAccountKey);

    verify(protocolLayerClient, times(1))
        .executeTokenCancelAirdropTransaction(tokenCancelAirdropCaptor.capture());

    final TokenCancelAirdropRequest request = tokenCancelAirdropCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(serialNumberToAccountId, request.serialToReceiver());
    Assertions.assertEquals(fromAccount, request.sender());
    Assertions.assertEquals(fromAccountKey, request.senderKey());
  }

  @Test
  void testCancelAirdropNftThrowsExceptionForInvalidTokenId() throws HieroException {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId fromAccount = AccountId.fromString("1.2.3");
    final AccountId toAccount = AccountId.fromString("4.5.6");
    final PrivateKey fromAccountKey = PrivateKey.generateECDSA();
    final long serial = 1L;

    when(protocolLayerClient.executeTokenCancelAirdropTransaction(
            any(TokenCancelAirdropRequest.class)))
        .thenThrow(new HieroException("Failed to execute token cancel airdrop transaction"));

    Assertions.assertThrows(
        HieroException.class,
        () ->
            nftClientImpl.cancelAirdropNft(
                tokenId, serial, fromAccount, fromAccountKey, toAccount));
  }

  @Test
  void testCancelAirdropNftThrowsExceptionForInvalidSerial() {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId fromAccount = AccountId.fromString("1.2.3");
    final AccountId toAccount = AccountId.fromString("4.5.6");
    final PrivateKey fromAccountKey = PrivateKey.generateECDSA();

    IllegalArgumentException e1 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () ->
                nftClientImpl.cancelAirdropNft(
                    tokenId, -1L, fromAccount, fromAccountKey, toAccount));
    Assertions.assertEquals("serial must be positive", e1.getMessage());

    IllegalArgumentException e2 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () ->
                nftClientImpl.cancelAirdropNfts(
                    tokenId, List.of(), fromAccount, fromAccountKey, toAccount));
    Assertions.assertEquals("serials must not be empty", e2.getMessage());

    IllegalArgumentException e3 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> nftClientImpl.cancelAirdropNfts(tokenId, Map.of(), fromAccount, fromAccountKey));
    Assertions.assertEquals("serialToReceiver must not be empty", e3.getMessage());
  }

  @Test
  void testCancelAirdropNftNullParams() {
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.cancelAirdropNft(null, 1L, null, null, null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.cancelAirdropNfts(null, (List<Long>) null, null, null, null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.cancelAirdropNfts(null, (Map<Long, AccountId>) null, null, null));
  }

  @Test
  void testRejectNft() throws HieroException {
    final TokenRejectResult tokenRejectResult = Mockito.mock(TokenRejectResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final long serialNumber = 1L;
    final AccountId ownerAccount = AccountId.fromString("4.5.6");
    final PrivateKey ownerAccountKey = PrivateKey.generateECDSA();

    when(protocolLayerClient.executeTokenRejectTransaction(any(TokenRejectRequest.class)))
        .thenReturn(tokenRejectResult);
    nftClientImpl.rejectNft(tokenId, serialNumber, ownerAccount, ownerAccountKey);

    verify(protocolLayerClient, times(1))
        .executeTokenRejectTransaction(tokenRejectCaptor.capture());

    final TokenRejectRequest request = tokenRejectCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(List.of(serialNumber), request.serials());
    Assertions.assertEquals(ownerAccount, request.owner());
    Assertions.assertEquals(ownerAccountKey, request.ownerKey());
  }

  @Test
  void testRejectNftWithAccount() throws HieroException {
    final TokenRejectResult tokenRejectResult = Mockito.mock(TokenRejectResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final long serialNumber = 1L;
    final AccountId ownerAccountId = AccountId.fromString("4.5.6");
    final PrivateKey ownerAccountKey = PrivateKey.generateECDSA();
    final Account ownerAccount =
        new Account(ownerAccountId, ownerAccountKey.getPublicKey(), ownerAccountKey);

    when(protocolLayerClient.executeTokenRejectTransaction(any(TokenRejectRequest.class)))
        .thenReturn(tokenRejectResult);
    nftClientImpl.rejectNft(tokenId, serialNumber, ownerAccount);

    verify(protocolLayerClient, times(1))
        .executeTokenRejectTransaction(tokenRejectCaptor.capture());

    final TokenRejectRequest request = tokenRejectCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(List.of(serialNumber), request.serials());
    Assertions.assertEquals(ownerAccountId, request.owner());
    Assertions.assertEquals(ownerAccountKey, request.ownerKey());
  }

  @Test
  void testRejectNfts() throws HieroException {
    final TokenRejectResult tokenRejectResult = Mockito.mock(TokenRejectResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final List<Long> serialNumbers = List.of(1L, 2L);
    final AccountId ownerAccount = AccountId.fromString("4.5.6");
    final PrivateKey ownerAccountKey = PrivateKey.generateECDSA();

    when(protocolLayerClient.executeTokenRejectTransaction(any(TokenRejectRequest.class)))
        .thenReturn(tokenRejectResult);
    nftClientImpl.rejectNfts(tokenId, serialNumbers, ownerAccount, ownerAccountKey);

    verify(protocolLayerClient, times(1))
        .executeTokenRejectTransaction(tokenRejectCaptor.capture());

    final TokenRejectRequest request = tokenRejectCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(serialNumbers, request.serials());
    Assertions.assertEquals(ownerAccount, request.owner());
    Assertions.assertEquals(ownerAccountKey, request.ownerKey());
  }

  @Test
  void testRejectNftThrowsExceptionForInvalidTokenId() throws HieroException {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId ownerAccount = AccountId.fromString("4.5.6");
    final PrivateKey ownerAccountKey = PrivateKey.generateECDSA();

    when(protocolLayerClient.executeTokenRejectTransaction(any(TokenRejectRequest.class)))
        .thenThrow(new HieroException("Failed to execute token reject transaction"));

    Assertions.assertThrows(
        HieroException.class,
        () -> nftClientImpl.rejectNft(tokenId, 1L, ownerAccount, ownerAccountKey));
  }

  @Test
  void testRejectNftThrowsExceptionForInvalidSerial() {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId ownerAccount = AccountId.fromString("4.5.6");
    final PrivateKey ownerAccountKey = PrivateKey.generateECDSA();

    IllegalArgumentException e1 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> nftClientImpl.rejectNft(tokenId, -1L, ownerAccount, ownerAccountKey));
    Assertions.assertEquals("serial must be positive", e1.getMessage());

    IllegalArgumentException e2 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> nftClientImpl.rejectNfts(tokenId, List.of(), ownerAccount, ownerAccountKey));
    Assertions.assertEquals("serials must not be empty", e2.getMessage());

    IllegalArgumentException e3 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () ->
                nftClientImpl.rejectNfts(tokenId, List.of(1L, 1L), ownerAccount, ownerAccountKey));
    Assertions.assertEquals("serials must not contain duplicates", e3.getMessage());
  }

  @Test
  void testRejectNftNullParams() {
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.rejectNft(null, 1L, (AccountId) null, null));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.rejectNft(null, 1L, (Account) null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.rejectNfts(null, null, (AccountId) null, null));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.rejectNfts(null, null, (Account) null));
  }

  @Test
  void testTransferApprovedNft() throws HieroException {
    final NftApprovedTransferResult result = Mockito.mock(NftApprovedTransferResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final long serialNumber = 1L;
    final AccountId ownerAccountId = AccountId.fromString("0.0.1001");
    final AccountId spenderAccountId = AccountId.fromString("0.0.1002");
    final PrivateKey spenderAccountKey = PrivateKey.generateECDSA();
    final AccountId toAccountId = AccountId.fromString("0.0.1003");

    when(protocolLayerClient.executeNftApprovedTransferTransaction(
            any(NftApprovedTransferRequest.class)))
        .thenReturn(result);
    nftClientImpl.transferApprovedNft(
        tokenId, serialNumber, ownerAccountId, spenderAccountId, spenderAccountKey, toAccountId);

    verify(protocolLayerClient, times(1))
        .executeNftApprovedTransferTransaction(nftApprovedTransferCaptor.capture());

    final NftApprovedTransferRequest request = nftApprovedTransferCaptor.getValue();
    Assertions.assertEquals(
        Map.of(tokenId, Map.of(serialNumber, toAccountId)), request.nftTransfers());
    Assertions.assertEquals(ownerAccountId, request.owner());
    Assertions.assertEquals(spenderAccountId, request.spender());
    Assertions.assertEquals(spenderAccountKey, request.spenderKey());
  }

  @Test
  void testTransferApprovedNftWithAccount() throws HieroException {
    final NftApprovedTransferResult result = Mockito.mock(NftApprovedTransferResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final long serialNumber = 1L;
    final AccountId ownerAccountId = AccountId.fromString("0.0.1001");
    final AccountId spenderAccountId = AccountId.fromString("0.0.1002");
    final PrivateKey spenderAccountKey = PrivateKey.generateECDSA();
    final Account spenderAccount =
        new Account(spenderAccountId, spenderAccountKey.getPublicKey(), spenderAccountKey);
    final AccountId toAccountId = AccountId.fromString("0.0.1003");

    when(protocolLayerClient.executeNftApprovedTransferTransaction(
            any(NftApprovedTransferRequest.class)))
        .thenReturn(result);
    nftClientImpl.transferApprovedNft(
        tokenId, serialNumber, ownerAccountId, spenderAccount, toAccountId);

    verify(protocolLayerClient, times(1))
        .executeNftApprovedTransferTransaction(nftApprovedTransferCaptor.capture());

    final NftApprovedTransferRequest request = nftApprovedTransferCaptor.getValue();
    Assertions.assertEquals(
        Map.of(tokenId, Map.of(serialNumber, toAccountId)), request.nftTransfers());
    Assertions.assertEquals(ownerAccountId, request.owner());
    Assertions.assertEquals(spenderAccountId, request.spender());
    Assertions.assertEquals(spenderAccountKey, request.spenderKey());
  }

  @Test
  void testTransferApprovedNfts() throws HieroException {
    final NftApprovedTransferResult result = Mockito.mock(NftApprovedTransferResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final List<Long> serialNumbers = List.of(1L, 2L);
    final AccountId ownerAccountId = AccountId.fromString("0.0.1001");
    final AccountId spenderAccountId = AccountId.fromString("0.0.1002");
    final PrivateKey spenderAccountKey = PrivateKey.generateECDSA();
    final AccountId toAccountId = AccountId.fromString("0.0.1003");

    when(protocolLayerClient.executeNftApprovedTransferTransaction(
            any(NftApprovedTransferRequest.class)))
        .thenReturn(result);
    nftClientImpl.transferApprovedNfts(
        tokenId, serialNumbers, ownerAccountId, spenderAccountId, spenderAccountKey, toAccountId);

    verify(protocolLayerClient, times(1))
        .executeNftApprovedTransferTransaction(nftApprovedTransferCaptor.capture());

    final NftApprovedTransferRequest request = nftApprovedTransferCaptor.getValue();
    Assertions.assertEquals(
        Map.of(tokenId, Map.of(1L, toAccountId, 2L, toAccountId)), request.nftTransfers());
    Assertions.assertEquals(ownerAccountId, request.owner());
    Assertions.assertEquals(spenderAccountId, request.spender());
    Assertions.assertEquals(spenderAccountKey, request.spenderKey());
  }

  @Test
  void testTransferApprovedNftsWithAccount() throws HieroException {
    final NftApprovedTransferResult result = Mockito.mock(NftApprovedTransferResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final List<Long> serialNumbers = List.of(1L, 2L);
    final AccountId ownerAccountId = AccountId.fromString("0.0.1001");
    final AccountId spenderAccountId = AccountId.fromString("0.0.1002");
    final PrivateKey spenderAccountKey = PrivateKey.generateECDSA();
    final Account spenderAccount =
        new Account(spenderAccountId, spenderAccountKey.getPublicKey(), spenderAccountKey);
    final AccountId toAccountId = AccountId.fromString("0.0.1003");

    when(protocolLayerClient.executeNftApprovedTransferTransaction(
            any(NftApprovedTransferRequest.class)))
        .thenReturn(result);
    nftClientImpl.transferApprovedNfts(
        tokenId, serialNumbers, ownerAccountId, spenderAccount, toAccountId);

    verify(protocolLayerClient, times(1))
        .executeNftApprovedTransferTransaction(nftApprovedTransferCaptor.capture());

    final NftApprovedTransferRequest request = nftApprovedTransferCaptor.getValue();
    Assertions.assertEquals(
        Map.of(tokenId, Map.of(1L, toAccountId, 2L, toAccountId)), request.nftTransfers());
    Assertions.assertEquals(spenderAccountId, request.spender());
    Assertions.assertEquals(spenderAccountKey, request.spenderKey());
  }

  @Test
  void testTransferApprovedNftsWithMultipleNftTypes() throws HieroException {
    final NftApprovedTransferResult result = Mockito.mock(NftApprovedTransferResult.class);

    final TokenId tokenId1 = TokenId.fromString("1.2.3");
    final TokenId tokenId2 = TokenId.fromString("1.2.4");
    final AccountId ownerAccountId = AccountId.fromString("0.0.1001");
    final AccountId spenderAccountId = AccountId.fromString("0.0.1002");
    final PrivateKey spenderAccountKey = PrivateKey.generateECDSA();
    final AccountId toAccountId1 = AccountId.fromString("0.0.1003");
    final AccountId toAccountId2 = AccountId.fromString("0.0.1004");
    final Map<TokenId, Map<Long, AccountId>> nftTransfers =
        Map.of(
            tokenId1,
            Map.of(1L, toAccountId1, 2L, toAccountId2),
            tokenId2,
            Map.of(1L, toAccountId2));

    when(protocolLayerClient.executeNftApprovedTransferTransaction(
            any(NftApprovedTransferRequest.class)))
        .thenReturn(result);
    nftClientImpl.transferApprovedNfts(
        nftTransfers, ownerAccountId, spenderAccountId, spenderAccountKey);

    verify(protocolLayerClient, times(1))
        .executeNftApprovedTransferTransaction(nftApprovedTransferCaptor.capture());

    final NftApprovedTransferRequest request = nftApprovedTransferCaptor.getValue();
    Assertions.assertEquals(nftTransfers, request.nftTransfers());
    Assertions.assertEquals(ownerAccountId, request.owner());
    Assertions.assertEquals(spenderAccountId, request.spender());
    Assertions.assertEquals(spenderAccountKey, request.spenderKey());
  }

  @Test
  void testTransferApprovedNftsWithMultipleNftTypesAndAccount() throws HieroException {
    final NftApprovedTransferResult result = Mockito.mock(NftApprovedTransferResult.class);

    final TokenId tokenId1 = TokenId.fromString("1.2.3");
    final TokenId tokenId2 = TokenId.fromString("1.2.4");
    final AccountId ownerAccountId = AccountId.fromString("0.0.1001");
    final AccountId spenderAccountId = AccountId.fromString("0.0.1002");
    final PrivateKey spenderAccountKey = PrivateKey.generateECDSA();
    final Account spenderAccount =
        new Account(spenderAccountId, spenderAccountKey.getPublicKey(), spenderAccountKey);
    final AccountId toAccountId = AccountId.fromString("0.0.1003");
    final Map<TokenId, Map<Long, AccountId>> nftTransfers =
        Map.of(tokenId1, Map.of(1L, toAccountId), tokenId2, Map.of(1L, toAccountId));

    when(protocolLayerClient.executeNftApprovedTransferTransaction(
            any(NftApprovedTransferRequest.class)))
        .thenReturn(result);
    nftClientImpl.transferApprovedNfts(nftTransfers, ownerAccountId, spenderAccount);

    verify(protocolLayerClient, times(1))
        .executeNftApprovedTransferTransaction(nftApprovedTransferCaptor.capture());

    final NftApprovedTransferRequest request = nftApprovedTransferCaptor.getValue();
    Assertions.assertEquals(nftTransfers, request.nftTransfers());
    Assertions.assertEquals(spenderAccountId, request.spender());
    Assertions.assertEquals(spenderAccountKey, request.spenderKey());
  }

  @Test
  void testTransferApprovedNftsThrowsExceptionForTooManyNfts() {
    final TokenId tokenId1 = TokenId.fromString("1.2.3");
    final TokenId tokenId2 = TokenId.fromString("1.2.4");
    final AccountId ownerAccountId = AccountId.fromString("0.0.1001");
    final AccountId spenderAccountId = AccountId.fromString("0.0.1002");
    final PrivateKey spenderAccountKey = PrivateKey.generateECDSA();
    final AccountId toAccountId = AccountId.fromString("0.0.1003");
    final Map<Long, AccountId> sixTransfers = new HashMap<>();
    LongStream.rangeClosed(1, 6).forEach(serial -> sixTransfers.put(serial, toAccountId));

    final IllegalArgumentException e1 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () ->
                nftClientImpl.transferApprovedNfts(
                    tokenId1,
                    LongStream.rangeClosed(1, 11).boxed().toList(),
                    ownerAccountId,
                    spenderAccountId,
                    spenderAccountKey,
                    toAccountId));
    Assertions.assertEquals("must not contain more than 10 NFT transfers", e1.getMessage());

    final IllegalArgumentException e2 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () ->
                nftClientImpl.transferApprovedNfts(
                    Map.of(tokenId1, sixTransfers, tokenId2, sixTransfers),
                    ownerAccountId,
                    spenderAccountId,
                    spenderAccountKey));
    Assertions.assertEquals("must not contain more than 10 NFT transfers", e2.getMessage());
  }

  @Test
  void testTransferApprovedNftThrowsExceptionWhenProtocolLayerFails() throws HieroException {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId ownerAccountId = AccountId.fromString("0.0.1001");
    final AccountId spenderAccountId = AccountId.fromString("0.0.1002");
    final PrivateKey spenderAccountKey = PrivateKey.generateECDSA();
    final AccountId toAccountId = AccountId.fromString("0.0.1003");

    when(protocolLayerClient.executeNftApprovedTransferTransaction(
            any(NftApprovedTransferRequest.class)))
        .thenThrow(new HieroException("Failed to execute approved NFT transfer transaction"));

    Assertions.assertThrows(
        HieroException.class,
        () ->
            nftClientImpl.transferApprovedNft(
                tokenId, 1L, ownerAccountId, spenderAccountId, spenderAccountKey, toAccountId));
  }

  @Test
  void testTransferApprovedNftThrowsExceptionForInvalidSerial() {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId ownerAccountId = AccountId.fromString("0.0.1001");
    final AccountId spenderAccountId = AccountId.fromString("0.0.1002");
    final PrivateKey spenderAccountKey = PrivateKey.generateECDSA();
    final AccountId toAccountId = AccountId.fromString("0.0.1003");

    IllegalArgumentException e1 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () ->
                nftClientImpl.transferApprovedNft(
                    tokenId,
                    -1L,
                    ownerAccountId,
                    spenderAccountId,
                    spenderAccountKey,
                    toAccountId));
    Assertions.assertEquals("serial must be positive", e1.getMessage());

    IllegalArgumentException e2 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () ->
                nftClientImpl.transferApprovedNfts(
                    tokenId,
                    List.of(),
                    ownerAccountId,
                    spenderAccountId,
                    spenderAccountKey,
                    toAccountId));
    Assertions.assertEquals("serials must not be empty", e2.getMessage());

    IllegalArgumentException e3 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () ->
                nftClientImpl.transferApprovedNfts(
                    tokenId,
                    List.of(1L, 1L),
                    ownerAccountId,
                    spenderAccountId,
                    spenderAccountKey,
                    toAccountId));
    Assertions.assertEquals("serials must not contain duplicates", e3.getMessage());
  }

  @Test
  void testTransferApprovedNftNullParams() {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId ownerAccountId = AccountId.fromString("0.0.1001");
    final AccountId spenderAccountId = AccountId.fromString("0.0.1002");
    final PrivateKey spenderAccountKey = PrivateKey.generateECDSA();
    final AccountId toAccountId = AccountId.fromString("0.0.1003");

    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.transferApprovedNft(
                null, 1L, ownerAccountId, spenderAccountId, spenderAccountKey, toAccountId));
    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.transferApprovedNft(
                tokenId, 1L, null, spenderAccountId, spenderAccountKey, toAccountId));
    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.transferApprovedNft(
                tokenId, 1L, ownerAccountId, (AccountId) null, spenderAccountKey, toAccountId));
    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.transferApprovedNft(
                tokenId, 1L, ownerAccountId, spenderAccountId, null, toAccountId));
    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.transferApprovedNft(
                tokenId, 1L, ownerAccountId, spenderAccountId, spenderAccountKey, null));
    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.transferApprovedNft(
                tokenId, 1L, ownerAccountId, (Account) null, toAccountId));
    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.transferApprovedNfts(
                tokenId, null, ownerAccountId, spenderAccountId, spenderAccountKey, toAccountId));
    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.transferApprovedNfts(
                tokenId, List.of(1L), ownerAccountId, (Account) null, toAccountId));
    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.transferApprovedNfts(
                null, ownerAccountId, spenderAccountId, spenderAccountKey));
    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.transferApprovedNfts(
                Map.of(tokenId, Map.of(1L, toAccountId)), ownerAccountId, (Account) null));
  }

  @Test
  void testBurnNft() throws HieroException {
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final TokenBurnResult tokenBurnRequest = Mockito.mock(TokenBurnResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final long serials = 1L;
    final long totalSupply = 0L;

    when(operationalAccount.privateKey()).thenReturn(privateKey);
    when(tokenBurnRequest.totalSupply()).thenReturn(totalSupply);
    when(protocolLayerClient.executeBurnTokenTransaction(any(TokenBurnRequest.class)))
        .thenReturn(tokenBurnRequest);

    final long result = nftClientImpl.burnNft(tokenId, serials);

    verify(operationalAccount, times(1)).privateKey();
    verify(protocolLayerClient, times(1)).executeBurnTokenTransaction(tokenBurnCaptor.capture());

    final TokenBurnRequest request = tokenBurnCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(Set.of(serials), request.serials());
    Assertions.assertEquals(privateKey, request.supplyKey());
    Assertions.assertEquals(totalSupply, result);
  }

  @Test
  void testBurnNftWithSupplyKey() throws HieroException {
    final TokenBurnResult tokenBurnRequest = Mockito.mock(TokenBurnResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final long serials = 1L;
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final long totalSupply = 0L;

    when(tokenBurnRequest.totalSupply()).thenReturn(totalSupply);
    when(protocolLayerClient.executeBurnTokenTransaction(any(TokenBurnRequest.class)))
        .thenReturn(tokenBurnRequest);

    final long result = nftClientImpl.burnNft(tokenId, serials, privateKey);

    verify(protocolLayerClient, times(1)).executeBurnTokenTransaction(tokenBurnCaptor.capture());

    final TokenBurnRequest request = tokenBurnCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(Set.of(serials), request.serials());
    Assertions.assertEquals(privateKey, request.supplyKey());
    Assertions.assertEquals(totalSupply, result);
  }

  @Test
  void testBurnNfts() throws HieroException {
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final TokenBurnResult tokenBurnRequest = Mockito.mock(TokenBurnResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final Set<Long> serials = Set.of(1L);
    final long totalSupply = 0L;

    when(operationalAccount.privateKey()).thenReturn(privateKey);
    when(tokenBurnRequest.totalSupply()).thenReturn(totalSupply);
    when(protocolLayerClient.executeBurnTokenTransaction(any(TokenBurnRequest.class)))
        .thenReturn(tokenBurnRequest);

    final long result = nftClientImpl.burnNfts(tokenId, serials);

    verify(operationalAccount, times(1)).privateKey();
    verify(protocolLayerClient, times(1)).executeBurnTokenTransaction(tokenBurnCaptor.capture());

    final TokenBurnRequest request = tokenBurnCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(serials, request.serials());
    Assertions.assertEquals(privateKey, request.supplyKey());
    Assertions.assertEquals(totalSupply, result);
  }

  @Test
  void testBurnNftsWithSupplyKey() throws HieroException {
    final TokenBurnResult tokenBurnRequest = Mockito.mock(TokenBurnResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final Set<Long> serials = Set.of(1L);
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final long totalSupply = 0L;

    when(tokenBurnRequest.totalSupply()).thenReturn(totalSupply);
    when(protocolLayerClient.executeBurnTokenTransaction(any(TokenBurnRequest.class)))
        .thenReturn(tokenBurnRequest);

    final long result = nftClientImpl.burnNfts(tokenId, serials, privateKey);

    verify(protocolLayerClient, times(1)).executeBurnTokenTransaction(tokenBurnCaptor.capture());

    final TokenBurnRequest request = tokenBurnCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(serials, request.serials());
    Assertions.assertEquals(privateKey, request.supplyKey());
    Assertions.assertEquals(totalSupply, result);
  }

  @Test
  void testBurnNftThrowsExceptionForInvalidTokenId() throws HieroException {
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final long serials = 1L;

    when(operationalAccount.privateKey()).thenReturn(privateKey);
    when(protocolLayerClient.executeBurnTokenTransaction(any(TokenBurnRequest.class)))
        .thenThrow(
            new HieroException("Failed to execute transaction of type TokenBurnTransaction"));

    Assertions.assertThrows(HieroException.class, () -> nftClientImpl.burnNft(tokenId, serials));
    Assertions.assertThrows(
        HieroException.class, () -> nftClientImpl.burnNft(tokenId, serials, privateKey));
    Assertions.assertThrows(
        HieroException.class, () -> nftClientImpl.burnNfts(tokenId, Set.of(serials)));
    Assertions.assertThrows(
        HieroException.class, () -> nftClientImpl.burnNfts(tokenId, Set.of(serials), privateKey));
  }

  @Test
  void testBurnNftNullParam() {
    Assertions.assertThrows(NullPointerException.class, () -> nftClientImpl.burnNft(null, 0));

    Assertions.assertThrows(NullPointerException.class, () -> nftClientImpl.burnNft(null, 0, null));

    Assertions.assertThrows(NullPointerException.class, () -> nftClientImpl.burnNfts(null, null));

    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.burnNfts(null, null, null));
  }

  @Test
  void testWipeNft() throws HieroException {
    final TokenWipeResult tokenWipeResult = Mockito.mock(TokenWipeResult.class);
    final PrivateKey wipeKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("0.0.100");
    final long serial = 1L;
    final long totalSupply = 0L;

    when(operationalAccount.privateKey()).thenReturn(wipeKey);
    when(tokenWipeResult.totalSupply()).thenReturn(totalSupply);
    when(protocolLayerClient.executeWipeTokenTransaction(any(TokenWipeRequest.class)))
        .thenReturn(tokenWipeResult);

    final long result = nftClientImpl.wipeNft(tokenId, serial, accountId);

    verify(protocolLayerClient, times(1)).executeWipeTokenTransaction(tokenWipeCaptor.capture());
    final TokenWipeRequest request = tokenWipeCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(accountId, request.accountId());
    Assertions.assertEquals(Set.of(serial), request.serials());
    Assertions.assertEquals(wipeKey, request.wipeKey());
    Assertions.assertEquals(totalSupply, result);
  }

  @Test
  void testWipeNftWithCustomWipeKey() throws HieroException {
    final TokenWipeResult tokenWipeResult = Mockito.mock(TokenWipeResult.class);
    final PrivateKey wipeKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("0.0.100");
    final Set<Long> serials = Set.of(1L, 2L);
    final long totalSupply = 0L;

    when(tokenWipeResult.totalSupply()).thenReturn(totalSupply);
    when(protocolLayerClient.executeWipeTokenTransaction(any(TokenWipeRequest.class)))
        .thenReturn(tokenWipeResult);

    final long result = nftClientImpl.wipeNfts(tokenId, serials, accountId, wipeKey);

    verify(protocolLayerClient, times(1)).executeWipeTokenTransaction(tokenWipeCaptor.capture());
    final TokenWipeRequest request = tokenWipeCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(accountId, request.accountId());
    Assertions.assertEquals(serials, request.serials());
    Assertions.assertEquals(wipeKey, request.wipeKey());
    Assertions.assertEquals(totalSupply, result);
  }

  @Test
  void testWipeNftNullParam() {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.wipeNfts(null, Set.of(1L), null));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.wipeNfts(tokenId, null, null));
    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.wipeNfts(
                tokenId, Set.of(1L), (AccountId) null, PrivateKey.generateECDSA()));
    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.wipeNfts(
                tokenId, Set.of(1L), AccountId.fromString("0.0.1"), (PrivateKey) null));
  }

  @Test
  void testCreateNftWithPauseKey() throws HieroException {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final TokenCreateResult tokenCreateResult = Mockito.mock(TokenCreateResult.class);
    final String name = "TOKEN";
    final String symbol = "NFT";
    final PrivateKey supplierKey = PrivateKey.generateECDSA();
    final PrivateKey treasuryKey = PrivateKey.generateECDSA();
    final PrivateKey pauseKey = PrivateKey.generateECDSA();
    final AccountId accountId = AccountId.fromString("1.2.3");
    when(protocolLayerClient.executeTokenCreateTransaction(any(TokenCreateRequest.class)))
        .thenReturn(tokenCreateResult);
    when(tokenCreateResult.tokenId()).thenReturn(tokenId);
    final TokenId result =
        nftClientImpl.createNftType(
            name, symbol, accountId, treasuryKey, supplierKey, null, null, null, pauseKey);
    verify(protocolLayerClient, times(1))
        .executeTokenCreateTransaction(tokenRequestCaptor.capture());
    TokenCreateRequest tokenCreateRequest = tokenRequestCaptor.getValue();
    Assertions.assertEquals(pauseKey, tokenCreateRequest.pauseKey());
    Assertions.assertNull(tokenCreateRequest.feeScheduleKey());
    Assertions.assertNull(tokenCreateRequest.kycKey());
    Assertions.assertNull(tokenCreateRequest.metadataKey());
    Assertions.assertEquals(supplierKey, tokenCreateRequest.supplyKey());
    Assertions.assertEquals(accountId, tokenCreateRequest.treasuryAccountId());
    Assertions.assertEquals(tokenId, result);
  }

  @Test
  void testCreateNftWithSupplierAndPauseKey() throws HieroException {
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final AccountId accountId = AccountId.fromString("1.2.3");
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final TokenCreateResult tokenCreateResult = Mockito.mock(TokenCreateResult.class);
    final String name = "TOKEN";
    final String symbol = "NFT";
    final PrivateKey supplierKey = PrivateKey.generateECDSA();
    final PrivateKey pauseKey = PrivateKey.generateECDSA();
    when(operationalAccount.privateKey()).thenReturn(privateKey);
    when(operationalAccount.accountId()).thenReturn(accountId);
    when(protocolLayerClient.executeTokenCreateTransaction(any(TokenCreateRequest.class)))
        .thenReturn(tokenCreateResult);
    when(tokenCreateResult.tokenId()).thenReturn(tokenId);
    final TokenId result =
        nftClientImpl.createNftType(name, symbol, supplierKey, null, null, null, pauseKey);
    verify(protocolLayerClient, times(1))
        .executeTokenCreateTransaction(tokenRequestCaptor.capture());
    TokenCreateRequest tokenCreateRequest = tokenRequestCaptor.getValue();
    Assertions.assertEquals(pauseKey, tokenCreateRequest.pauseKey());
    Assertions.assertEquals(accountId, tokenCreateRequest.treasuryAccountId());
    Assertions.assertEquals(privateKey, tokenCreateRequest.treasuryKey());
    Assertions.assertEquals(supplierKey, tokenCreateRequest.supplyKey());
    Assertions.assertEquals(tokenId, result);
  }

  @Test
  void testPauseNft() throws HieroException {
    final TokenPauseResult result = Mockito.mock(TokenPauseResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final PrivateKey pauseKey = PrivateKey.generateECDSA();

    final ArgumentCaptor<TokenPauseRequest> pauseRequestCaptor =
        ArgumentCaptor.forClass(TokenPauseRequest.class);

    when(operationalAccount.privateKey()).thenReturn(pauseKey);

    when(protocolLayerClient.executeTokenPauseTransaction(any(TokenPauseRequest.class)))
        .thenReturn(result);

    nftClientImpl.pauseNft(tokenId);

    verify(protocolLayerClient).executeTokenPauseTransaction(pauseRequestCaptor.capture());

    final TokenPauseRequest request = pauseRequestCaptor.getValue();

    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(pauseKey, request.pauseKey());
  }

  @Test
  void testUnpauseNft() throws HieroException {
    final TokenUnpauseResult result = Mockito.mock(TokenUnpauseResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final PrivateKey pauseKey = PrivateKey.generateECDSA();

    final ArgumentCaptor<TokenUnpauseRequest> unpauseRequestCaptor =
        ArgumentCaptor.forClass(TokenUnpauseRequest.class);

    when(operationalAccount.privateKey()).thenReturn(pauseKey);

    when(protocolLayerClient.executeTokenUnpauseTransaction(any(TokenUnpauseRequest.class)))
        .thenReturn(result);

    nftClientImpl.unpauseNft(tokenId);

    verify(protocolLayerClient).executeTokenUnpauseTransaction(unpauseRequestCaptor.capture());

    final TokenUnpauseRequest request = unpauseRequestCaptor.getValue();

    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(pauseKey, request.pauseKey());
  }

  @Test
  void testAssociateNft() throws HieroException {
    final TokenAssociateResult tokenAssociateResult = Mockito.mock(TokenAssociateResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("1.2.3");
    final PrivateKey accountKey = PrivateKey.generateECDSA();

    when(protocolLayerClient.executeTokenAssociateTransaction(any(TokenAssociateRequest.class)))
        .thenReturn(tokenAssociateResult);

    nftClientImpl.associateNft(tokenId, accountId, accountKey);

    verify(protocolLayerClient, times(1))
        .executeTokenAssociateTransaction(tokenAssociateCaptor.capture());

    final TokenAssociateRequest request = tokenAssociateCaptor.getValue();
    Assertions.assertEquals(List.of(tokenId), request.tokenIds());
    Assertions.assertEquals(accountId, request.accountId());
    Assertions.assertEquals(accountKey, request.accountPrivateKey());
  }

  @Test
  void testAssociateNftWithAccount() throws HieroException {
    final TokenAssociateResult tokenAssociateResult = Mockito.mock(TokenAssociateResult.class);
    final AccountId accountId = AccountId.fromString("1.2.3");
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final PublicKey publicKey = privateKey.getPublicKey();

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final Account account = new Account(accountId, publicKey, privateKey);

    when(protocolLayerClient.executeTokenAssociateTransaction(any(TokenAssociateRequest.class)))
        .thenReturn(tokenAssociateResult);

    nftClientImpl.associateNft(tokenId, account);

    verify(protocolLayerClient, times(1))
        .executeTokenAssociateTransaction(tokenAssociateCaptor.capture());

    final TokenAssociateRequest request = tokenAssociateCaptor.getValue();
    Assertions.assertEquals(List.of(tokenId), request.tokenIds());
    Assertions.assertEquals(accountId, request.accountId());
    Assertions.assertEquals(privateKey, request.accountPrivateKey());
  }

  @Test
  void testAssociateNftThrowsExceptionForInvalidId() throws HieroException {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("1.2.3");
    final PrivateKey accountKey = PrivateKey.generateECDSA();
    final Account account = new Account(accountId, accountKey.getPublicKey(), accountKey);

    when(protocolLayerClient.executeTokenAssociateTransaction(any(TokenAssociateRequest.class)))
        .thenThrow(
            new HieroException("Failed to execute transaction of type TokenAssociateTransaction"));

    Assertions.assertThrows(
        HieroException.class, () -> nftClientImpl.associateNft(tokenId, accountId, accountKey));
    Assertions.assertThrows(
        HieroException.class, () -> nftClientImpl.associateNft(tokenId, account));
  }

  @Test
  void testAssociateNftNullParam() {
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.associateNft((TokenId) null, (AccountId) null, (PrivateKey) null));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.associateNft((TokenId) null, null));
  }

  @Test
  void testAssociateNftWithMultipleToken() throws HieroException {
    final TokenAssociateResult tokenAssociateResult = Mockito.mock(TokenAssociateResult.class);

    final TokenId tokenId1 = TokenId.fromString("1.2.3");
    final TokenId tokenId2 = TokenId.fromString("1.2.4");

    final AccountId accountId = AccountId.fromString("1.2.3");
    final PrivateKey accountKey = PrivateKey.generateECDSA();

    when(protocolLayerClient.executeTokenAssociateTransaction(any(TokenAssociateRequest.class)))
        .thenReturn(tokenAssociateResult);

    nftClientImpl.associateNft(List.of(tokenId1, tokenId2), accountId, accountKey);

    verify(protocolLayerClient, times(1))
        .executeTokenAssociateTransaction(tokenAssociateCaptor.capture());

    final TokenAssociateRequest request = tokenAssociateCaptor.getValue();
    Assertions.assertEquals(List.of(tokenId1, tokenId2), request.tokenIds());
    Assertions.assertEquals(accountId, request.accountId());
    Assertions.assertEquals(accountKey, request.accountPrivateKey());
  }

  @Test
  void testAssociateNftWithMultipleTokenThrowExceptionIfListEmpty() {
    final AccountId accountId = AccountId.fromString("1.2.3");
    final PrivateKey accountKey = PrivateKey.generateECDSA();

    IllegalArgumentException e =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> nftClientImpl.associateNft(List.of(), accountId, accountKey));
    Assertions.assertEquals("tokenIds must not be empty", e.getMessage());
  }

  @Test
  void testDissociateNft() throws HieroException {
    final TokenDissociateResult tokenDissociateResult = Mockito.mock(TokenDissociateResult.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("1.2.3");
    final PrivateKey accountKey = PrivateKey.generateECDSA();

    when(protocolLayerClient.executeTokenDissociateTransaction(any(TokenDissociateRequest.class)))
        .thenReturn(tokenDissociateResult);

    nftClientImpl.dissociateNft(tokenId, accountId, accountKey);

    verify(protocolLayerClient, times(1))
        .executeTokenDissociateTransaction(tokenDissociateCaptor.capture());

    final TokenDissociateRequest request = tokenDissociateCaptor.getValue();
    Assertions.assertEquals(List.of(tokenId), request.tokenIds());
    Assertions.assertEquals(accountId, request.accountId());
    Assertions.assertEquals(accountKey, request.accountKey());
  }

  @Test
  void testDissociateNftThrowsExceptionForInvalidId() throws HieroException {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("1.2.3");
    final PrivateKey accountKey = PrivateKey.generateECDSA();
    final Account account = new Account(accountId, accountKey.getPublicKey(), accountKey);

    when(protocolLayerClient.executeTokenDissociateTransaction(any(TokenDissociateRequest.class)))
        .thenThrow(
            new HieroException("Failed to execute transaction of type TokenDissociateTransaction"));

    Assertions.assertThrows(
        HieroException.class, () -> nftClientImpl.dissociateNft(tokenId, accountId, accountKey));
    Assertions.assertThrows(
        HieroException.class, () -> nftClientImpl.dissociateNft(tokenId, account));
  }

  @Test
  void testDissociateNftNullParam() {
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.dissociateNft((TokenId) null, null, null));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.dissociateNft((TokenId) null, null));
  }

  @Test
  void testDissociateNftWithMultipleToken() throws HieroException {
    final TokenDissociateResult tokenDissociateResult = Mockito.mock(TokenDissociateResult.class);

    final TokenId tokenId1 = TokenId.fromString("1.2.3");
    final TokenId tokenId2 = TokenId.fromString("1.2.4");

    final AccountId accountId = AccountId.fromString("1.2.3");
    final PrivateKey accountKey = PrivateKey.generateECDSA();

    when(protocolLayerClient.executeTokenDissociateTransaction(any(TokenDissociateRequest.class)))
        .thenReturn(tokenDissociateResult);

    nftClientImpl.dissociateNft(List.of(tokenId1, tokenId2), accountId, accountKey);

    verify(protocolLayerClient, times(1))
        .executeTokenDissociateTransaction(tokenDissociateCaptor.capture());

    final TokenDissociateRequest request = tokenDissociateCaptor.getValue();
    Assertions.assertEquals(List.of(tokenId1, tokenId2), request.tokenIds());
    Assertions.assertEquals(accountId, request.accountId());
    Assertions.assertEquals(accountKey, request.accountKey());
  }

  @Test
  void testDissociateNftWithMultipleTokenThrowExceptionIfListEmpty() {
    final AccountId accountId = AccountId.fromString("1.2.3");
    final PrivateKey accountKey = PrivateKey.generateECDSA();

    IllegalArgumentException e =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> nftClientImpl.dissociateNft(List.of(), accountId, accountKey));
    Assertions.assertEquals("tokenIds must not be empty", e.getMessage());
  }

  @Test
  void testFreezeNft() throws HieroException {
    final TokenFreezeResult tokenFreezeResult = Mockito.mock(TokenFreezeResult.class);
    final PrivateKey freezeKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("0.0.100");

    when(operationalAccount.privateKey()).thenReturn(freezeKey);
    when(protocolLayerClient.executeTokenFreezeTransaction(any(TokenFreezeRequest.class)))
        .thenReturn(tokenFreezeResult);

    nftClientImpl.freezeNft(tokenId, accountId);

    verify(protocolLayerClient, times(1))
        .executeTokenFreezeTransaction(tokenFreezeCaptor.capture());
    final TokenFreezeRequest request = tokenFreezeCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(accountId, request.accountId());
    Assertions.assertEquals(freezeKey, request.freezeKey());
  }

  @Test
  void testFreezeNftWithCustomFreezeKey() throws HieroException {
    final TokenFreezeResult tokenFreezeResult = Mockito.mock(TokenFreezeResult.class);
    final PrivateKey freezeKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("0.0.100");

    when(protocolLayerClient.executeTokenFreezeTransaction(any(TokenFreezeRequest.class)))
        .thenReturn(tokenFreezeResult);

    nftClientImpl.freezeNft(tokenId, accountId, freezeKey);

    verify(protocolLayerClient, times(1))
        .executeTokenFreezeTransaction(tokenFreezeCaptor.capture());
    final TokenFreezeRequest request = tokenFreezeCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(accountId, request.accountId());
    Assertions.assertEquals(freezeKey, request.freezeKey());
  }

  @Test
  void testUnfreezeNft() throws HieroException {
    final TokenUnfreezeResult tokenUnfreezeResult = Mockito.mock(TokenUnfreezeResult.class);
    final PrivateKey freezeKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("0.0.100");

    when(operationalAccount.privateKey()).thenReturn(freezeKey);
    when(protocolLayerClient.executeTokenUnfreezeTransaction(any(TokenUnfreezeRequest.class)))
        .thenReturn(tokenUnfreezeResult);

    nftClientImpl.unfreezeNft(tokenId, accountId);

    verify(protocolLayerClient, times(1))
        .executeTokenUnfreezeTransaction(tokenUnfreezeCaptor.capture());
    final TokenUnfreezeRequest request = tokenUnfreezeCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(accountId, request.accountId());
    Assertions.assertEquals(freezeKey, request.freezeKey());
  }

  @Test
  void testUnfreezeNftWithCustomFreezeKey() throws HieroException {
    final TokenUnfreezeResult tokenUnfreezeResult = Mockito.mock(TokenUnfreezeResult.class);
    final PrivateKey freezeKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("0.0.100");

    when(protocolLayerClient.executeTokenUnfreezeTransaction(any(TokenUnfreezeRequest.class)))
        .thenReturn(tokenUnfreezeResult);

    nftClientImpl.unfreezeNft(tokenId, accountId, freezeKey);

    verify(protocolLayerClient, times(1))
        .executeTokenUnfreezeTransaction(tokenUnfreezeCaptor.capture());
    final TokenUnfreezeRequest request = tokenUnfreezeCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(accountId, request.accountId());
    Assertions.assertEquals(freezeKey, request.freezeKey());
  }

  @Test
  void testFreezeNftNullParam() {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("0.0.100");
    final PrivateKey freezeKey = PrivateKey.generateECDSA();

    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.freezeNft((TokenId) null, accountId));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.freezeNft(tokenId, (AccountId) null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.freezeNft((TokenId) null, accountId, freezeKey));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.freezeNft(tokenId, (AccountId) null, freezeKey));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.freezeNft(tokenId, accountId, null));
  }

  @Test
  void testUnfreezeNftNullParam() {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("0.0.100");
    final PrivateKey freezeKey = PrivateKey.generateECDSA();

    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.unfreezeNft((TokenId) null, accountId));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.unfreezeNft(tokenId, (AccountId) null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.unfreezeNft((TokenId) null, accountId, freezeKey));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.unfreezeNft(tokenId, (AccountId) null, freezeKey));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.unfreezeNft(tokenId, accountId, null));
  }

  @Test
  void testGrantKycNft() throws HieroException {
    final TokenGrantKycResult tokenGrantKycResult = Mockito.mock(TokenGrantKycResult.class);
    final PrivateKey kycKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("0.0.100");

    when(operationalAccount.privateKey()).thenReturn(kycKey);
    when(protocolLayerClient.executeTokenGrantKycTransaction(any(TokenGrantKycRequest.class)))
        .thenReturn(tokenGrantKycResult);

    nftClientImpl.grantKycNft(tokenId, accountId);

    verify(operationalAccount, times(1)).privateKey();
    verify(protocolLayerClient, times(1))
        .executeTokenGrantKycTransaction(tokenGrantKycCaptor.capture());
    final TokenGrantKycRequest request = tokenGrantKycCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(accountId, request.accountId());
    Assertions.assertEquals(kycKey, request.kycKey());
  }

  @Test
  void testGrantKycNftWithCustomKycKey() throws HieroException {
    final TokenGrantKycResult tokenGrantKycResult = Mockito.mock(TokenGrantKycResult.class);
    final PrivateKey kycKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("0.0.100");

    when(protocolLayerClient.executeTokenGrantKycTransaction(any(TokenGrantKycRequest.class)))
        .thenReturn(tokenGrantKycResult);

    nftClientImpl.grantKycNft(tokenId, accountId, kycKey);

    verify(protocolLayerClient, times(1))
        .executeTokenGrantKycTransaction(tokenGrantKycCaptor.capture());
    final TokenGrantKycRequest request = tokenGrantKycCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(accountId, request.accountId());
    Assertions.assertEquals(kycKey, request.kycKey());
  }

  @Test
  void testRevokeKycNft() throws HieroException {
    final TokenRevokeKycResult tokenRevokeKycResult = Mockito.mock(TokenRevokeKycResult.class);
    final PrivateKey kycKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("0.0.100");

    when(operationalAccount.privateKey()).thenReturn(kycKey);
    when(protocolLayerClient.executeTokenRevokeKycTransaction(any(TokenRevokeKycRequest.class)))
        .thenReturn(tokenRevokeKycResult);

    nftClientImpl.revokeKycNft(tokenId, accountId);

    verify(operationalAccount, times(1)).privateKey();
    verify(protocolLayerClient, times(1))
        .executeTokenRevokeKycTransaction(tokenRevokeKycCaptor.capture());
    final TokenRevokeKycRequest request = tokenRevokeKycCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(accountId, request.accountId());
    Assertions.assertEquals(kycKey, request.kycKey());
  }

  @Test
  void testRevokeKycNftWithCustomKycKey() throws HieroException {
    final TokenRevokeKycResult tokenRevokeKycResult = Mockito.mock(TokenRevokeKycResult.class);
    final PrivateKey kycKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("0.0.100");

    when(protocolLayerClient.executeTokenRevokeKycTransaction(any(TokenRevokeKycRequest.class)))
        .thenReturn(tokenRevokeKycResult);

    nftClientImpl.revokeKycNft(tokenId, accountId, kycKey);

    verify(protocolLayerClient, times(1))
        .executeTokenRevokeKycTransaction(tokenRevokeKycCaptor.capture());
    final TokenRevokeKycRequest request = tokenRevokeKycCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(accountId, request.accountId());
    Assertions.assertEquals(kycKey, request.kycKey());
  }

  @Test
  void testGrantKycNftNullParam() {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("0.0.100");
    final PrivateKey kycKey = PrivateKey.generateECDSA();

    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.grantKycNft((TokenId) null, accountId));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.grantKycNft(tokenId, (AccountId) null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.grantKycNft((TokenId) null, accountId, kycKey));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.grantKycNft(tokenId, (AccountId) null, kycKey));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.grantKycNft(tokenId, accountId, null));
  }

  @Test
  void testRevokeKycNftNullParam() {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId accountId = AccountId.fromString("0.0.100");
    final PrivateKey kycKey = PrivateKey.generateECDSA();

    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.revokeKycNft((TokenId) null, accountId));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.revokeKycNft(tokenId, (AccountId) null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.revokeKycNft((TokenId) null, accountId, kycKey));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.revokeKycNft(tokenId, (AccountId) null, kycKey));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.revokeKycNft(tokenId, accountId, null));
  }

  @Test
  void testMintNft() throws HieroException {
    final TokenMintResult tokenMintResult = Mockito.mock(TokenMintResult.class);
    final PrivateKey supplyKey = PrivateKey.generateECDSA();

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final byte[] metadata = "Hello Hiero".getBytes();

    when(operationalAccount.privateKey()).thenReturn(supplyKey);
    when(protocolLayerClient.executeMintTokenTransaction(any(TokenMintRequest.class)))
        .thenReturn(tokenMintResult);
    when(tokenMintResult.serials()).thenReturn(List.of(1L));

    final long result = nftClientImpl.mintNft(tokenId, metadata);

    verify(operationalAccount, times(1)).privateKey();
    verify(protocolLayerClient, times(1)).executeMintTokenTransaction(tokenMintCaptor.capture());

    final TokenMintRequest capture = tokenMintCaptor.getValue();

    Assertions.assertEquals(supplyKey, capture.supplyKey());
    Assertions.assertEquals(tokenId, capture.tokenId());
    Assertions.assertEquals(List.of(metadata), capture.metadata());

    Assertions.assertEquals(1L, result);
  }

  @Test
  void testMintNftWithSupplyKey() throws HieroException {
    final TokenMintResult tokenMintResult = Mockito.mock(TokenMintResult.class);

    final PrivateKey supplyKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final byte[] metadata = "Hello Hiero".getBytes();

    when(protocolLayerClient.executeMintTokenTransaction(any(TokenMintRequest.class)))
        .thenReturn(tokenMintResult);
    when(tokenMintResult.serials()).thenReturn(List.of(1L));

    final long result = nftClientImpl.mintNft(tokenId, supplyKey, metadata);

    verify(protocolLayerClient, times(1)).executeMintTokenTransaction(tokenMintCaptor.capture());

    final TokenMintRequest capture = tokenMintCaptor.getValue();

    Assertions.assertEquals(supplyKey, capture.supplyKey());
    Assertions.assertEquals(tokenId, capture.tokenId());
    Assertions.assertEquals(List.of(metadata), capture.metadata());

    Assertions.assertEquals(1L, result);
  }

  @Test
  void testMintNftThrowExceptionIfMetadataGreaterThenMaxLen() {
    final String message = "each metadata entry must be less than 100 bytes";

    final PrivateKey supplyKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final byte[] metadata = new byte[101];

    when(operationalAccount.privateKey()).thenReturn(supplyKey);

    final IllegalArgumentException e1 =
        Assertions.assertThrows(
            IllegalArgumentException.class, () -> nftClientImpl.mintNft(tokenId, metadata));
    final IllegalArgumentException e2 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> nftClientImpl.mintNft(tokenId, supplyKey, metadata));

    Assertions.assertEquals(message, e1.getMessage());
    Assertions.assertEquals(message, e2.getMessage());
  }

  @Test
  void testMintNftThrowExceptionForInvalidId() throws HieroException {
    final PrivateKey supplyKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final byte[] metadata = "Hello Hiero".getBytes();

    when(operationalAccount.privateKey()).thenReturn(supplyKey);
    when(protocolLayerClient.executeMintTokenTransaction(any(TokenMintRequest.class)))
        .thenThrow(
            new HieroException("Failed to execute transaction of type TokenTransferTransaction"));

    Assertions.assertThrows(HieroException.class, () -> nftClientImpl.mintNft(tokenId, metadata));
    Assertions.assertThrows(
        HieroException.class, () -> nftClientImpl.mintNft(tokenId, supplyKey, metadata));
  }

  @Test
  void testMintNftThrowExceptionForNullValue() {
    final PrivateKey supplyKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final byte[] metadata = "Hello Hiero".getBytes();

    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.mintNft((TokenId) null, metadata));
    Assertions.assertThrows(NullPointerException.class, () -> nftClientImpl.mintNft(tokenId, null));

    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.mintNft((TokenId) null, supplyKey, metadata));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.mintNft(tokenId, null, metadata));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.mintNft(tokenId, supplyKey, null));
  }

  @Test
  void testMintNfts() throws HieroException {
    final List<Long> serials = List.of(1L, 2L);
    final TokenMintResult tokenMintResult = Mockito.mock(TokenMintResult.class);
    final PrivateKey supplyKey = PrivateKey.generateECDSA();

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final byte[] metadata1 = "Hello Hiero1".getBytes();
    final byte[] metadata2 = "Hello Hiero2".getBytes();

    when(operationalAccount.privateKey()).thenReturn(supplyKey);
    when(protocolLayerClient.executeMintTokenTransaction(any(TokenMintRequest.class)))
        .thenReturn(tokenMintResult);
    when(tokenMintResult.serials()).thenReturn(serials);

    final List<Long> result = nftClientImpl.mintNfts(tokenId, metadata1, metadata2);

    verify(operationalAccount, times(1)).privateKey();
    verify(protocolLayerClient, times(1)).executeMintTokenTransaction(tokenMintCaptor.capture());

    final TokenMintRequest capture = tokenMintCaptor.getValue();

    Assertions.assertEquals(supplyKey, capture.supplyKey());
    Assertions.assertEquals(tokenId, capture.tokenId());
    Assertions.assertEquals(List.of(metadata1, metadata2), capture.metadata());

    Assertions.assertEquals(serials, result);
  }

  @Test
  void testMintNftsWithSupplyKey() throws HieroException {
    final List<Long> serials = List.of(1L, 2L);
    final TokenMintResult tokenMintResult = Mockito.mock(TokenMintResult.class);
    final PrivateKey supplyKey = PrivateKey.generateECDSA();

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final byte[] metadata1 = "Hello Hiero1".getBytes();
    final byte[] metadata2 = "Hello Hiero2".getBytes();

    when(protocolLayerClient.executeMintTokenTransaction(any(TokenMintRequest.class)))
        .thenReturn(tokenMintResult);
    when(tokenMintResult.serials()).thenReturn(serials);

    final List<Long> result = nftClientImpl.mintNfts(tokenId, supplyKey, metadata1, metadata2);

    verify(protocolLayerClient, times(1)).executeMintTokenTransaction(tokenMintCaptor.capture());

    final TokenMintRequest capture = tokenMintCaptor.getValue();

    Assertions.assertEquals(supplyKey, capture.supplyKey());
    Assertions.assertEquals(tokenId, capture.tokenId());
    Assertions.assertEquals(List.of(metadata1, metadata2), capture.metadata());

    Assertions.assertEquals(serials, result);
  }

  @Test
  void testMintNftsThrowExceptionIfMetadataGreaterThenMaxLen() {
    final String message = "each metadata entry must be less than 100 bytes";

    final PrivateKey supplyKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final byte[] metadata1 = new byte[101];
    final byte[] metadata2 = "Hello Hiero".getBytes();

    when(operationalAccount.privateKey()).thenReturn(supplyKey);

    final IllegalArgumentException e1 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> nftClientImpl.mintNfts(tokenId, metadata1, metadata2));
    final IllegalArgumentException e2 =
        Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> nftClientImpl.mintNfts(tokenId, supplyKey, metadata1, metadata2));

    Assertions.assertEquals(message, e1.getMessage());
    Assertions.assertEquals(message, e2.getMessage());
  }

  @Test
  void testMintNftsThrowExceptionForInvalidId() throws HieroException {
    final PrivateKey supplyKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final byte[] metadata1 = "Hello Hiero1".getBytes();
    final byte[] metadata2 = "Hello Hiero2".getBytes();

    when(operationalAccount.privateKey()).thenReturn(supplyKey);
    when(protocolLayerClient.executeMintTokenTransaction(any(TokenMintRequest.class)))
        .thenThrow(
            new HieroException("Failed to execute transaction of type TokenTransferTransaction"));

    Assertions.assertThrows(
        HieroException.class, () -> nftClientImpl.mintNfts(tokenId, metadata1, metadata2));
    Assertions.assertThrows(
        HieroException.class,
        () -> nftClientImpl.mintNfts(tokenId, supplyKey, metadata1, metadata2));
  }

  @Test
  void testMintNftsThrowExceptionForNullValue() {
    final PrivateKey supplyKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final byte[] metadata = "Hello Hiero".getBytes();

    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.mintNfts((TokenId) null, metadata));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.mintNfts(tokenId, null));

    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.mintNfts((TokenId) null, supplyKey, null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.mintNfts(tokenId, (PrivateKey) null, metadata));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.mintNfts(tokenId, supplyKey, null));
  }

  @Test
  void testUpdateNftTypeWithOperatorAdminKey() throws HieroException {
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final String name = "Updated NFT";
    final String symbol = "UNFT";
    final TokenUpdateResult tokenUpdateResult = Mockito.mock(TokenUpdateResult.class);
    ArgumentCaptor<TokenUpdateRequest> updateCaptor =
        ArgumentCaptor.forClass(TokenUpdateRequest.class);

    when(operationalAccount.privateKey()).thenReturn(privateKey);
    when(protocolLayerClient.executeTokenUpdateTransaction(any(TokenUpdateRequest.class)))
        .thenReturn(tokenUpdateResult);

    nftClientImpl.updateNftType(tokenId, name, symbol);

    verify(protocolLayerClient, times(1)).executeTokenUpdateTransaction(updateCaptor.capture());
    TokenUpdateRequest request = updateCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(privateKey, request.adminKey());
    Assertions.assertEquals(name, request.name());
    Assertions.assertEquals(symbol, request.symbol());
  }

  @Test
  void testUpdateNftTypeWithCustomAdminKey() throws HieroException {
    final PrivateKey adminKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final String name = "Updated NFT";
    final String symbol = "UNFT";
    final TokenUpdateResult tokenUpdateResult = Mockito.mock(TokenUpdateResult.class);
    ArgumentCaptor<TokenUpdateRequest> updateCaptor =
        ArgumentCaptor.forClass(TokenUpdateRequest.class);

    when(protocolLayerClient.executeTokenUpdateTransaction(any(TokenUpdateRequest.class)))
        .thenReturn(tokenUpdateResult);

    nftClientImpl.updateNftType(tokenId, name, symbol, adminKey);

    verify(protocolLayerClient, times(1)).executeTokenUpdateTransaction(updateCaptor.capture());
    TokenUpdateRequest request = updateCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(adminKey, request.adminKey());
    Assertions.assertEquals(name, request.name());
    Assertions.assertEquals(symbol, request.symbol());
  }

  @Test
  void testUpdateNftTypeThrowsForNull() {
    final PrivateKey adminKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final String name = "Updated NFT";
    final String symbol = "UNFT";

    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.updateNftType((TokenId) null, name, symbol));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.updateNftType(tokenId, null, symbol));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.updateNftType(tokenId, name, null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.updateNftType((TokenId) null, name, symbol, adminKey));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.updateNftType(tokenId, null, symbol, adminKey));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.updateNftType(tokenId, name, null, adminKey));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.updateNftType(tokenId, name, symbol, null));
  }

  @Test
  void testUpdateNftTypeThrowsHieroException() throws HieroException {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    when(operationalAccount.privateKey()).thenReturn(PrivateKey.generateECDSA());
    when(protocolLayerClient.executeTokenUpdateTransaction(any(TokenUpdateRequest.class)))
        .thenThrow(new HieroException("update failed"));

    Assertions.assertThrows(
        HieroException.class, () -> nftClientImpl.updateNftType(tokenId, "Updated NFT", "UNFT"));
  }

  @Test
  void testUpdateNftsMetadataWithOperatorKey() throws HieroException {
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final List<Long> serials = List.of(1L, 2L);
    final byte[] metadata = "updated".getBytes();
    final TokenUpdateNftsResult result = Mockito.mock(TokenUpdateNftsResult.class);
    ArgumentCaptor<TokenUpdateNftsRequest> captor =
        ArgumentCaptor.forClass(TokenUpdateNftsRequest.class);

    when(operationalAccount.privateKey()).thenReturn(privateKey);
    when(protocolLayerClient.executeTokenUpdateNftsTransaction(any(TokenUpdateNftsRequest.class)))
        .thenReturn(result);

    nftClientImpl.updateNftsMetadata(tokenId, serials, metadata);

    verify(protocolLayerClient, times(1)).executeTokenUpdateNftsTransaction(captor.capture());
    TokenUpdateNftsRequest request = captor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(serials, request.serials());
    Assertions.assertArrayEquals(metadata, request.metadata());
    Assertions.assertEquals(privateKey, request.metadataKey());
  }

  @Test
  void testUpdateNftMetadataWithCustomKey() throws HieroException {
    final PrivateKey metadataKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final byte[] metadata = "updated".getBytes();
    final TokenUpdateNftsResult result = Mockito.mock(TokenUpdateNftsResult.class);
    ArgumentCaptor<TokenUpdateNftsRequest> captor =
        ArgumentCaptor.forClass(TokenUpdateNftsRequest.class);

    when(protocolLayerClient.executeTokenUpdateNftsTransaction(any(TokenUpdateNftsRequest.class)))
        .thenReturn(result);

    nftClientImpl.updateNftMetadata(tokenId, 1L, metadataKey, metadata);

    verify(protocolLayerClient, times(1)).executeTokenUpdateNftsTransaction(captor.capture());
    TokenUpdateNftsRequest request = captor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(List.of(1L), request.serials());
    Assertions.assertArrayEquals(metadata, request.metadata());
    Assertions.assertEquals(metadataKey, request.metadataKey());
  }

  @Test
  void testUpdateNftsMetadataNullParams() {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final PrivateKey metadataKey = PrivateKey.generateECDSA();
    final List<Long> serials = List.of(1L);
    final byte[] metadata = "updated".getBytes();

    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.updateNftsMetadata(null, serials, metadataKey, metadata));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.updateNftsMetadata(tokenId, null, metadataKey, metadata));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.updateNftsMetadata(tokenId, serials, null, metadata));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.updateNftsMetadata(tokenId, serials, metadataKey, null));
  }

  @Test
  void testUpdateNftsMetadataThrowsHieroException() throws HieroException {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    when(operationalAccount.privateKey()).thenReturn(PrivateKey.generateECDSA());
    when(protocolLayerClient.executeTokenUpdateNftsTransaction(any(TokenUpdateNftsRequest.class)))
        .thenThrow(new HieroException("update metadata failed"));

    Assertions.assertThrows(
        HieroException.class,
        () -> nftClientImpl.updateNftsMetadata(tokenId, List.of(1L), "meta".getBytes()));
  }

  @Test
  void testDeleteNftTypeWithOperatorAdminKey() throws HieroException {
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final TokenDeleteResult tokenDeleteResult = Mockito.mock(TokenDeleteResult.class);
    ArgumentCaptor<TokenDeleteRequest> deleteCaptor =
        ArgumentCaptor.forClass(TokenDeleteRequest.class);

    when(operationalAccount.privateKey()).thenReturn(privateKey);
    when(protocolLayerClient.executeTokenDeleteTransaction(any(TokenDeleteRequest.class)))
        .thenReturn(tokenDeleteResult);

    nftClientImpl.deleteNftType(tokenId);

    verify(protocolLayerClient, times(1)).executeTokenDeleteTransaction(deleteCaptor.capture());
    TokenDeleteRequest request = deleteCaptor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(privateKey, request.adminKey());
  }

  @Test
  void testDeleteNftTypeThrowsForNull() {
    final PrivateKey adminKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");

    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.deleteNftType((TokenId) null));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.deleteNftType((TokenId) null, adminKey));
    Assertions.assertThrows(
        NullPointerException.class, () -> nftClientImpl.deleteNftType(tokenId, null));
  }

  @Test
  void testDeleteNftTypeThrowsHieroException() throws HieroException {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    when(operationalAccount.privateKey()).thenReturn(PrivateKey.generateECDSA());
    when(protocolLayerClient.executeTokenDeleteTransaction(any(TokenDeleteRequest.class)))
        .thenThrow(new HieroException("delete failed"));

    Assertions.assertThrows(HieroException.class, () -> nftClientImpl.deleteNftType(tokenId));
  }

  @Test
  void testUpdateNftFeeScheduleWithOperatorKey() throws HieroException {
    final PrivateKey privateKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final List<CustomFee> customFees =
        List.of(
            new CustomRoyaltyFee()
                .setNumerator(1)
                .setDenominator(10)
                .setFeeCollectorAccountId(AccountId.fromString("0.0.1001")));
    final TokenFeeScheduleUpdateResult feeScheduleUpdateResult =
        Mockito.mock(TokenFeeScheduleUpdateResult.class);
    final ArgumentCaptor<TokenFeeScheduleUpdateRequest> captor =
        ArgumentCaptor.forClass(TokenFeeScheduleUpdateRequest.class);

    when(operationalAccount.privateKey()).thenReturn(privateKey);
    when(protocolLayerClient.executeTokenFeeScheduleUpdateTransaction(
            any(TokenFeeScheduleUpdateRequest.class)))
        .thenReturn(feeScheduleUpdateResult);

    nftClientImpl.updateNftFeeSchedule(tokenId, customFees);

    verify(protocolLayerClient, times(1))
        .executeTokenFeeScheduleUpdateTransaction(captor.capture());
    final TokenFeeScheduleUpdateRequest request = captor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(customFees, request.customFees());
    Assertions.assertEquals(privateKey, request.feeScheduleKey());
  }

  @Test
  void testUpdateNftFeeScheduleWithCustomKey() throws HieroException {
    final PrivateKey feeScheduleKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final List<CustomFee> customFees =
        List.of(
            new CustomFixedFee()
                .setHbarAmount(Hbar.from(1))
                .setFeeCollectorAccountId(AccountId.fromString("0.0.1001")));
    final ArgumentCaptor<TokenFeeScheduleUpdateRequest> captor =
        ArgumentCaptor.forClass(TokenFeeScheduleUpdateRequest.class);

    when(protocolLayerClient.executeTokenFeeScheduleUpdateTransaction(
            any(TokenFeeScheduleUpdateRequest.class)))
        .thenReturn(Mockito.mock(TokenFeeScheduleUpdateResult.class));

    nftClientImpl.updateNftFeeSchedule(tokenId, customFees, feeScheduleKey);

    verify(protocolLayerClient, times(1))
        .executeTokenFeeScheduleUpdateTransaction(captor.capture());
    final TokenFeeScheduleUpdateRequest request = captor.getValue();
    Assertions.assertEquals(tokenId, request.tokenId());
    Assertions.assertEquals(customFees, request.customFees());
    Assertions.assertEquals(feeScheduleKey, request.feeScheduleKey());
  }

  @Test
  void testUpdateNftFeeScheduleWithStringParams() throws HieroException {
    final PrivateKey feeScheduleKey = PrivateKey.generateED25519();
    final ArgumentCaptor<TokenFeeScheduleUpdateRequest> captor =
        ArgumentCaptor.forClass(TokenFeeScheduleUpdateRequest.class);

    when(protocolLayerClient.executeTokenFeeScheduleUpdateTransaction(
            any(TokenFeeScheduleUpdateRequest.class)))
        .thenReturn(Mockito.mock(TokenFeeScheduleUpdateResult.class));

    nftClientImpl.updateNftFeeSchedule("1.2.3", List.of(), feeScheduleKey.toStringDER());

    verify(protocolLayerClient, times(1))
        .executeTokenFeeScheduleUpdateTransaction(captor.capture());
    final TokenFeeScheduleUpdateRequest request = captor.getValue();
    Assertions.assertEquals(TokenId.fromString("1.2.3"), request.tokenId());
    Assertions.assertEquals(List.of(), request.customFees());
    Assertions.assertEquals(feeScheduleKey.toStringDER(), request.feeScheduleKey().toStringDER());
  }

  @Test
  void testUpdateNftFeeScheduleThrowsForNull() {
    final PrivateKey feeScheduleKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final List<CustomFee> customFees = List.of();

    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.updateNftFeeSchedule((TokenId) null, customFees, feeScheduleKey));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.updateNftFeeSchedule(tokenId, null, feeScheduleKey));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.updateNftFeeSchedule(tokenId, customFees, (PrivateKey) null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.updateNftFeeSchedule((String) null, customFees));
  }

  @Test
  void testUpdateNftFeeScheduleRejectsFractionalFee() {
    final PrivateKey feeScheduleKey = PrivateKey.generateECDSA();
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final List<CustomFee> customFees =
        List.of(new CustomFractionalFee().setNumerator(1).setDenominator(10));

    Assertions.assertThrows(
        IllegalArgumentException.class,
        () -> nftClientImpl.updateNftFeeSchedule(tokenId, customFees, feeScheduleKey));
  }

  @Test
  void testUpdateNftFeeScheduleThrowsHieroException() throws HieroException {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    when(operationalAccount.privateKey()).thenReturn(PrivateKey.generateECDSA());
    when(protocolLayerClient.executeTokenFeeScheduleUpdateTransaction(
            any(TokenFeeScheduleUpdateRequest.class)))
        .thenThrow(new HieroException("fee schedule update failed"));

    Assertions.assertThrows(
        HieroException.class, () -> nftClientImpl.updateNftFeeSchedule(tokenId, List.of()));
  }

  @Test
  void testApproveNftAllowance() throws HieroException {
    final NftAllowanceApproveResult result = Mockito.mock(NftAllowanceApproveResult.class);
    final ArgumentCaptor<NftAllowanceApproveRequest> captor =
        ArgumentCaptor.forClass(NftAllowanceApproveRequest.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final long serialNumber = 1L;
    final AccountId ownerAccount = AccountId.fromString("1.2.3");
    final PrivateKey ownerAccountKey = PrivateKey.generateECDSA();
    final AccountId spenderAccount = AccountId.fromString("4.5.6");

    when(protocolLayerClient.executeNftAllowanceApproveTransaction(
            any(NftAllowanceApproveRequest.class)))
        .thenReturn(result);
    nftClientImpl.approveNftAllowance(
        tokenId, serialNumber, ownerAccount, ownerAccountKey, spenderAccount);

    verify(protocolLayerClient, times(1)).executeNftAllowanceApproveTransaction(captor.capture());

    final NftAllowanceApproveRequest request = captor.getValue();
    Assertions.assertEquals(Map.of(tokenId, List.of(serialNumber)), request.serialNumbers());
    Assertions.assertEquals(Set.of(), request.allSerialsTokenIds());
    Assertions.assertEquals(ownerAccount, request.owner());
    Assertions.assertEquals(ownerAccountKey, request.ownerKey());
    Assertions.assertEquals(spenderAccount, request.spender());
    Assertions.assertEquals(
        NftAllowanceApproveRequest.DEFAULT_ALLOWANCE_MAX_TRANSACTION_FEE,
        request.maxTransactionFee());
  }

  @Test
  void testApproveNftAllowances() throws HieroException {
    final NftAllowanceApproveResult result = Mockito.mock(NftAllowanceApproveResult.class);
    final ArgumentCaptor<NftAllowanceApproveRequest> captor =
        ArgumentCaptor.forClass(NftAllowanceApproveRequest.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final List<Long> serialNumbers = List.of(1L, 2L);
    final Account ownerAccount =
        Account.of(AccountId.fromString("1.2.3"), PrivateKey.generateECDSA());
    final AccountId spenderAccount = AccountId.fromString("4.5.6");

    when(protocolLayerClient.executeNftAllowanceApproveTransaction(
            any(NftAllowanceApproveRequest.class)))
        .thenReturn(result);
    nftClientImpl.approveNftAllowances(tokenId, serialNumbers, ownerAccount, spenderAccount);

    verify(protocolLayerClient, times(1)).executeNftAllowanceApproveTransaction(captor.capture());

    final NftAllowanceApproveRequest request = captor.getValue();
    Assertions.assertEquals(Map.of(tokenId, serialNumbers), request.serialNumbers());
    Assertions.assertEquals(Set.of(), request.allSerialsTokenIds());
    Assertions.assertEquals(ownerAccount.accountId(), request.owner());
    Assertions.assertEquals(ownerAccount.privateKey(), request.ownerKey());
    Assertions.assertEquals(spenderAccount, request.spender());
  }

  @Test
  void testApproveNftAllowancesForMultipleNftTypes() throws HieroException {
    final NftAllowanceApproveResult result = Mockito.mock(NftAllowanceApproveResult.class);
    final ArgumentCaptor<NftAllowanceApproveRequest> captor =
        ArgumentCaptor.forClass(NftAllowanceApproveRequest.class);

    final Map<TokenId, List<Long>> serialNumbers =
        Map.of(
            TokenId.fromString("1.2.3"), List.of(1L, 2L),
            TokenId.fromString("1.2.4"), List.of(3L));
    final Account ownerAccount =
        Account.of(AccountId.fromString("1.2.3"), PrivateKey.generateECDSA());
    final AccountId spenderAccount = AccountId.fromString("4.5.6");

    when(protocolLayerClient.executeNftAllowanceApproveTransaction(
            any(NftAllowanceApproveRequest.class)))
        .thenReturn(result);
    nftClientImpl.approveNftAllowances(serialNumbers, ownerAccount, spenderAccount);

    verify(protocolLayerClient, times(1)).executeNftAllowanceApproveTransaction(captor.capture());

    final NftAllowanceApproveRequest request = captor.getValue();
    Assertions.assertEquals(serialNumbers, request.serialNumbers());
    Assertions.assertEquals(Set.of(), request.allSerialsTokenIds());
    Assertions.assertEquals(ownerAccount.accountId(), request.owner());
    Assertions.assertEquals(ownerAccount.privateKey(), request.ownerKey());
    Assertions.assertEquals(spenderAccount, request.spender());
  }

  @Test
  void testApproveNftAllowanceAllSerials() throws HieroException {
    final NftAllowanceApproveResult result = Mockito.mock(NftAllowanceApproveResult.class);
    final ArgumentCaptor<NftAllowanceApproveRequest> captor =
        ArgumentCaptor.forClass(NftAllowanceApproveRequest.class);

    final TokenId tokenId = TokenId.fromString("1.2.3");
    final Account ownerAccount =
        Account.of(AccountId.fromString("1.2.3"), PrivateKey.generateECDSA());
    final AccountId spenderAccount = AccountId.fromString("4.5.6");

    when(protocolLayerClient.executeNftAllowanceApproveTransaction(
            any(NftAllowanceApproveRequest.class)))
        .thenReturn(result);
    nftClientImpl.approveNftAllowanceAllSerials(tokenId, ownerAccount, spenderAccount);

    verify(protocolLayerClient, times(1)).executeNftAllowanceApproveTransaction(captor.capture());

    final NftAllowanceApproveRequest request = captor.getValue();
    Assertions.assertEquals(Map.of(), request.serialNumbers());
    Assertions.assertEquals(Set.of(tokenId), request.allSerialsTokenIds());
    Assertions.assertEquals(ownerAccount.accountId(), request.owner());
    Assertions.assertEquals(ownerAccount.privateKey(), request.ownerKey());
    Assertions.assertEquals(spenderAccount, request.spender());
  }

  @Test
  void testApproveNftAllowanceAllSerialsForMultipleNftTypes() throws HieroException {
    final NftAllowanceApproveResult result = Mockito.mock(NftAllowanceApproveResult.class);
    final ArgumentCaptor<NftAllowanceApproveRequest> captor =
        ArgumentCaptor.forClass(NftAllowanceApproveRequest.class);

    final List<TokenId> tokenIds =
        List.of(TokenId.fromString("1.2.3"), TokenId.fromString("1.2.4"));
    final AccountId ownerAccount = AccountId.fromString("1.2.3");
    final PrivateKey ownerAccountKey = PrivateKey.generateECDSA();
    final AccountId spenderAccount = AccountId.fromString("4.5.6");

    when(protocolLayerClient.executeNftAllowanceApproveTransaction(
            any(NftAllowanceApproveRequest.class)))
        .thenReturn(result);
    nftClientImpl.approveNftAllowanceAllSerials(
        tokenIds, ownerAccount, ownerAccountKey, spenderAccount);

    verify(protocolLayerClient, times(1)).executeNftAllowanceApproveTransaction(captor.capture());

    final NftAllowanceApproveRequest request = captor.getValue();
    Assertions.assertEquals(Map.of(), request.serialNumbers());
    Assertions.assertEquals(Set.copyOf(tokenIds), request.allSerialsTokenIds());
    Assertions.assertEquals(ownerAccount, request.owner());
    Assertions.assertEquals(ownerAccountKey, request.ownerKey());
    Assertions.assertEquals(spenderAccount, request.spender());
  }

  @Test
  void testApproveNftAllowanceThrowsForInvalidInput() {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId ownerAccount = AccountId.fromString("1.2.3");
    final PrivateKey ownerAccountKey = PrivateKey.generateECDSA();
    final AccountId spenderAccount = AccountId.fromString("4.5.6");

    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.approveNftAllowance(null, 1L, ownerAccount, ownerAccountKey, null));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.approveNftAllowance(tokenId, 1L, (Account) null, spenderAccount));
    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.approveNftAllowances(
                tokenId, null, ownerAccount, ownerAccountKey, spenderAccount));
    Assertions.assertThrows(
        NullPointerException.class,
        () -> nftClientImpl.approveNftAllowanceAllSerials(tokenId, (Account) null, spenderAccount));
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () ->
            nftClientImpl.approveNftAllowances(
                tokenId, List.of(), ownerAccount, ownerAccountKey, spenderAccount));
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () ->
            nftClientImpl.approveNftAllowance(
                tokenId, 1L, ownerAccount, ownerAccountKey, ownerAccount));
    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.approveNftAllowances(
                (Map<TokenId, List<Long>>) null, ownerAccount, ownerAccountKey, spenderAccount));
    Assertions.assertThrows(
        NullPointerException.class,
        () ->
            nftClientImpl.approveNftAllowanceAllSerials(
                (List<TokenId>) null, ownerAccount, ownerAccountKey, spenderAccount));
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () ->
            nftClientImpl.approveNftAllowances(
                Map.of(), ownerAccount, ownerAccountKey, spenderAccount));
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () ->
            nftClientImpl.approveNftAllowanceAllSerials(
                List.of(), ownerAccount, ownerAccountKey, spenderAccount));
  }

  @Test
  void testApproveNftAllowanceThrowsForTooManyAllowances() {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId ownerAccount = AccountId.fromString("1.2.3");
    final PrivateKey ownerAccountKey = PrivateKey.generateECDSA();
    final AccountId spenderAccount = AccountId.fromString("4.5.6");
    final List<Long> tooManySerials = LongStream.rangeClosed(1, 21).boxed().toList();
    final List<TokenId> tooManyTokenIds =
        LongStream.rangeClosed(1, 21).mapToObj(num -> new TokenId(0, 0, num)).toList();

    Assertions.assertThrows(
        IllegalArgumentException.class,
        () ->
            nftClientImpl.approveNftAllowances(
                tokenId, tooManySerials, ownerAccount, ownerAccountKey, spenderAccount));
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () ->
            nftClientImpl.approveNftAllowances(
                Map.of(
                    tokenId,
                    tooManySerials.subList(0, 15),
                    TokenId.fromString("1.2.4"),
                    tooManySerials.subList(15, 21)),
                ownerAccount,
                ownerAccountKey,
                spenderAccount));
    Assertions.assertThrows(
        IllegalArgumentException.class,
        () ->
            nftClientImpl.approveNftAllowanceAllSerials(
                tooManyTokenIds, ownerAccount, ownerAccountKey, spenderAccount));
  }

  @Test
  void testApproveNftAllowanceThrowsHieroException() throws HieroException {
    final TokenId tokenId = TokenId.fromString("1.2.3");
    final AccountId ownerAccount = AccountId.fromString("1.2.3");
    final PrivateKey ownerAccountKey = PrivateKey.generateECDSA();
    final AccountId spenderAccount = AccountId.fromString("4.5.6");

    when(protocolLayerClient.executeNftAllowanceApproveTransaction(
            any(NftAllowanceApproveRequest.class)))
        .thenThrow(new HieroException("approve failed"));

    Assertions.assertThrows(
        HieroException.class,
        () ->
            nftClientImpl.approveNftAllowance(
                tokenId, 1L, ownerAccount, ownerAccountKey, spenderAccount));
    Assertions.assertThrows(
        HieroException.class,
        () ->
            nftClientImpl.approveNftAllowanceAllSerials(
                tokenId, ownerAccount, ownerAccountKey, spenderAccount));
  }
}

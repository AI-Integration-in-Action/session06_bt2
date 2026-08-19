package com.rikkeisoft.rikkeipay.dto;

/**
 * Java Record đại diện cho kết quả xử lý giao dịch chuyển khoản từ Core Banking.
 */
public record TransferResponse(
        String transactionId,
        TransactionStatus status,
        String message
) {
    public static TransferResponse success(String transactionId, String message) {
        return new TransferResponse(transactionId, TransactionStatus.SUCCESS, message);
    }

    public static TransferResponse failed(String message) {
        return new TransferResponse(null, TransactionStatus.FAILED, message);
    }
}

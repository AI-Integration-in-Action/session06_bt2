package com.rikkeisoft.rikkeipay.config;

import com.rikkeisoft.rikkeipay.dto.TransactionStatus;
import com.rikkeisoft.rikkeipay.dto.TransferRequest;
import com.rikkeisoft.rikkeipay.dto.TransferResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import java.math.BigDecimal;
import java.util.function.Function;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@DisplayName("Spring Boot Integration Test cho Spring AI Tool (bankTransferTool)")
class BankTransferToolTest {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private Function<TransferRequest, TransferResponse> bankTransferTool;

    @Test
    @DisplayName("1. Kiểm tra Bean bankTransferTool được đăng ký thành công trong Spring Context")
    void testBankTransferToolBean_ShouldExistInContext() {
        assertThat(context.containsBean("bankTransferTool")).isTrue();
        assertThat(bankTransferTool).isNotNull();
    }

    @Test
    @DisplayName("2. Gọi Tool với giao dịch hợp lệ -> Trả về SUCCESS và transactionId")
    void testProcessValidTransfer_ShouldReturnSuccess() {
        TransferRequest request = new TransferRequest(
                "ACC_SENDER_001",
                "0123456789",
                "MB",
                new BigDecimal("1000000.00"),
                "Chuyen tien hop le"
        );

        TransferResponse response = bankTransferTool.apply(request);

        assertThat(response).isNotNull();
        assertThat(response.status()).isEqualTo(TransactionStatus.SUCCESS);
        assertThat(response.transactionId()).isNotNull().startsWith("TXN_");
        assertThat(response.message()).contains("Chuyển khoản thành công");
    }

    @Test
    @DisplayName("3. Gọi Tool với số tiền lớn hơn số dư -> Trả về FAILED kèm thông báo thiếu số dư")
    void testProcessTransferExceedingBalance_ShouldReturnFailed() {
        TransferRequest request = new TransferRequest(
                "ACC_SENDER_001",
                "0123456789",
                "MB",
                new BigDecimal("999999999.00"),
                "Chuyen tien vuot so du"
        );

        TransferResponse response = bankTransferTool.apply(request);

        assertThat(response).isNotNull();
        assertThat(response.status()).isEqualTo(TransactionStatus.FAILED);
        assertThat(response.transactionId()).isNull();
        assertThat(response.message()).contains("Số dư tài khoản");
    }
}

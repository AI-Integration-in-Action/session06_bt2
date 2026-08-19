package com.rikkeisoft.rikkeipay.config;

import com.rikkeisoft.rikkeipay.dto.TransferRequest;
import com.rikkeisoft.rikkeipay.dto.TransferResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.math.BigDecimal;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

/**
 * Cấu hình đăng ký Spring AI Tool (Function Bean) cho nghiệp vụ chuyển khoản ngân hàng RikkeiPay.
 */
@Configuration
public class BankTransferToolConfig {

    private static final Logger log = LoggerFactory.getLogger(BankTransferToolConfig.class);

    // Giả lập số dư tài khoản nguồn cố định trong Core Banking (10,000,000 VND)
    private BigDecimal mockAccountBalance = new BigDecimal("10000000.00");

    /**
     * Khai báo Java Bean thực thi interface Function<TransferRequest, TransferResponse>
     * đóng vai trò là Spring AI Tool có tên 'bankTransferTool'.
     *
     * Annotation @Description cung cấp metadata mô tả chức năng của tool và các tham số đầu vào
     * để LLM (Gemini / OpenRouter) có thể nhận diện và gọi tự động (Function Calling / Tool Calling).
     */
    @Bean(name = "bankTransferTool")
    @Description(
            "Công cụ thực hiện giao dịch chuyển khoản ngân hàng trong hệ sinh thái RikkeiPay Assistant. " +
            "Đầu vào yêu cầu TransferRequest chứa senderAccountId (ID tài khoản nguồn), " +
            "receiverAccountNumber (Số tài khoản người nhận từ 6-20 chữ số), " +
            "bankCode (Mã ngân hàng nhận: VCB, TCB, MB, ACB, CTG, BIDV, VPB, TPB, STB, VIB), " +
            "amount (Số tiền chuyển khoản kiểu BigDecimal, tối thiểu 10,000 VND), " +
            "và description (Nội dung chuyển khoản). " +
            "Kết quả trả về TransferResponse bao gồm status (SUCCESS/FAILED), transactionId và message chi tiết."
    )
    public Function<TransferRequest, TransferResponse> bankTransferTool(Validator validator) {
        return request -> {
            log.info("[Spring AI Tool: bankTransferTool] Nhận yêu cầu giao dịch: {}", request);

            // 1. Kiểm tra Ràng buộc Dữ liệu (Validation)
            Set<ConstraintViolation<TransferRequest>> violations = validator.validate(request);
            if (!violations.isEmpty()) {
                StringBuilder errorMsg = new StringBuilder("Dữ liệu chuyển khoản không hợp lệ: ");
                for (ConstraintViolation<TransferRequest> violation : violations) {
                    errorMsg.append("[").append(violation.getPropertyPath()).append(": ").append(violation.getMessage()).append("] ");
                }
                log.error("[Spring AI Tool: bankTransferTool] Validation FAILED -> {}", errorMsg);
                return TransferResponse.failed(errorMsg.toString().trim());
            }

            // 2. Giả lập kiểm tra số dư Core Banking
            synchronized (this) {
                if (mockAccountBalance.compareTo(request.amount()) < 0) {
                    String failedMsg = String.format("Số dư tài khoản '%s' không đủ thực hiện giao dịch. (Số dư hiện tại: %,.0f VND, Số tiền chuyển: %,.0f VND)",
                            request.senderAccountId(), mockAccountBalance, request.amount());
                    log.warn("[Spring AI Tool: bankTransferTool] Transaction FAILED -> {}", failedMsg);
                    return TransferResponse.failed(failedMsg);
                }

                // Trừ tiền tài khoản
                mockAccountBalance = mockAccountBalance.subtract(request.amount());
                String txId = "TXN_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                String successMsg = String.format("Chuyển khoản thành công %,.0f VND tới tài khoản %s (%s). Số dư còn lại: %,.0f VND.",
                        request.amount(), request.receiverAccountNumber(), request.bankCode(), mockAccountBalance);

                log.info("[Spring AI Tool: bankTransferTool] Transaction SUCCESS -> TransactionID: {} | {}", txId, successMsg);
                return TransferResponse.success(txId, successMsg);
            }
        };
    }
}

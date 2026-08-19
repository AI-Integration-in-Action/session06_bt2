package com.rikkeisoft.rikkeipay.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Java Record đại diện cho yêu cầu chuyển khoản ngân hàng trong hệ sinh thái RikkeiPay Assistant.
 */
public record TransferRequest(
        @NotBlank(message = "ID tài khoản người gửi (senderAccountId) không được để trống")
        String senderAccountId,

        @NotBlank(message = "Số tài khoản nhận (receiverAccountNumber) không được để trống")
        @Pattern(regexp = "^[0-9]{6,20}$", message = "Số tài khoản nhận phải bao gồm từ 6 đến 20 chữ số")
        String receiverAccountNumber,

        @NotBlank(message = "Mã ngân hàng (bankCode) không được để trống")
        @Pattern(
                regexp = "^(VCB|TCB|MB|ACB|CTG|BIDV|VPB|TPB|STB|VIB)$",
                message = "Mã ngân hàng nhận không hợp lệ. Danh sách hợp lệ: VCB, TCB, MB, ACB, CTG, BIDV, VPB, TPB, STB, VIB"
        )
        String bankCode,

        @NotNull(message = "Số tiền chuyển khoản (amount) không được để null")
        @DecimalMin(value = "10000", message = "Số tiền chuyển khoản tối thiểu phải là 10,000 VND")
        BigDecimal amount,

        @Size(max = 255, message = "Nội dung chuyển khoản không được vượt quá 255 ký tự")
        String description
) {
}

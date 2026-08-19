package com.rikkeisoft.rikkeipay;

import com.rikkeisoft.rikkeipay.config.BankTransferToolConfig;
import com.rikkeisoft.rikkeipay.dto.TransferRequest;
import com.rikkeisoft.rikkeipay.dto.TransferResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Description;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.function.Function;

@SpringBootApplication
public class RikkeiPayBt2Application implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(RikkeiPayBt2Application.class);

    private final ApplicationContext context;
    private final Function<TransferRequest, TransferResponse> bankTransferTool;

    public RikkeiPayBt2Application(ApplicationContext context, Function<TransferRequest, TransferResponse> bankTransferTool) {
        this.context = context;
        this.bankTransferTool = bankTransferTool;
    }

    public static void main(String[] args) {
        SpringApplication.run(RikkeiPayBt2Application.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        log.info("================================================================================");
        log.info("  SPRING CONTEXT INITIATED - VERIFYING SPRING AI FUNCTION BEAN REGISTRATION     ");
        log.info("================================================================================");

        // 1. Kiểm tra Bean 'bankTransferTool' tồn tại trong Spring ApplicationContext
        boolean containsBean = context.containsBean("bankTransferTool");
        log.info("1. Spring Context contains 'bankTransferTool' Bean: {}", containsBean);

        if (containsBean) {
            Object bean = context.getBean("bankTransferTool");
            log.info("   - Bean Class Type: {}", bean.getClass().getName());

            // Trích xuất Description Metadata từ @Bean phương thức bankTransferTool
            Method beanMethod = BankTransferToolConfig.class.getMethod("bankTransferTool", jakarta.validation.Validator.class);
            if (beanMethod.isAnnotationPresent(Description.class)) {
                Description descriptionAnnotation = beanMethod.getAnnotation(Description.class);
                log.info("   - Spring AI Tool Metadata (@Description):\n     \"{}\"", descriptionAnnotation.value());
            }
        }

        log.info("================================================================================");
        log.info("  DEMO FUNCTION CALLING EXECUTION (SPRING AI TOOL SIMULATION)                  ");
        log.info("================================================================================");

        // 2. Kịch bản 1: Gọi Tool với giao dịch hợp lệ (2,000,000 VND - Đủ số dư)
        log.info("\n--- [KỊCH BẢN 1] LLM Gọi Tool chuyển khoản 2,000,000 VND ---");
        TransferRequest validReq = new TransferRequest(
                "ACC_SENDER_888",
                "0071009998888",
                "VCB",
                new BigDecimal("2000000.00"),
                "Chuyen tien mua laptop"
        );
        TransferResponse res1 = bankTransferTool.apply(validReq);
        log.info("Kết quả phản hồi từ Tool: {}", res1);

        // 3. Kịch bản 2: Gọi Tool với số tiền vượt quá số dư (15,000,000 VND > 8,000,000 VND còn lại)
        log.info("\n--- [KỊCH BẢN 2] LLM Gọi Tool chuyển khoản 15,000,000 VND (Thiếu số dư) ---");
        TransferRequest overBalanceReq = new TransferRequest(
                "ACC_SENDER_888",
                "0071009998888",
                "TCB",
                new BigDecimal("15000000.00"),
                "Chuyen tien mua xe may"
        );
        TransferResponse res2 = bankTransferTool.apply(overBalanceReq);
        log.info("Kết quả phản hồi từ Tool: {}", res2);

        // 4. Kịch bản 3: Gọi Tool với dữ liệu không hợp lệ (Mã ngân hàng sai)
        log.info("\n--- [KỊCH BẢN 3] LLM Gọi Tool với dữ liệu không hợp lệ (BankCode rỗng) ---");
        TransferRequest invalidReq = new TransferRequest(
                "ACC_SENDER_888",
                "0071009998888",
                "",
                new BigDecimal("500000.00"),
                "Thanh toan hoa don"
        );
        TransferResponse res3 = bankTransferTool.apply(invalidReq);
        log.info("Kết quả phản hồi từ Tool: {}", res3);

        log.info("================================================================================");
        log.info("  KẾT THÚC DEMO BÀI 2 - SPRING AI FUNCTION BEAN ĐĂNG KÝ THÀNH CÔNG             ");
        log.info("================================================================================");
    }
}

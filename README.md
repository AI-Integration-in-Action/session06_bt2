RikkeiPay Assistant - BT2: Hiện Thực Hóa & Đăng Ký Spring AI Tool (Function Bean)

Phân hệ đăng ký Spring AI Tool dưới dạng a Spring Bean thực thi java.util.function.Function đại diện cho công cụ chuyển khoản ngân hàng Core Banking (bankTransferTool).

📌 Mục Tiêu Bài Tập
1. Triển khai Java Bean thực thi java.util.function.Function<TransferRequest, TransferResponse> đặt tên là bankTransferTool.
2. Giả lập nghiệp vụ Core Banking: Trừ tiền khi đủ số dư (mặc định 10,000,000 VND) và sinh transactionId ngẫu nhiên; trả về FAILED khi số dư không đủ hoặc dữ liệu lỗi.
3. Đính kèm annotation @Description cấu hình chi tiết thông tin metadata (mô tả công dụng và các tham số đầu vào) cho LLM (Function Calling).
4. Khởi động Spring Context và kiểm chứng Bean bankTransferTool đã đăng ký thành công làm một AI Tool.

---

📁 Cấu Trúc Thư Mục Dự Án
```text
BT2/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   └── java/
    │       └── com/
    │           └── rikkeisoft/
    │               └── rikkeipay/
    │                   ├── RikkeiPayBt2Application.java
    │                   ├── config/
    │                   │   └── BankTransferToolConfig.java
    │                   └── dto/
    │                       ├── TransactionStatus.java
    │                       ├── TransferRequest.java
    │                       └── TransferResponse.java
    └── test/
        └── java/
            └── com/
                └── rikkeisoft/
                    └── rikkeipay/
                        └── config/
                            └── BankTransferToolTest.java
```

---

🚀 Hướng Dẫn Biên Dịch & Chạy Dự Án

1. Chạy Spring Boot Test & Kiểm Chứng Khởi Tạo Bean
Sử dụng Maven để biên dịch và chạy bộ test tự động Spring Boot:
```bash
mvn clean test
```

2. Chạy Ứng Dụng Spring Boot
Chạy ứng dụng chính để xem log Spring Context khởi tạo Bean bankTransferTool và kết quả gọi Tool:
```bash
mvn spring-boot:run
```

---

🔗 Đóng Gói & Đẩy Lên GitHub
Để khởi tạo Git repository độc lập cho BT2 và nộp bài:
```bash
git init
git add .
git commit -m "feat(bt2): implement and register Spring AI Function Bean bankTransferTool with @Description metadata"
git branch -M main
git remote add origin <URL_REPOSITORY_GITHUB_CUA_BAN>
git push -u origin main
```

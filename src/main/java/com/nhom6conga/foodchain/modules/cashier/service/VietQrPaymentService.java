package com.nhom6conga.foodchain.modules.cashier.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class VietQrPaymentService {
    private static final String IMAGE_BASE_URL = "https://img.vietqr.io/image/";

    private final VietQrPaymentProperties properties;

    public VietQrPaymentService(VietQrPaymentProperties properties) {
        this.properties = properties;
    }

    public record PaymentQr(String imageUrl, String bankId, String accountNumber,
                            String accountName, boolean demoMode) {}

    public boolean isConfigured() {
        return properties.isConfigured();
    }

    public boolean isDemoMode() {
        return properties.isDemoMode();
    }

    public PaymentQr createPayment(String invoiceCode, BigDecimal amount) {
        if (!properties.isConfigured()) {
            throw new IllegalStateException(
                    "Chế độ chuyển khoản thật chưa được cấu hình tài khoản nhận tiền trong file .env.");
        }

        final long amountVnd;
        try {
            amountVnd = amount.setScale(0, RoundingMode.UNNECESSARY).longValueExact();
        } catch (ArithmeticException exception) {
            throw new IllegalArgumentException("Số tiền VietQR phải là số nguyên theo đơn vị đồng.");
        }
        if (amountVnd <= 0) {
            throw new IllegalArgumentException("Số tiền VietQR phải lớn hơn 0.");
        }

        if (properties.isDemoMode()) {
            return new PaymentQr(createDemoQr(invoiceCode, amountVnd), null, null, null, true);
        }

        String imageUrl = IMAGE_BASE_URL + properties.getBankId() + "-"
                + properties.getAccountNumber() + "-compact2.png?amount=" + amountVnd
                + "&addInfo=" + encode(invoiceCode)
                + "&accountName=" + encode(properties.getAccountName().trim());
        return new PaymentQr(imageUrl, properties.getBankId(),
                properties.getAccountNumber(), properties.getAccountName().trim(), false);
    }

    private String createDemoQr(String invoiceCode, long amountVnd) {
        String payload = "FOODCHAIN-DEMO|NOT-A-BANK-TRANSFER|invoice="
                + invoiceCode + "|amount=" + amountVnd;
        try {
            BitMatrix matrix = new QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, 280, 280);
            BufferedImage image = new BufferedImage(
                    matrix.getWidth(), matrix.getHeight(), BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < matrix.getHeight(); y++) {
                for (int x = 0; x < matrix.getWidth(); x++) {
                    image.setRGB(x, y, matrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF);
                }
            }
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            if (!ImageIO.write(image, "PNG", output)) {
                throw new IllegalStateException("Không thể tạo ảnh PNG cho QR demo.");
            }
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(output.toByteArray());
        } catch (WriterException | IOException exception) {
            throw new IllegalStateException("Không thể tạo mã QR mô phỏng.", exception);
        }
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}

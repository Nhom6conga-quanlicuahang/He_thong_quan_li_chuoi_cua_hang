package com.nhom6conga.foodchain.modules.cashier.service;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VietQrPaymentServiceTest {

    @Test
    void createsVietQrImageUrlWithInvoiceAmountAndAccount() {
        VietQrPaymentProperties properties = configuredProperties();
        VietQrPaymentService service = new VietQrPaymentService(properties);

        var qr = service.createPayment("HD-123", new BigDecimal("12000"));

        assertFalse(qr.demoMode());
        assertEquals("970422", qr.bankId());
        assertEquals("123456789", qr.accountNumber());
        assertEquals("NGUYEN VAN AN", qr.accountName());
        assertTrue(qr.imageUrl().startsWith(
                "https://img.vietqr.io/image/970422-123456789-compact2.png?"));
        assertTrue(qr.imageUrl().contains("amount=12000"));
        assertTrue(qr.imageUrl().contains("addInfo=HD-123"));
        assertTrue(qr.imageUrl().contains("accountName=NGUYEN+VAN+AN"));
    }

    @Test
    void createsLocalDemoQrWithInvoiceAndAmountWithoutBankCredentials() throws Exception {
        VietQrPaymentService service = new VietQrPaymentService(new VietQrPaymentProperties());

        var qr = service.createPayment("HD-123", new BigDecimal("12000"));

        assertTrue(qr.demoMode());
        assertTrue(qr.imageUrl().startsWith("data:image/png;base64,"));
        assertNull(qr.bankId());
        byte[] imageBytes = Base64.getDecoder().decode(qr.imageUrl().substring("data:image/png;base64,".length()));
        var image = ImageIO.read(new ByteArrayInputStream(imageBytes));
        int[] pixels = image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
        var bitmap = new BinaryBitmap(new HybridBinarizer(
                new RGBLuminanceSource(image.getWidth(), image.getHeight(), pixels)));
        var decoded = new MultiFormatReader().decode(bitmap);
        assertEquals("FOODCHAIN-DEMO|NOT-A-BANK-TRANSFER|invoice=HD-123|amount=12000", decoded.getText());
    }

    @Test
    void refusesToCreateRealTransferQrWhenBankAccountIsNotConfigured() {
        VietQrPaymentProperties properties = new VietQrPaymentProperties();
        properties.setMode(VietQrPaymentProperties.Mode.BANK_TRANSFER);
        VietQrPaymentService service = new VietQrPaymentService(properties);

        assertThrows(IllegalStateException.class,
                () -> service.createPayment("HD-123", new BigDecimal("12000")));
    }

    @Test
    void rejectsAmountsThatCannotBeRepresentedAsWholeDong() {
        VietQrPaymentService service = new VietQrPaymentService(configuredProperties());

        assertThrows(IllegalArgumentException.class,
                () -> service.createPayment("HD-123", new BigDecimal("12000.50")));
    }

    private VietQrPaymentProperties configuredProperties() {
        VietQrPaymentProperties properties = new VietQrPaymentProperties();
        properties.setMode(VietQrPaymentProperties.Mode.BANK_TRANSFER);
        properties.setBankId("970422");
        properties.setAccountNumber("123456789");
        properties.setAccountName("NGUYEN VAN AN");
        return properties;
    }
}

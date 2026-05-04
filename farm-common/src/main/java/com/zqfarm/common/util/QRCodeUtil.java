package com.zqfarm.common.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class QRCodeUtil {

    private static final int WIDTH = 300;
    private static final int HEIGHT = 300;
    private static final String FORMAT = "PNG";
    private static final String CHARSET = "UTF-8";

    private QRCodeUtil() {
    }

    public static byte[] generateQRCodeImage(String content) {
        return generateQRCodeImage(content, WIDTH, HEIGHT);
    }

    public static byte[] generateQRCodeImage(String content, int width, int height) {
        try {
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, CHARSET);
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.MARGIN, 1);

            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    content,
                    BarcodeFormat.QR_CODE,
                    width,
                    height,
                    hints
            );

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, FORMAT, outputStream);
            return outputStream.toByteArray();
        } catch (WriterException | IOException e) {
            log.error("生成二维码失败: {}", e.getMessage(), e);
            throw new RuntimeException("生成二维码失败", e);
        }
    }

    public static String generateQRCodeBase64(String content) {
        return generateQRCodeBase64(content, WIDTH, HEIGHT);
    }

    public static String generateQRCodeBase64(String content, int width, int height) {
        byte[] imageBytes = generateQRCodeImage(content, width, height);
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
    }

    public static String generateTraceQRCodeUrl(String traceCode, String baseUrl) {
        return baseUrl + "/api/trace/" + traceCode;
    }

    public static String generateTraceQRCodeContent(String traceCode, String baseUrl) {
        return baseUrl + "/trace/" + traceCode;
    }
}

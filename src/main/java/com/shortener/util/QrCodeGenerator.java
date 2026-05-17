package com.shortener.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
@Slf4j
public class QrCodeGenerator {

    @Value("${app.shortener.qr-code-path:./qr-codes}")
    private String qrCodePath;

    @Value("${app.shortener.base-url}")
    private String baseUrl;

    public String generateAndSave(
            String content,
            String shortCode
    ) {

        try {

            Path dir = Paths.get(qrCodePath);

            if (!Files.exists(dir)) {

                Files.createDirectories(dir);
            }

            Path filePath = dir.resolve(
                    shortCode + ".png"
            );

            QRCodeWriter writer = new QRCodeWriter();

            BitMatrix matrix = writer.encode(
                    content,
                    BarcodeFormat.QR_CODE,
                    300,
                    300
            );

            MatrixToImageWriter.writeToPath(
                    matrix,
                    "PNG",
                    filePath
            );

            // RETURN PUBLIC URL
            return baseUrl
                    + "/qr-codes/"
                    + shortCode
                    + ".png";

        } catch (Exception e) {

            log.error(
                    "QR generation failed: {}",
                    e.getMessage()
            );

            return null;
        }
    }
}
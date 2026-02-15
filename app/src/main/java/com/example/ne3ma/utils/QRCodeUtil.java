package com.example.ne3ma.utils;

import android.graphics.Bitmap;
import android.graphics.Color;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

/**
 * Utility class for QR code generation and validation.
 */
public class QRCodeUtil {

    private static final int QR_CODE_SIZE = 512;

    /**
     * Generate a QR code bitmap from a string.
     *
     * @param content The content to encode
     * @return Bitmap of the QR code, or null if generation fails
     */
    public static Bitmap generateQRCode(String content) {
        return generateQRCode(content, QR_CODE_SIZE);
    }

    /**
     * Generate a QR code bitmap with custom size.
     *
     * @param content The content to encode
     * @param size Size of the QR code in pixels
     * @return Bitmap of the QR code, or null if generation fails
     */
    public static Bitmap generateQRCode(String content, int size) {
        QRCodeWriter writer = new QRCodeWriter();
        try {
            BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size);

            Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565);
            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    bitmap.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            return bitmap;

        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Validate if a QR code content matches expected format.
     * Ne3ma QR codes start with "NE3MA-"
     *
     * @param content The scanned content
     * @return true if valid Ne3ma QR code
     */
    public static boolean isValidNe3maQRCode(String content) {
        return content != null && content.startsWith("NE3MA-");
    }

    /**
     * Extract order ID from QR code content.
     *
     * @param content The QR code content
     * @return The QR code string or null if invalid
     */
    public static String extractOrderCode(String content) {
        if (isValidNe3maQRCode(content)) {
            return content;
        }
        return null;
    }
}


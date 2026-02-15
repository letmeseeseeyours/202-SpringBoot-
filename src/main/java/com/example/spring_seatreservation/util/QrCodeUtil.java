package com.example.spring_seatreservation.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * 二维码工具类
 * 用于生成和解析二维码
 */
public class QrCodeUtil {

    /**
     * 生成二维码图片（Base64编码）
     * @param content 二维码内容
     * @param width 图片宽度（像素）
     * @param height 图片高度（像素）
     * @return Base64编码的图片字符串
     */
    public static String generateQrCodeBase64(String content, int width, int height) {
        try {
            // 设置二维码参数
            Map<EncodeHintType, Object> hints = new HashMap<>();
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.MARGIN, 1);

            // 生成二维码
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(content, BarcodeFormat.QR_CODE, width, height, hints);

            // 转换为BufferedImage
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = image.createGraphics();
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, width, height);
            graphics.setColor(Color.BLACK);

            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    if (bitMatrix.get(x, y)) {
                        graphics.fillRect(x, y, 1, 1);
                    }
                }
            }
            graphics.dispose();

            // 转换为Base64
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", outputStream);
            byte[] imageBytes = outputStream.toByteArray();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);

        } catch (WriterException | IOException e) {
            throw new RuntimeException("生成二维码失败", e);
        }
    }

    /**
     * 生成二维码图片（Base64编码）- 默认大小300x300
     * @param content 二维码内容
     * @return Base64编码的图片字符串
     */
    public static String generateQrCodeBase64(String content) {
        return generateQrCodeBase64(content, 300, 300);
    }

    /**
     * 生成签到二维码内容（URL格式，适合微信扫描）
     * 格式：http://your-domain/checkin?code=CHECKIN:recordId:timestamp:signature
     * @param recordId 预约记录ID
     * @param timestamp 时间戳
     * @param secret 签名密钥（用于验证）
     * @param baseUrl 前端基础URL（如：http://localhost:8080）
     * @return 二维码内容（URL）
     */
    public static String generateCheckInQrUrl(Long recordId, Long timestamp, String secret, String baseUrl) {
        try {
            String code = generateCheckInQrCode(recordId, timestamp, secret);
            return baseUrl + "/checkin?code=" + java.net.URLEncoder.encode(code, "UTF-8");
        } catch (java.io.UnsupportedEncodingException e) {
            throw new RuntimeException("URL编码失败", e);
        }
    }

    /**
     * 生成签到二维码内容（纯文本格式）
     * 格式：CHECKIN:recordId:timestamp:signature
     * @param recordId 预约记录ID
     * @param timestamp 时间戳
     * @param secret 签名密钥（用于验证）
     * @return 二维码内容
     */
    public static String generateCheckInQrCode(Long recordId, Long timestamp, String secret) {
        try {
            // 生成签名（简单MD5，实际项目中可以使用更安全的算法）
            String signContent = recordId + ":" + timestamp + ":" + secret;
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(signContent.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                sb.append(String.format("%02x", b));
            }
            String signature = sb.toString();
            
            return String.format("CHECKIN:%d:%d:%s", recordId, timestamp, signature);
        } catch (Exception e) {
            throw new RuntimeException("生成二维码内容失败", e);
        }
    }
}


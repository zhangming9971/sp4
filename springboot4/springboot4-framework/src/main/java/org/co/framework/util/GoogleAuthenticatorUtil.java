package org.co.framework.util;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorConfig;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;
import com.warrenstrange.googleauth.GoogleAuthenticatorQRGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Google Authenticator (2FA) 工具类
 * 基于TOTP（Time-based One-Time Password）算法
 * 
 * @author SpringBoot4
 * @since 1.0.0
 */
public class GoogleAuthenticatorUtil {
    
    private static final Logger log = LoggerFactory.getLogger(GoogleAuthenticatorUtil.class);
    
    private static final GoogleAuthenticator googleAuthenticator;
    
    static {
        // 配置Google Authenticator
        GoogleAuthenticatorConfig config = new GoogleAuthenticatorConfig.GoogleAuthenticatorConfigBuilder()
                .setTimeStepSizeInMillis(30000) // 30秒时间窗口
                .setWindowSize(3) // 允许前后3个时间窗口的验证码（容错）
                .build();
        
        googleAuthenticator = new GoogleAuthenticator(config);
    }
    
    /**
     * 生成2FA密钥
     * 
     * @return 密钥字符串
     */
    public static String generateSecretKey() {
        GoogleAuthenticatorKey key = googleAuthenticator.createCredentials();
        return key.getKey();
    }
    
    /**
     * 生成2FA密钥（带用户名和发行者信息，用于生成QR码）
     * 
     * @param username 用户名
     * @param issuer 发行者（应用名称）
     * @return 密钥信息（包含密钥和QR码URL）
     */
    public static Map<String, String> generateSecretKeyWithQR(String username, String issuer) {
        GoogleAuthenticatorKey key = googleAuthenticator.createCredentials();
        String secretKey = key.getKey();
        
        // 生成QR码URL
        String qrCodeUrl = GoogleAuthenticatorQRGenerator.getOtpAuthURL(issuer, username, key);
        
        Map<String, String> result = new HashMap<>();
        result.put("secretKey", secretKey);
        result.put("qrCodeUrl", qrCodeUrl);
        
        return result;
    }
    
    /**
     * 验证2FA验证码
     * 
     * @param secretKey 密钥
     * @param code 验证码
     * @return true-验证通过，false-验证失败
     */
    public static boolean verifyCode(String secretKey, int code) {
        if (secretKey == null || secretKey.trim().isEmpty()) {
            return false;
        }
        
        try {
            return googleAuthenticator.authorize(secretKey, code);
        } catch (Exception e) {
            log.warn("验证2FA验证码失败: error={}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 生成QR码图片（Base64编码）
     * 
     * @param qrCodeUrl QR码URL
     * @param width 图片宽度
     * @param height 图片高度
     * @return Base64编码的图片数据
     */
    public static String generateQRCodeBase64(String qrCodeUrl, int width, int height) {
        try {
            BufferedImage image = generateQRCodeImage(qrCodeUrl, width, height);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(image, "PNG", baos);
            byte[] imageBytes = baos.toByteArray();
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);
        } catch (Exception e) {
            log.error("生成QR码失败: error={}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 生成QR码图片
     * 
     * @param qrCodeUrl QR码URL
     * @param width 图片宽度
     * @param height 图片高度
     * @return BufferedImage
     */
    private static BufferedImage generateQRCodeImage(String qrCodeUrl, int width, int height) throws WriterException {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.MARGIN, 1);
        
        QRCodeWriter qrCodeWriter = new QRCodeWriter();
        BitMatrix bitMatrix = qrCodeWriter.encode(qrCodeUrl, BarcodeFormat.QR_CODE, width, height, hints);
        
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
        return image;
    }
    
    /**
     * 生成备用验证码（用于紧急情况）
     * 
     * @param count 生成数量
     * @return 备用验证码列表
     */
    public static java.util.List<String> generateBackupCodes(int count) {
        java.util.List<String> codes = new java.util.ArrayList<>();
        java.util.Random random = new java.util.Random();
        
        for (int i = 0; i < count; i++) {
            // 生成8位数字验证码
            int code = 10000000 + random.nextInt(90000000);
            codes.add(String.valueOf(code));
        }
        
        return codes;
    }
    
    /**
     * 验证备用验证码
     * 
     * @param backupCodes 备用验证码列表（JSON格式）
     * @param code 要验证的验证码
     * @return 验证后的备用验证码列表（JSON格式，已移除使用的验证码）
     */
    public static String verifyBackupCode(String backupCodes, String code) {
        if (backupCodes == null || backupCodes.trim().isEmpty()) {
            return backupCodes;
        }
        
        try {
            com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();
            java.util.List<String> codes = objectMapper.readValue(backupCodes, 
                    new com.fasterxml.jackson.core.type.TypeReference<java.util.List<String>>() {});
            
            if (codes.contains(code)) {
                codes.remove(code);
                return objectMapper.writeValueAsString(codes);
            }
            
            return backupCodes;
        } catch (Exception e) {
            log.warn("验证备用验证码失败: error={}", e.getMessage());
            return backupCodes;
        }
    }
}


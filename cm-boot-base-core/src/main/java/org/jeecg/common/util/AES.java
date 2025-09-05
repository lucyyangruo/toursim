package org.jeecg.common.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.commons.codec.binary.Hex;
import org.apache.commons.lang3.StringUtils;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;

public class AES {
    // 秘钥设置16位
    public static final String SECRET_KEY = "abcdeg123456!#$%";
    // 加密方式
    private static final String AES_TYPE = "AES";
    // 秘钥最大长度16位
    private static final int BYTE_LENGTH = 16;

    private static final Logger logger = LoggerFactory.getLogger(AES.class);

    /**
     * 加密AES
     *
     * @param value 字符串
     * @param key   秘钥
     * @return String
     */
    private static String encryptAES(String key, String value) {
        try {
            byte[] keyBytes = Arrays.copyOf(key.getBytes(StandardCharsets.US_ASCII), BYTE_LENGTH);
            SecretKey keyStr = new SecretKeySpec(keyBytes, AES_TYPE);
            Cipher cipher = Cipher.getInstance(AES_TYPE);
            cipher.init(Cipher.ENCRYPT_MODE, keyStr);
            byte[] cleartext = value.getBytes(StandardCharsets.UTF_8);
            byte[] ciphertextBytes = cipher.doFinal(cleartext);
            return new String(Hex.encodeHex(ciphertextBytes)).toUpperCase();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return null;
    }

    /**
     * 解密AES
     *
     * @param encrypted 字符串
     * @param key       秘钥
     * @return String
     */
    private static String decryptAES(String key, String encrypted) {
        try {
            byte[] keyBytes = Arrays.copyOf(key.getBytes(StandardCharsets.US_ASCII), BYTE_LENGTH);
            SecretKey keyStr = new SecretKeySpec(keyBytes, AES_TYPE);
            Cipher cipher = Cipher.getInstance(AES_TYPE);
            cipher.init(Cipher.DECRYPT_MODE, keyStr);
            byte[] content = Hex.decodeHex(encrypted.toCharArray());
            byte[] ciphertextBytes = cipher.doFinal(content);
            return new String(ciphertextBytes);
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * 加密
     *
     * @param value 字符串
     * @param pwd   秘钥
     * @return String
     */
    public static String encryptValue(String value, String pwd) {
        return StringUtils.isEmpty(value) ? null : encryptAES(pwd, value.trim());
    }

    /**
     * 解密
     *
     * @param value 字符串
     * @param pwd   秘钥
     * @return String
     */
    public static String decryptValue(String value, String pwd) {
        if (StringUtils.isEmpty(value)) {
            return null;
        }
        // 检查是否是有效的十六进制字符串
        if (!isHex(value)) {
            logger.error("输入的字符串不是有效的十六进制字符串，无法解密。");
            return null;
        }
        try {
            String decryptedValue = decryptAES(pwd, value.toLowerCase());
            return StringUtils.isEmpty(decryptedValue) ? value : decryptedValue;
        } catch (Exception ex) {
            logger.error("解密过程中发生错误:" + ex.getMessage());
            return null;
        }
    }

    /**
     * 检查字符串是否是有效的十六进制字符串
     *
     * @param str 输入字符串
     * @return 是否是有效的十六进制字符串
     */
    private static boolean isHex(String str) {
        return str.matches("[0-9a-fA-F]+");
    }

    /**
     * main方法
     *
     * @param args 参数
     */
    public static void main(String[] args) {
        // 加密测试
        String encryptValue = encryptValue("16603434939", SECRET_KEY);
        System.out.println("加密结果：" + encryptValue);

        // 解密测试
        String decryptValue = decryptValue(encryptValue, SECRET_KEY);
        System.out.println("解密结果：" + decryptValue);

    }
}
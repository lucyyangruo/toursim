package org.jeecg.tickets.utils.safe;

import org.apache.commons.codec.binary.Base32;
import org.apache.commons.lang3.RandomStringUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;

/**
 * Time-based One-Time Password
 */
public class TOTP {
    private static final Integer TIME_STEP = 30;
    private static final Integer OTP_LENGTH = 6;

    public static String generateOTP(String secretKey) {
        long timeIndex = Instant.now().getEpochSecond() / TIME_STEP;
        Base32 base32 = new Base32();
        byte[] bytes = base32.decode(secretKey);
        byte[] timeBytes = ByteBuffer.allocate(8).putLong(timeIndex).array();

        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            SecretKeySpec secretKeySpec = new SecretKeySpec(bytes, "HmacSHA1");
            mac.init(secretKeySpec);
            byte[] digest = mac.doFinal(timeBytes);
            int index = digest[digest.length - 1] & 0x0F;
            int binary = (digest[index] & 0x7F) << 24 | digest[index + 1] & 0xFF << 16 | digest[index + 2] & 0xFF << 8 | digest[index + 3] & 0xFF;

            int otp = binary % (int) Math.pow(10, OTP_LENGTH);
            return String.format("%0" + OTP_LENGTH + "d", otp);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new RuntimeException(e);
        }
    }

    public static String generateSecretKey() {
        Base32 base32 = new Base32();
        return base32.encodeAsString(RandomStringUtils.randomAlphanumeric(20).getBytes());
    }
    public static String generateSecretKey(String secretCode) {
        Base32 base32 = new Base32();
        return base32.encodeAsString(secretCode.getBytes());
    }
}

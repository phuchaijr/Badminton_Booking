package com.phuchai.badmintonbooking.common.util;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Sinh mật khẩu tạm ngẫu nhiên bằng SecureRandom, luôn có chữ hoa, chữ thường và số.
 */
public final class PasswordGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    // Bỏ các ký tự dễ nhầm: 0 O 1 l I
    private static final String UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijkmnopqrstuvwxyz";
    private static final String DIGITS = "23456789";
    private static final String ALL = UPPER + LOWER + DIGITS;

    private PasswordGenerator() {
    }

    public static String generate(int length) {
        if (length < 8) {
            throw new IllegalArgumentException("Độ dài mật khẩu tối thiểu là 8");
        }
        List<Character> chars = new ArrayList<>(length);
        chars.add(pick(UPPER));
        chars.add(pick(LOWER));
        chars.add(pick(DIGITS));
        for (int i = 3; i < length; i++) {
            chars.add(pick(ALL));
        }
        Collections.shuffle(chars, RANDOM);

        StringBuilder sb = new StringBuilder(length);
        chars.forEach(sb::append);
        return sb.toString();
    }

    private static char pick(String source) {
        return source.charAt(RANDOM.nextInt(source.length()));
    }
}

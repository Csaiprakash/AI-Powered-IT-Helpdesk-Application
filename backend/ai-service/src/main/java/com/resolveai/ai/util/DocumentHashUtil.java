package com.resolveai.ai.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.UUID;

public final class DocumentHashUtil {

    private DocumentHashUtil() {
    }

    public static String generateHash(String input) {

        try {
            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hashBytes = digest.digest(
                    input.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hashBytes);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable", e);
        }
    }

    public static String generateDocumentId(String hash) {

        return UUID.nameUUIDFromBytes(
                hash.getBytes(StandardCharsets.UTF_8))
                .toString();
    }
}
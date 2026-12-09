package br.com.medtechprev.api.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class SHA256GeneratorUtil {

    private SHA256GeneratorUtil() {
    }

    public static String gerarHashSha256(String patrimonio, String matricula, String timestamp) {
        String rawContent = patrimonio + ":" + matricula + ":" + timestamp;
        return gerarHashSha256(rawContent);
    }

    public static String gerarHashSha256(String conteudo) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(conteudo.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder(2 * hashBytes.length);
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return "hash_default_" + System.currentTimeMillis();
        }
    }
}

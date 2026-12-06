package tn.fss.uniride.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Hachage des mots de passe avec SHA-256 + sel aléatoire (classes standard de Java, aucune librairie).
 * Format stocké en base : "selBase64:hashBase64". Le mot de passe n'est jamais stocké en clair.
 */
public final class MotDePasseUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private MotDePasseUtil() { }

    public static String hacher(String motDePasse) {
        byte[] sel = new byte[16];
        RANDOM.nextBytes(sel);
        return Base64.getEncoder().encodeToString(sel) + ":" + sha256(sel, motDePasse);
    }

    public static boolean verifier(String motDePasse, String stocke) {
        if (motDePasse == null || stocke == null || !stocke.contains(":")) {
            return false;
        }
        String[] parties = stocke.split(":", 2);
        byte[] sel = Base64.getDecoder().decode(parties[0]);
        return MessageDigest.isEqual(sha256(sel, motDePasse).getBytes(StandardCharsets.UTF_8),
                parties[1].getBytes(StandardCharsets.UTF_8));
    }

    private static String sha256(byte[] sel, String motDePasse) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(sel);
            return Base64.getEncoder().encodeToString(md.digest(motDePasse.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}

package com.lacompetencia.trackbit.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/** Crea y verifica contraseñas con PBKDF2. */
public final class PasswordHasher {
    private static final int ITERACIONES = 120_000;
    private PasswordHasher() {}

    public static String hash(char[] password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] hash = pbkdf2(password, salt, ITERACIONES);
        return ITERACIONES + "$" + Base64.getEncoder().encodeToString(salt) + "$" + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verify(char[] password, String almacenado) {
        try {
            String[] partes = almacenado.split("\\$");
            int iteraciones = Integer.parseInt(partes[0]);
            byte[] salt = Base64.getDecoder().decode(partes[1]);
            byte[] esperado = Base64.getDecoder().decode(partes[2]);
            byte[] actual = pbkdf2(password, salt, iteraciones);
            return MessageDigest.isEqual(actual, esperado);
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iteraciones) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iteraciones, 256);
            byte[] result = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword();
            return result;
        } catch (Exception ex) {
            throw new IllegalStateException("No se ha podido procesar la contraseña", ex);
        }
    }
}

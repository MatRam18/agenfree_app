
package com.example.agenfree.database;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.KeyStore;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class SessionManager {

    private static final String PREF_NAME = "agenfree_session";
    private static final String KEY_ALIAS = "agenfree_session_key";
    private static final String SESSION_KEY = "encrypted_session";

    // Obtém ou cria a chave de criptografia no Android Keystore.
    private static SecretKey getSecretKey() throws Exception {

        KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
        keyStore.load(null);

        if (keyStore.containsAlias(KEY_ALIAS)) {
            return (SecretKey) keyStore.getKey(KEY_ALIAS, null);
        }

        KeyGenerator keyGenerator = KeyGenerator.getInstance(
                KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore"
        );

        keyGenerator.init(
                new KeyGenParameterSpec.Builder(
                        KEY_ALIAS,
                        KeyProperties.PURPOSE_ENCRYPT |
                                KeyProperties.PURPOSE_DECRYPT
                )
                        .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                        .setEncryptionPaddings(
                                KeyProperties.ENCRYPTION_PADDING_NONE
                        )
                        .setRandomizedEncryptionRequired(true)
                        .build()
        );

        return keyGenerator.generateKey();
    }

    // Criptografa e armazena os tokens.
    public static void saveSession(
            Context context,
            String accessToken,
            String refreshToken
    ) throws Exception {

        JSONObject session = new JSONObject();

        session.put("access_token", accessToken);
        session.put("refresh_token", refreshToken);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey());

        byte[] encrypted = cipher.doFinal(
                session.toString().getBytes(StandardCharsets.UTF_8)
        );

        byte[] iv = cipher.getIV();

        String encryptedData = Base64.encodeToString(
                encrypted,
                Base64.NO_WRAP
        );

        String ivData = Base64.encodeToString(
                iv,
                Base64.NO_WRAP
        );

        SharedPreferences preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );

        preferences.edit()
                .putString(SESSION_KEY, ivData + ":" + encryptedData)
                .apply();
    }

    // Recupera e descriptografa a sessão.
    public static JSONObject getSession(Context context) throws Exception {

        SharedPreferences preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );

        String storedData = preferences.getString(SESSION_KEY, null);

        if (storedData == null) {
            return null;
        }

        String[] parts = storedData.split(":", 2);

        if (parts.length != 2) {
            return null;
        }

        byte[] iv = Base64.decode(parts[0], Base64.NO_WRAP);
        byte[] encrypted = Base64.decode(parts[1], Base64.NO_WRAP);

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");

        cipher.init(
                Cipher.DECRYPT_MODE,
                getSecretKey(),
                new GCMParameterSpec(128, iv)
        );

        byte[] decrypted = cipher.doFinal(encrypted);

        return new JSONObject(
                new String(decrypted, StandardCharsets.UTF_8)
        );
    }

    // Recupera somente o Access Token.
    public static String getAccessToken(Context context) throws Exception {

        JSONObject session = getSession(context);

        return session != null
                ? session.getString("access_token")
                : null;
    }

    // Remove a sessão armazenada.
    public static void clearSession(Context context) {

        SharedPreferences preferences = context.getSharedPreferences(
                PREF_NAME,
                Context.MODE_PRIVATE
        );

        preferences.edit().clear().apply();

        try {
            KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
            keyStore.load(null);
            keyStore.deleteEntry(KEY_ALIAS);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

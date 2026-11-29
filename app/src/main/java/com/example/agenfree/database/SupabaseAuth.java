package com.example.agenfree.database;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SupabaseAuth {

    private static final OkHttpClient client = new OkHttpClient();

    private static final MediaType JSON = MediaType.parse("application/json; charset=utf-8");

    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface AuthCallback {
        void onSuccess(JSONObject response);
        void onError(String error);
    }

    // CADASTRO
    public static void signUp( String email, String password, AuthCallback callback) {

        try {

            JSONObject json = new JSONObject();

            json.put("email", email);
            json.put("password", password);
            executeRequest("/auth/v1/signup", json, callback);

        } catch (Exception e) {

            callback.onError(e.getMessage());

        }
    }

    // LOGIN
    public static void signIn(String email, String password, AuthCallback callback) {

        try {

            JSONObject json = new JSONObject();
            json.put("email", email);
            json.put("password", password);
            executeRequest("/auth/v1/token?grant_type=password", json, callback);

        } catch (Exception e) {

            callback.onError(e.getMessage());

        }
    }

    // REQUISIÇÃO HTTP
    private static void executeRequest(
            String endpoint,
            JSONObject json,
            AuthCallback callback
    ) {

        RequestBody body = RequestBody.create(JSON, json.toString());

        Request request = new Request.Builder()
                .url(SupabaseConfig.SUPABASE_URL + endpoint)
                .addHeader("apikey", SupabaseConfig.SUPABASE_KEY)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override
            public void onFailure(
                    Call call,
                    IOException e
            ) {

                mainHandler.post(() -> callback.onError("Erro de conexão: " + e.getMessage()));
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                String responseBody = "";

                if (response.body() != null) {
                    responseBody = response.body().string();
                }

                final String result = responseBody;
                final boolean success = response.isSuccessful();

                mainHandler.post(() -> {

                    try {

                        JSONObject jsonResponse =
                                new JSONObject(result);

                        if (success) {

                            callback.onSuccess(jsonResponse);

                        } else {

                            String error = jsonResponse.optString(
                                    "msg",
                                    jsonResponse.optString(
                                            "message",
                                            jsonResponse.optString(
                                                    "error_description",
                                                    "Erro na autenticação."
                                            )
                                    )
                            );

                            callback.onError(error);
                        }

                    } catch (Exception e) {

                        callback.onError(
                                "Não foi possível interpretar a resposta."
                        );

                    }

                });

                response.close();
            }
        });
    }
}

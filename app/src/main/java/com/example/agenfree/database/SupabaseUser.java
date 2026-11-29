
package com.example.agenfree.database;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SupabaseUser {

    private static final OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    // Interface para retornar os resultados das operações
    public interface UserCallback {
        void onSuccess(JSONObject user);
        void onError(String error);
    }

    public interface OperationCallback {
        void onSuccess();
        void onError(String error);
    }


    // ==========================================
    // CREATE - Criar os dados do usuário
    // ==========================================

    public static void createUser(
            Context context,
            String nome,
            String sobrenome,
            String telefone,
            String tipoUsuario,
            OperationCallback callback
    ) {

        try {

            String token = SessionManager.getAccessToken(context);

            if (token == null) {
                mainHandler.post(() -> callback.onError("Sessão não encontrada."));
                return;
            }

            // Recupera o ID do usuário autenticado
            Request authRequest = new Request.Builder()
                    .url(SupabaseConfig.SUPABASE_URL + "/auth/v1/user")
                    .get()
                    .addHeader("apikey", SupabaseConfig.SUPABASE_KEY)
                    .addHeader("Authorization", "Bearer " + token)
                    .build();

            client.newCall(authRequest).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, IOException e) {
                    mainHandler.post(() -> callback.onError(e.getMessage()));
                }

                @Override
                public void onResponse(Call call, Response response)
                        throws IOException {

                    String result = response.body() != null
                            ? response.body().string()
                            : "";

                    response.close();

                    if (!response.isSuccessful()) {
                        mainHandler.post(() -> callback.onError("Erro na autenticação: " + result));
                        return;
                    }

                    try {

                        JSONObject authUser = new JSONObject(result);
                        String userId = authUser.getString("id");

                        // Dados do usuário a serem inseridos
                        JSONObject json = new JSONObject();

                        json.put("id", userId);
                        json.put("nome", nome);
                        json.put("sobrenome", sobrenome);
                        json.put("telefone", telefone);
                        json.put("tipo_usuario", tipoUsuario);

                        RequestBody body = RequestBody.create(
                                json.toString(),
                                JSON
                        );

                        String url = SupabaseConfig.SUPABASE_URL + "/rest/v1/usuarios";

                        Request request = new Request.Builder()
                                .url(url)
                                .post(body)
                                .addHeader("apikey", SupabaseConfig.SUPABASE_KEY)
                                .addHeader("Authorization", "Bearer " + token)
                                .addHeader("Content-Type", "application/json")
                                .addHeader("Prefer", "return=minimal,resolution=merge-duplicates")
                                .build();

                        client.newCall(request).enqueue(new Callback() {

                            @Override
                            public void onFailure(Call call, IOException e) {
                                mainHandler.post(() -> callback.onError(e.getMessage()));
                            }

                            @Override
                            public void onResponse(Call call, Response response)
                                    throws IOException {

                                String result = response.body() != null
                                        ? response.body().string()
                                        : "";

                                boolean success = response.isSuccessful();

                                response.close();

                                if (success) {
                                    mainHandler.post(callback::onSuccess);
                                } else {
                                    mainHandler.post(() -> callback.onError(result));
                                }
                            }
                        });

                    } catch (Exception e) {
                        mainHandler.post(() -> callback.onError(e.getMessage()));
                    }
                }
            });

        } catch (Exception e) {
            mainHandler.post(() -> callback.onError(e.getMessage()));
        }
    }


    // ==========================================
    // READ - Buscar os dados do usuário
    // ==========================================

    public static void getUser(Context context, UserCallback callback) {

        try {
            String token = SessionManager.getAccessToken(context);
            if (token == null) {
                callback.onError("Sessão não encontrada.");
                return;
            }

            // Recupera o ID do usuário autenticado
            JSONObject session = SessionManager.getSession(context);

            // O ID vem do endpoint de autenticação do Supabase
            Request authRequest = new Request.Builder()
                    .url(SupabaseConfig.SUPABASE_URL + "/auth/v1/user")
                    .get()
                    .addHeader("apikey", SupabaseConfig.SUPABASE_KEY)
                    .addHeader("Authorization", "Bearer " + token)
                    .build();

            client.newCall(authRequest).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onError(e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response)
                        throws IOException {

                    String result = response.body() != null
                            ? response.body().string()
                            : "";

                    response.close();

                    if (!response.isSuccessful()) {
                        callback.onError("Erro na autenticação: " + result);
                        return;
                    }

                    try {

                        JSONObject authUser = new JSONObject(result);
                        String userId = authUser.getString("id");

                        String url = SupabaseConfig.SUPABASE_URL
                                + "/rest/v1/usuarios"
                                + "?select=id,nome,sobrenome,telefone,tipo_usuario"
                                + "&id=eq."
                                + URLEncoder.encode(userId, "UTF-8");

                        Request request = new Request.Builder()
                                .url(url)
                                .get()
                                .addHeader("apikey", SupabaseConfig.SUPABASE_KEY)
                                .addHeader("Authorization", "Bearer " + token)
                                .build();

                        client.newCall(request).enqueue(new Callback() {

                            @Override
                            public void onFailure(Call call, IOException e) {
                                callback.onError(e.getMessage());
                            }

                            @Override
                            public void onResponse(Call call, Response response)
                                    throws IOException {

                                String result = response.body() != null
                                        ? response.body().string()
                                        : "";

                                response.close();

                                if (!response.isSuccessful()) {
                                    callback.onError(result);
                                    return;
                                }

                                try {
                                    JSONArray users = new JSONArray(result);
                                    if (users.length() == 0) {
                                        callback.onError("Usuário não encontrado.");
                                        return;
                                    }
                                    callback.onSuccess(users.getJSONObject(0));
                                } catch (Exception e) {
                                    callback.onError(e.getMessage());
                                }
                            }
                        });
                    } catch (Exception e) {
                        callback.onError(e.getMessage());
                    }
                }
            });

        } catch (Exception e) {
            callback.onError(e.getMessage());
        }
    }


    // ==========================================
    // UPDATE - Atualizar os dados do usuário
    // ==========================================

    public static void updateUser(
            Context context,
            String nome,
            String sobrenome,
            String telefone,
            String tipoUsuario,
            OperationCallback callback
    ) {

        try {

            String token = SessionManager.getAccessToken(context);

            if (token == null) {
                callback.onError("Sessão não encontrada.");
                return;
            }

            // Recupera o ID do usuário autenticado
            Request authRequest = new Request.Builder()
                    .url(SupabaseConfig.SUPABASE_URL + "/auth/v1/user")
                    .get()
                    .addHeader("apikey", SupabaseConfig.SUPABASE_KEY)
                    .addHeader("Authorization", "Bearer " + token)
                    .build();

            client.newCall(authRequest).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onError(e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response)
                        throws IOException {

                    String result = response.body() != null
                            ? response.body().string()
                            : "";

                    response.close();

                    if (!response.isSuccessful()) {
                        callback.onError(result);
                        return;
                    }

                    try {

                        JSONObject authUser = new JSONObject(result);
                        String userId = authUser.getString("id");

                        // Dados que serão atualizados
                        JSONObject json = new JSONObject();

                        json.put("nome", nome);
                        json.put("sobrenome", sobrenome);
                        json.put("telefone", telefone);
                        json.put("tipo_usuario", tipoUsuario);

                        RequestBody body = RequestBody.create(
                                json.toString(),
                                JSON
                        );

                        String url = SupabaseConfig.SUPABASE_URL
                                + "/rest/v1/usuarios?id=eq."
                                + URLEncoder.encode(userId, "UTF-8");

                        Request request = new Request.Builder()
                                .url(url)
                                .patch(body)
                                .addHeader("apikey", SupabaseConfig.SUPABASE_KEY)
                                .addHeader("Authorization", "Bearer " + token)
                                .addHeader("Content-Type", "application/json")
                                .addHeader("Prefer", "return=minimal")
                                .build();

                        client.newCall(request).enqueue(new Callback() {

                            @Override
                            public void onFailure(Call call, IOException e) {
                                callback.onError(e.getMessage());
                            }

                            @Override
                            public void onResponse(Call call, Response response)
                                    throws IOException {

                                String result = response.body() != null
                                        ? response.body().string()
                                        : "";

                                boolean success = response.isSuccessful();

                                response.close();

                                if (success) {
                                    callback.onSuccess();
                                } else {
                                    callback.onError(result);
                                }
                            }
                        });

                    } catch (Exception e) {
                        callback.onError(e.getMessage());
                    }
                }
            });

        } catch (Exception e) {
            callback.onError(e.getMessage());
        }
    }


    // ==========================================
    // DELETE - Excluir o usuário
    // ==========================================

    public static void deleteUser(
            Context context,
            OperationCallback callback
    ) {

        try {

            String token = SessionManager.getAccessToken(context);

            if (token == null) {
                callback.onError("Sessão não encontrada.");
                return;
            }

            // Recupera o ID do usuário autenticado
            Request authRequest = new Request.Builder()
                    .url(SupabaseConfig.SUPABASE_URL + "/auth/v1/user")
                    .get()
                    .addHeader("apikey", SupabaseConfig.SUPABASE_KEY)
                    .addHeader("Authorization", "Bearer " + token)
                    .build();

            client.newCall(authRequest).enqueue(new Callback() {

                @Override
                public void onFailure(Call call, IOException e) {
                    callback.onError(e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response)
                        throws IOException {

                    String result = response.body() != null
                            ? response.body().string()
                            : "";

                    response.close();

                    if (!response.isSuccessful()) {
                        callback.onError(result);
                        return;
                    }

                    try {

                        JSONObject authUser = new JSONObject(result);
                        String userId = authUser.getString("id");

                        String url = SupabaseConfig.SUPABASE_URL
                                + "/rest/v1/usuarios?id=eq."
                                + URLEncoder.encode(userId, "UTF-8");

                        Request request = new Request.Builder()
                                .url(url)
                                .delete()
                                .addHeader("apikey", SupabaseConfig.SUPABASE_KEY)
                                .addHeader("Authorization", "Bearer " + token)
                                .build();

                        client.newCall(request).enqueue(new Callback() {

                            @Override
                            public void onFailure(Call call, IOException e) {
                                callback.onError(e.getMessage());
                            }

                            @Override
                            public void onResponse(Call call, Response response)
                                    throws IOException {

                                String result = response.body() != null
                                        ? response.body().string()
                                        : "";

                                boolean success = response.isSuccessful();

                                response.close();

                                if (success) {
                                    callback.onSuccess();
                                } else {
                                    callback.onError(result);
                                }
                            }
                        });

                    } catch (Exception e) {
                        callback.onError(e.getMessage());
                    }
                }
            });

        } catch (Exception e) {
            callback.onError(e.getMessage());
        }
    }
}

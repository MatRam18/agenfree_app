package com.example.agenfree.database;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URLEncoder;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class SupabaseFreelancer {

    private static final OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    // Interface para retornar os resultados das operações com perfil de freelancer
    public interface FreelancerCallback {
        void onSuccess(JSONObject freelancer);
        void onError(String error);
    }

    public interface OperationCallback {
        void onSuccess();
        void onError(String error);
    }


    // ==========================================
    // CREATE - Criar o perfil do freelancer
    // ==========================================

    public static void createFreelancer(
            Context context,
            String descricao,
            String cidade,
            String estado,
            int anosExperiencia,
            String instagram,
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
                        callback.onError("Erro na autenticação: " + result);
                        return;
                    }

                    try {

                        JSONObject authUser = new JSONObject(result);
                        String userId = authUser.getString("id");

                        // Dados do perfil do freelancer a serem inseridos
                        JSONObject json = new JSONObject();

                        json.put("id", userId);
                        json.put("descricao", descricao);
                        json.put("cidade", cidade);
                        json.put("estado", estado);
                        json.put("anos_experiencia", anosExperiencia);
                        json.put("instagram", instagram);

                        RequestBody body = RequestBody.create(
                                json.toString(),
                                JSON
                        );

                        String url = SupabaseConfig.SUPABASE_URL + "/rest/v1/perfis_freelancers";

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

    public static void createFreelancer(
            Context context,
            String descricao,
            String cidade,
            String estado,
            String anosExperiencia,
            String instagram,
            OperationCallback callback
    ) {
        int anos = 0;
        try {
            if (anosExperiencia != null && !anosExperiencia.trim().isEmpty()) {
                anos = Integer.parseInt(anosExperiencia.trim());
            }
        } catch (NumberFormatException ignored) {}
        createFreelancer(context, descricao, cidade, estado, anos, instagram, callback);
    }


    // ==========================================
    // READ - Buscar os dados do perfil do freelancer
    // ==========================================

    public static void getFreelancer(Context context, FreelancerCallback callback) {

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
                        callback.onError("Erro na autenticação: " + result);
                        return;
                    }

                    try {

                        JSONObject authUser = new JSONObject(result);
                        String userId = authUser.getString("id");

                        String url = SupabaseConfig.SUPABASE_URL
                                + "/rest/v1/perfis_freelancers"
                                + "?select=id,descricao,cidade,estado,anos_experiencia,instagram"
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
                                    JSONArray freelancers = new JSONArray(result);
                                    if (freelancers.length() == 0) {
                                        callback.onError("Perfil de freelancer não encontrado.");
                                        return;
                                    }
                                    callback.onSuccess(freelancers.getJSONObject(0));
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
    // UPDATE - Atualizar os dados do perfil do freelancer
    // ==========================================

    public static void updateFreelancer(
            Context context,
            String descricao,
            String cidade,
            String estado,
            int anosExperiencia,
            String instagram,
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

                        json.put("descricao", descricao);
                        json.put("cidade", cidade);
                        json.put("estado", estado);
                        json.put("anos_experiencia", anosExperiencia);
                        json.put("instagram", instagram);

                        RequestBody body = RequestBody.create(
                                json.toString(),
                                JSON
                        );

                        String url = SupabaseConfig.SUPABASE_URL
                                + "/rest/v1/perfis_freelancers?id=eq."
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

    public static void updateFreelancer(
            Context context,
            String descricao,
            String cidade,
            String estado,
            String anosExperiencia,
            String instagram,
            OperationCallback callback
    ) {
        int anos = 0;
        try {
            if (anosExperiencia != null && !anosExperiencia.trim().isEmpty()) {
                anos = Integer.parseInt(anosExperiencia.trim());
            }
        } catch (NumberFormatException ignored) {}
        updateFreelancer(context, descricao, cidade, estado, anos, instagram, callback);
    }


    // ==========================================
    // DELETE - Excluir o perfil do freelancer
    // ==========================================

    public static void deleteFreelancer(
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
                                + "/rest/v1/perfis_freelancers?id=eq."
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

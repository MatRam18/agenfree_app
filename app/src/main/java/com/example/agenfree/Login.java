package com.example.agenfree;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.agenfree.database.SupabaseAuth;
import com.example.agenfree.databinding.ActivityLoginBinding;
import com.example.agenfree.database.SessionManager;

import org.json.JSONObject;

public class Login extends AppCompatActivity {

    private ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.loginBtn.setOnClickListener(v -> {
            String email = binding.emailEditText.getText() != null ? binding.emailEditText.getText().toString().trim() : "";
            String senha = binding.passwordEditText.getText() != null ? binding.passwordEditText.getText().toString().trim() : "";

            if (email.isEmpty()) {
                binding.emailEditText.setError("Informe o e-mail");
                binding.emailEditText.requestFocus();
                return;
            }

            if (senha.isEmpty()) {
                binding.passwordEditText.setError("Informe a senha");
                binding.passwordEditText.requestFocus();
                return;
            }

            // Desabilita o botão durante a requisição para evitar múltiplos cliques
            binding.loginBtn.setEnabled(false);

            SupabaseAuth.signIn(email, senha, new SupabaseAuth.AuthCallback() {
                @Override
                public void onSuccess(JSONObject response) {
                    try {

                        // Recupera os tokens enviados pelo Supabase
                        String accessToken = response.getString("access_token");
                        String refreshToken = response.getString("refresh_token");

                        // Armazena os tokens criptografados no dispositivo
                        SessionManager.saveSession(
                                Login.this,
                                accessToken,
                                refreshToken
                        );

                        binding.loginBtn.setEnabled(true);

                        Toast.makeText(
                                Login.this,
                                "Login realizado com sucesso!",
                                Toast.LENGTH_SHORT
                        ).show();

                        // Redireciona para a tela principal
                        Intent intent = new Intent(Login.this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } catch (Exception e) {
                        binding.loginBtn.setEnabled(true);
                        Toast.makeText(Login.this, "Erro no login: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onError(String error) {
                    binding.loginBtn.setEnabled(true);
                    Toast.makeText(Login.this, "Erro no login: " + error, Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}
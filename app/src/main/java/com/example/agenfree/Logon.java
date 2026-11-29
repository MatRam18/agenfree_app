package com.example.agenfree;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import android.view.View;
import android.graphics.Color;
import android.content.res.ColorStateList;
import android.widget.Toast;

import com.example.agenfree.database.SessionManager;
import com.example.agenfree.database.SupabaseAuth;
import com.example.agenfree.database.SupabaseFreelancer;
import com.example.agenfree.database.SupabaseUser;
import com.example.agenfree.databinding.ActivityLogonBinding;

import org.json.JSONObject;

public class Logon extends AppCompatActivity {

    private ActivityLogonBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityLogonBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.userTypeGroup.addOnButtonCheckedListener(
                (group, checkedId, isChecked) -> {

                    if (!isChecked) return;

                    boolean isFreelancer =
                            checkedId == R.id.freelancerOption;

                    // Exibe ou oculta os campos profissionais
                    binding.freelancerFields.setVisibility(
                            isFreelancer ? View.VISIBLE : View.GONE
                    );

                    // Atualiza as cores dos botões
                    binding.clientOption.setBackgroundTintList(
                            ColorStateList.valueOf(
                                    isFreelancer ? Color.parseColor("#E5E5E5")
                                            : Color.parseColor("#7778D9")
                            )
                    );

                    binding.clientOption.setTextColor(
                            isFreelancer ? Color.parseColor("#25234D")
                                    : Color.WHITE
                    );

                    binding.freelancerOption.setBackgroundTintList(
                            ColorStateList.valueOf(
                                    isFreelancer ? Color.parseColor("#7778D9")
                                            : Color.parseColor("#E5E5E5")
                            )
                    );

                    binding.freelancerOption.setTextColor(
                            isFreelancer ? Color.WHITE
                                    : Color.parseColor("#25234D")
                    );
                }
        );

        binding.logonBtn.setOnClickListener(v -> {
            String nome = binding.nameEditText.getText() != null ? binding.nameEditText.getText().toString().trim() : "";
            String sobrenome = binding.lastNameEditText.getText() != null ? binding.lastNameEditText.getText().toString().trim() : "";
            String email = binding.emailEditText.getText() != null ? binding.emailEditText.getText().toString().trim() : "";
            String telefone = binding.phoneEditText.getText() != null ? binding.phoneEditText.getText().toString().trim() : "";
            String senha = binding.passwordEditText.getText() != null ? binding.passwordEditText.getText().toString().trim() : "";
            String confirmaSenha = binding.confirmPasswordEditText.getText() != null ? binding.confirmPasswordEditText.getText().toString().trim() : "";

            if (nome.isEmpty()) {
                binding.nameEditText.setError("Informe o nome");
                binding.nameEditText.requestFocus();
                return;
            }

            if (sobrenome.isEmpty()) {
                binding.lastNameEditText.setError("Informe o sobrenome");
                binding.lastNameEditText.requestFocus();
                return;
            }

            if (email.isEmpty()) {
                binding.emailEditText.setError("Informe o e-mail");
                binding.emailEditText.requestFocus();
                return;
            }

            if (telefone.isEmpty()) {
                binding.phoneEditText.setError("Informe o telefone");
                binding.phoneEditText.requestFocus();
                return;
            }

            if (senha.isEmpty()) {
                binding.passwordEditText.setError("Informe a senha");
                binding.passwordEditText.requestFocus();
                return;
            }

            if (!senha.equals(confirmaSenha)) {
                binding.confirmPasswordEditText.setError("As senhas não coincidem");
                binding.confirmPasswordEditText.requestFocus();
                return;
            }

            boolean isFreelancer = binding.userTypeGroup.getCheckedButtonId() == R.id.freelancerOption;
            String tipoUsuario = isFreelancer ? "freelancer" : "cliente";

            String descricao = binding.professionEditText.getText() != null ? binding.professionEditText.getText().toString().trim() : "";
            String cidade = binding.cityEditText.getText() != null ? binding.cityEditText.getText().toString().trim() : "";
            String estado = binding.stateEditText.getText() != null ? binding.stateEditText.getText().toString().trim() : "";
            String experiencia = binding.experienceEditText.getText() != null ? binding.experienceEditText.getText().toString().trim() : "";
            String instagram = binding.instagramEditText.getText() != null ? binding.instagramEditText.getText().toString().trim() : "";

            if (isFreelancer) {
                if (descricao.isEmpty()) {
                    binding.professionEditText.setError("Informe a profissão");
                    binding.professionEditText.requestFocus();
                    return;
                }
                if (cidade.isEmpty()) {
                    binding.cityEditText.setError("Informe a cidade");
                    binding.cityEditText.requestFocus();
                    return;
                }
                if (estado.isEmpty()) {
                    binding.stateEditText.setError("Informe o estado");
                    binding.stateEditText.requestFocus();
                    return;
                }
            }

            binding.logonBtn.setEnabled(false);

            SupabaseAuth.signUp(email, senha, new SupabaseAuth.AuthCallback() {
                @Override
                public void onSuccess(JSONObject response) {
                    try {
                        if (response.has("access_token") && !response.isNull("access_token")) {
                            String accessToken = response.optString("access_token", "");
                            String refreshToken = response.optString("refresh_token", "");
                            SessionManager.saveSession(Logon.this, accessToken, refreshToken);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                    SupabaseUser.createUser(Logon.this, nome, sobrenome, telefone, tipoUsuario, new SupabaseUser.OperationCallback() {
                        @Override
                        public void onSuccess() {
                            if (isFreelancer) {
                                SupabaseFreelancer.createFreelancer(Logon.this, descricao, cidade, estado, experiencia, instagram, new SupabaseFreelancer.OperationCallback() {
                                    @Override
                                    public void onSuccess() {
                                        finalizarCadastro(isFreelancer);
                                    }

                                    @Override
                                    public void onError(String error) {
                                        runOnUiThread(() -> {
                                            binding.logonBtn.setEnabled(true);
                                            Toast.makeText(Logon.this, "Erro ao criar perfil de freelancer: " + error, Toast.LENGTH_LONG).show();
                                        });
                                    }
                                });
                            } else {
                                finalizarCadastro(isFreelancer);
                            }
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() -> {
                                binding.logonBtn.setEnabled(true);
                                Toast.makeText(Logon.this, "Erro ao salvar dados do usuário: " + error, Toast.LENGTH_LONG).show();
                            });
                        }
                    });
                }

                @Override
                public void onError(String error) {
                    binding.logonBtn.setEnabled(true);
                    Toast.makeText(Logon.this, "Erro no cadastro: " + error, Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void finalizarCadastro(boolean isFreelancer) {
        runOnUiThread(() -> {
            binding.logonBtn.setEnabled(true);
            Toast.makeText(Logon.this, "Email de confirmação enviado!", Toast.LENGTH_SHORT).show();

            AppData.getInstance().freelancer = isFreelancer;

            Intent intent = new Intent(Logon.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
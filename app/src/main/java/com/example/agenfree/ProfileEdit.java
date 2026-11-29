package com.example.agenfree;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.agenfree.database.SupabaseFreelancer;
import com.example.agenfree.database.SupabaseUser;
import com.example.agenfree.databinding.ActivityProfileEditBinding;

import org.json.JSONObject;

public class ProfileEdit extends AppCompatActivity {

    private ActivityProfileEditBinding binding;
    private String tipoUsuario = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityProfileEditBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            Insets ime = insets.getInsets(WindowInsetsCompat.Type.ime());
            v.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    Math.max(systemBars.bottom, ime.bottom)
            );
            return insets;
        });

        // Botão voltar
        binding.profileEditBackBtn.setOnClickListener(v -> finish());

        // Carregar as informações do usuário
        carregarDadosUsuario();

        // Botão Finalizar edição
        binding.btnFinalizarEdicao.setOnClickListener(v -> salvarAlteracoes());
    }

    private void carregarDadosUsuario() {
        SupabaseUser.getUser(this, new SupabaseUser.UserCallback() {
            @Override
            public void onSuccess(JSONObject user) {
                runOnUiThread(() -> {
                    try {
                        String nome = user.optString("nome", "");
                        String sobrenome = user.optString("sobrenome", "");
                        String telefone = user.optString("telefone", "");
                        tipoUsuario = user.optString("tipo_usuario", "");

                        binding.txtCurrentNome.setText("Nome atual: " + nome);
                        binding.edtNovoNome.setText(nome);

                        binding.txtCurrentSobrenome.setText("Sobrenome atual: " + sobrenome);
                        binding.edtNovoSobrenome.setText(sobrenome);

                        binding.txtCurrentTelefone.setText("Telefone atual: " + telefone);
                        binding.edtNovoTelefone.setText(telefone);

                        if ("freelancer".equalsIgnoreCase(tipoUsuario)) {
                            binding.layoutFreelancerFields.setVisibility(View.VISIBLE);
                            carregarDadosFreelancer();
                        } else {
                            binding.layoutFreelancerFields.setVisibility(View.GONE);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(ProfileEdit.this, "Erro ao carregar dados: " + error, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void carregarDadosFreelancer() {
        SupabaseFreelancer.getFreelancer(this, new SupabaseFreelancer.FreelancerCallback() {
            @Override
            public void onSuccess(JSONObject freelancerUser) {
                runOnUiThread(() -> {
                    try {
                        String descricao = freelancerUser.optString("descricao", "");
                        String cidade = freelancerUser.optString("cidade", "");
                        String estado = freelancerUser.optString("estado", "");
                        String experiencia = freelancerUser.optString("anos_experiencia", "");
                        String instagram = freelancerUser.optString("instagram", "");

                        binding.txtCurrentBiografia.setText("Descrição atual: " + descricao);
                        binding.edtNovaBiografia.setText(descricao);

                        binding.txtCurrentCidade.setText("Cidade atual: " + cidade);
                        binding.edtNovaCidade.setText(cidade);

                        binding.txtCurrentEstado.setText("Estado atual: " + estado);
                        binding.edtNovoEstado.setText(estado);

                        binding.txtCurrentAnosExperiencia.setText("Anos de Experiência atual: " + experiencia);
                        binding.edtNovosAnosExperiencia.setText(experiencia);

                        binding.txtCurrentInstagram.setText("Instagram atual: " + instagram);
                        binding.edtNovoInstagram.setText(instagram);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> Toast.makeText(ProfileEdit.this, "Erro ao carregar perfil freelancer: " + error, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void salvarAlteracoes() {
        String nome = binding.edtNovoNome.getText() != null ? binding.edtNovoNome.getText().toString().trim() : "";
        String sobrenome = binding.edtNovoSobrenome.getText() != null ? binding.edtNovoSobrenome.getText().toString().trim() : "";
        String telefone = binding.edtNovoTelefone.getText() != null ? binding.edtNovoTelefone.getText().toString().trim() : "";

        if (nome.isEmpty()) {
            binding.edtNovoNome.setError("Informe o nome");
            binding.edtNovoNome.requestFocus();
            return;
        }

        binding.btnFinalizarEdicao.setEnabled(false);

        SupabaseUser.updateUser(this, nome, sobrenome, telefone, tipoUsuario, new SupabaseUser.OperationCallback() {
            @Override
            public void onSuccess() {
                if ("freelancer".equalsIgnoreCase(tipoUsuario)) {
                    String descricao = binding.edtNovaBiografia.getText() != null ? binding.edtNovaBiografia.getText().toString().trim() : "";
                    String cidade = binding.edtNovaCidade.getText() != null ? binding.edtNovaCidade.getText().toString().trim() : "";
                    String estado = binding.edtNovoEstado.getText() != null ? binding.edtNovoEstado.getText().toString().trim() : "";
                    String experiencia = binding.edtNovosAnosExperiencia.getText() != null ? binding.edtNovosAnosExperiencia.getText().toString().trim() : "";
                    String instagram = binding.edtNovoInstagram.getText() != null ? binding.edtNovoInstagram.getText().toString().trim() : "";

                    SupabaseFreelancer.updateFreelancer(ProfileEdit.this, descricao, cidade, estado, experiencia, instagram, new SupabaseFreelancer.OperationCallback() {
                        @Override
                        public void onSuccess() {
                            finalizarEdicaoSucesso();
                        }

                        @Override
                        public void onError(String error) {
                            runOnUiThread(() -> {
                                binding.btnFinalizarEdicao.setEnabled(true);
                                Toast.makeText(ProfileEdit.this, "Erro ao atualizar dados de freelancer: " + error, Toast.LENGTH_LONG).show();
                            });
                        }
                    });
                } else {
                    finalizarEdicaoSucesso();
                }
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    binding.btnFinalizarEdicao.setEnabled(true);
                    Toast.makeText(ProfileEdit.this, "Erro ao atualizar usuário: " + error, Toast.LENGTH_LONG).show();
                    binding.errorText.setText("Erro ao atualizar usuário: " + error);
                });
            }
        });
    }

    private void finalizarEdicaoSucesso() {
        runOnUiThread(() -> {
            binding.btnFinalizarEdicao.setEnabled(true);
            Toast.makeText(ProfileEdit.this, "Informações atualizadas", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileEdit.this, Profile.class);
            startActivity(intent);
            finish();
        });
    }
}

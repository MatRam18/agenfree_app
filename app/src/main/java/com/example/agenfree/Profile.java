package com.example.agenfree;

import android.content.Intent;
import android.net.Uri;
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
import com.example.agenfree.databinding.ActivityProfileBinding;

import org.json.JSONObject;

public class Profile extends AppCompatActivity {

    private ActivityProfileBinding binding;
    private String nome = "";
    private String sobrenome = "";
    private String telefone = "";
    private String tipo_usuario = "";
    private String descricao = "";
    private String cidade = "";
    private String estado = "";
    private String experiencia = "";
    private String instagram = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        boolean isFreelancer = AppData.getInstance().freelancer;
        boolean isViewFreelancer = AppData.getInstance().viewFreelancer;

//        Pega as informações do usuário do banco

        SupabaseUser.getUser(this, new SupabaseUser.UserCallback() {

            @Override
            public void onSuccess(JSONObject user) {

                runOnUiThread(() -> {

                    try {

                        nome = user.optString("nome", "");
                        sobrenome = user.optString("sobrenome", "");
                        telefone = user.optString("telefone", "");
                        tipo_usuario = user.optString("tipo_usuario", "");

                        if (tipo_usuario.equals("freelancer")) {
                            SupabaseFreelancer.getFreelancer(Profile.this, new SupabaseFreelancer.FreelancerCallback() {
                                @Override
                                public void onSuccess(JSONObject freelancerUser) {
                                    runOnUiThread(() -> {
                                        try {
                                            descricao = freelancerUser.optString("descricao", "");
                                            cidade = freelancerUser.optString("cidade", "");
                                            estado = freelancerUser.optString("estado", "");
                                            experiencia = freelancerUser.optString("anos_experiencia", "");
                                            instagram = freelancerUser.optString("instagram", "");
                                            setupProfileView(isFreelancer, isViewFreelancer);
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                    });
                                }

                                @Override
                                public void onError(String error) {
                                    runOnUiThread(() -> {
                                        Toast.makeText(Profile.this, error, Toast.LENGTH_SHORT).show();
                                        setupProfileView(isFreelancer, isViewFreelancer);
                                    });
                                }
                            });
                        } else {
                            setupProfileView(isFreelancer, isViewFreelancer);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                });
            }

            @Override
            public void onError(String error) {

                runOnUiThread(() -> Toast.makeText(
                        Profile.this,
                        error,
                        Toast.LENGTH_SHORT
                ).show());

            }
        });

        // Botão voltar
        binding.profileBackBtn.setOnClickListener(v -> {
            if(isViewFreelancer) {
                AppData.getInstance().viewFreelancer = false;
                finish();
            } else {
                finish();
            }
        });

        // Botão Ver Instagram (abre o Instagram do Corinthians)
        binding.instagramBtn.setOnClickListener(v -> {
            String url = "https://www.instagram.com/" + instagram;
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        });

        // Botão Conversar via WhatsApp (inicia conversa no WhatsApp com número padrão e mensagem)
        binding.whatsAppBtn.setOnClickListener(v -> {
            String mensagem = Uri.encode("Ola, vim por causa do AgenFree");
            String url = "https://api.whatsapp.com/send?phone=55" + telefone + "&text=" + mensagem;
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        });

    }

//    Define a visibilidade dos textos e informações
    private void setupProfileView(boolean isFreelancer, boolean isViewFreelancer) {

        //  Textos
        binding.txtUsername.setText(tipo_usuario);
        binding.txtCompletName.setText("Nome Completo: " + nome + " " + sobrenome);
        binding.txtPhone.setText("Telefone de Contato: " + telefone);

        if (tipo_usuario.equals("freelancer")) {
            binding.descriptionCard.setVisibility(View.VISIBLE);
            binding.descriptionTxt.setText(descricao);

            binding.serviceProfileLayout.setVisibility(View.VISIBLE);

            binding.experienceYearTxt.setVisibility(View.VISIBLE);
            binding.experienceYearTxt.setText("Anos de Experiência: "+ experiencia + " Anos");

            binding.instagramBtn.setVisibility(View.VISIBLE);
            binding.instagramBtn.setText("instagram");

            binding.whatsAppBtn.setVisibility(View.VISIBLE);
            binding.whatsAppBtn.setText("Whatsapp");

            binding.cityProfileTxt.setVisibility(View.VISIBLE);
            binding.cityProfileTxt.setText("Cidade: " + cidade);

            binding.stateProfileTxt.setVisibility(View.VISIBLE);
            binding.stateProfileTxt.setText("Estado: " + estado);

            AppData.getInstance().viewFreelancer = false;
        } else {
            binding.descriptionCard.setVisibility(View.GONE);
            binding.serviceProfileLayout.setVisibility(View.GONE);
            binding.experienceYearTxt.setVisibility(View.GONE);
            binding.instagramBtn.setVisibility(View.GONE);
            binding.whatsAppBtn.setVisibility(View.GONE);
            binding.cityProfileTxt.setVisibility(View.GONE);
            binding.stateProfileTxt.setVisibility(View.GONE);
        }
    }
}

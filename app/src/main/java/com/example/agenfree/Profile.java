package com.example.agenfree;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.agenfree.databinding.ActivityProfileBinding;

public class Profile extends AppCompatActivity {

    private ActivityProfileBinding binding;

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

        // Botão voltar
        binding.profileBackBtn.setOnClickListener(v -> finish());

        // Botão Ver Instagram (abre o Instagram do Corinthians)
        binding.btnVerInstagram.setOnClickListener(v -> {
            String url = "https://www.instagram.com/corinthians";
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        });

        // Botão Conversar via WhatsApp (inicia conversa no WhatsApp com número padrão e mensagem)
        binding.btnConversarWhatsApp.setOnClickListener(v -> {
            String mensagem = Uri.encode("Ola, vim por causa do AgenFree");
            String url = "https://api.whatsapp.com/send?phone=5511999999999&text=" + mensagem;
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        });

        // Configura visibilidade dos campos baseando-se na variável global freelancer do AppData
        boolean isFreelancer = AppData.getInstance().freelancer;
        setupProfileView(isFreelancer);
    }

    private void setupProfileView(boolean isFreelancer) {
        if (isFreelancer) {
            binding.txtUsername.setText("Freelancer");
            binding.cardBiografia.setVisibility(View.VISIBLE);
            binding.layoutServicos.setVisibility(View.VISIBLE);
            binding.txtAnosExperiencia.setVisibility(View.VISIBLE);
            binding.btnVerInstagram.setVisibility(View.VISIBLE);
            binding.btnConversarWhatsApp.setVisibility(View.VISIBLE);
        } else {
            binding.txtUsername.setText("Nome do Usuário");
            binding.cardBiografia.setVisibility(View.GONE);
            binding.layoutServicos.setVisibility(View.GONE);
            binding.txtAnosExperiencia.setVisibility(View.GONE);
            binding.btnVerInstagram.setVisibility(View.GONE);
            binding.btnConversarWhatsApp.setVisibility(View.GONE);
        }
    }
}

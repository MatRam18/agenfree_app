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

import com.example.agenfree.databinding.ActivityProfileEditBinding;

public class ProfileEdit extends AppCompatActivity {

    private ActivityProfileEditBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityProfileEditBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Botão voltar
        binding.profileEditBackBtn.setOnClickListener(v -> finish());

        // Exibe os campos de freelancer apenas se a variável global freelancer for true
        boolean isFreelancer = AppData.getInstance().freelancer;
        if (isFreelancer) {
            binding.layoutFreelancerFields.setVisibility(View.VISIBLE);
        } else {
            binding.layoutFreelancerFields.setVisibility(View.GONE);
        }

        // Botão Finalizar edição: exibe o pop-up "Informações atualizadas" e redireciona para o Profile
        binding.btnFinalizarEdicao.setOnClickListener(v -> {
            Toast.makeText(ProfileEdit.this, "Informações atualizadas", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileEdit.this, Profile.class);
            startActivity(intent);
            finish();
        });
    }
}

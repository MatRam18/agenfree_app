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

import com.example.agenfree.databinding.ActivityLogonBinding;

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
            Intent intent = new Intent(Logon.this, MainActivity.class);
            AppData.getInstance().fakeToken = true;
            AppData.getInstance().freelancer = false;
            startActivity(intent);
            finish();
        });

    }
}
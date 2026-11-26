package com.example.agenfree;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.agenfree.databinding.ActivityConfigBinding;

public class Config extends AppCompatActivity {

    private ActivityConfigBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityConfigBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

//        ir para pagina de editar perfil
        binding.profileEditBtn.setOnClickListener(v -> {
            if (AppData.getInstance().fakeToken == true) {
                Intent intent = new Intent(Config.this, ProfileEdit.class);
                startActivity(intent);
                finish();
            } else {
                Intent intent = new Intent(Config.this, Login.class);
                startActivity(intent);
                finish();
            }
        });

//        Realizar o log out
        binding.logoutBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Config.this, FirstAccess.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            AppData.getInstance().fakeToken = false;
            startActivity(intent);
            finish();
        });
    }
}
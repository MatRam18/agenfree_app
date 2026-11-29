package com.example.agenfree;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.agenfree.databinding.ActivityServiceDetailsBinding;

public class ServiceDetails extends AppCompatActivity {

    private ActivityServiceDetailsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        
        binding = ActivityServiceDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.avaliationScore.setText("4.9");
        binding.numberAvaliation.setText("257");
        binding.serviceDescription.setText("Lorem ipsum dolor sit amet, consectetur adipiscing elit. " +
                "Mauris sed odio vel enim facilisis vehicula. Nullam ultricies congue enim, eu porta " +
                "augue vestibulum eget. Etiam vehicula augue sit amet vulputate laoreet. " +
                "Nullam vel efficitur lectus. Morbi quis maximus dui. " +
                "Pellentesque sed sem id sem aliquam sagittis. Quisque felis ex, sagittis eu urna eu, sollicitudin" +
                " iaculis nunc. Proin in vulputate neque. Duis aliquet sed magna id" +
                " tincidunt. Nunc egestas ante orci, a molestie sem malesuada a.");

        binding.serviceDay.append("Segunda a Sexta");
        binding.serviceHour.append("10:00 as 19:00");
        binding.servicePrice.setText("A combinar");
        binding.serviceProfile.setText("João Da Silva");
        binding.serviceProfile.setOnClickListener( v -> {
            Intent intent = new Intent(ServiceDetails.this, Profile.class);
            AppData.getInstance().viewFreelancer = true;
            startActivity(intent);

        });

        binding.confirmationBtn.setOnClickListener(v -> {
            Intent intent = new Intent(ServiceDetails.this, ServiceConfirmation.class);
            startActivity(intent);
        });
    }
}
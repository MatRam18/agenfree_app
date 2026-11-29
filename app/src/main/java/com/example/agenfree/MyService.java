package com.example.agenfree;

import android.os.Bundle;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.agenfree.databinding.ActivityMyServiceBinding;
import com.google.android.material.button.MaterialButton;
import java.util.ArrayList;
import java.util.List;

public class MyService extends AppCompatActivity {

    private ActivityMyServiceBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyServiceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.newServiceBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MyService.this, NewService.class);
            startActivity(intent);
        });

        // 1. Criar a lista de serviços no Java
        List<ServiceModel> serviceList = new ArrayList<>();
        serviceList.add(new ServiceModel(
                "Manutenção e Suporte Técnico",
                "4.8",
                "24 avaliações",
                "Suporte especializado em computadores, redes e sistemas operacionais para empresas e residências.",
                "Segunda a Sexta",
                "08:00 às 18:00",
                "R$ 150,00 / visita"
        ));
        serviceList.add(new ServiceModel(
                "Desenvolvimento Web & Apps",
                "5.0",
                "118 avaliações",
                "Criação de sites responsivos, landing pages e aplicativos móveis sob medida para o seu negócio.",
                "Segunda a Sábado",
                "09:00 às 17:00",
                "A combinar"
        ));

        // 2. Analisar a lista, inflar o padrão visual do XML e adicionar dinamicamente na tela
        LayoutInflater inflater = LayoutInflater.from(this);
        for (ServiceModel service : serviceList) {
            View itemView = inflater.inflate(R.layout.item_my_service, binding.servicesContainer, false);

            TextView txtTitle = itemView.findViewById(R.id.txtServiceTitle);
            TextView txtScore = itemView.findViewById(R.id.txtServiceScore);
            TextView txtReviews = itemView.findViewById(R.id.txtServiceReviews);
            TextView txtDesc = itemView.findViewById(R.id.txtServiceDesc);
            TextView txtDays = itemView.findViewById(R.id.txtServiceDays);
            TextView txtHours = itemView.findViewById(R.id.txtServiceHours);
            TextView txtPrice = itemView.findViewById(R.id.txtServicePrice);
            MaterialButton btnEditItem = itemView.findViewById(R.id.btnEditItem);

            txtTitle.setText(service.getTitle());
            txtScore.setText(service.getScore());
            txtReviews.setText(service.getReviews());
            txtDesc.setText(service.getDescription());
            txtDays.setText(service.getDays());
            txtHours.setText(service.getHours());
            txtPrice.setText(service.getPrice());

            // Cada item possui seu próprio botão de editar redirecionando para EditService
            btnEditItem.setOnClickListener(v -> {
                Intent intent = new Intent(MyService.this, EditService.class);
                intent.putExtra("service", service);
                startActivity(intent);
            });

            binding.servicesContainer.addView(itemView);
        }
    }
}

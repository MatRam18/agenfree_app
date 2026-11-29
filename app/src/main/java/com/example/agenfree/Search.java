package com.example.agenfree;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.agenfree.databinding.ActivitySearchBinding;

import java.util.ArrayList;
import java.util.List;

public class Search extends AppCompatActivity {

    private ActivitySearchBinding binding;
    private final List<SearchServiceItem> allServices = new ArrayList<>();
    private SearchServiceAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());

        binding = ActivitySearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Configurar botão de voltar
        binding.btnBack.setOnClickListener(v -> finish());

        // Inicializar itens de exemplo
        setupExampleServices();

        // Configurar RecyclerView
        setupRecyclerView();

        // Configurar sistema de pesquisa (barra de pesquisa)
        setupSearchSystem();
    }

    private void setupExampleServices() {
        allServices.clear();
        allServices.add(new SearchServiceItem(
                "Manutenção Elétrica Residencial",
                "São Paulo, SP - Centro",
                "R$ 150,00",
                R.drawable.home_img
        ));

        allServices.add(new SearchServiceItem(
                "Limpeza e Organização Doméstica",
                "Rio de Janeiro, RJ - Copacabana",
                "R$ 120,00",
                R.drawable.home_img
        ));

        allServices.add(new SearchServiceItem(
                "Pintura e Reformas em Geral",
                "Belo Horizonte, MG - Savassi",
                "R$ 200,00",
                R.drawable.home_img
        ));
    }

    private void setupRecyclerView() {
        binding.rvSearchResults.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SearchServiceAdapter(allServices, item -> {
            Intent intent = new Intent(Search.this, ServiceDetails.class);
            startActivity(intent);
        });
        binding.rvSearchResults.setAdapter(adapter);
    }

    private void setupSearchSystem() {
        // Botão de limpar texto da pesquisa
        binding.btnClearSearch.setOnClickListener(v -> binding.etSearch.setText(""));

        // Listener para filtrar em tempo real conforme o usuário digita
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterServices(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    private void filterServices(String query) {
        String trimmedQuery = query.toLowerCase().trim();

        // Exibir ou ocultar botão de limpar
        if (trimmedQuery.isEmpty()) {
            binding.btnClearSearch.setVisibility(View.GONE);
        } else {
            binding.btnClearSearch.setVisibility(View.VISIBLE);
        }

        List<SearchServiceItem> filteredList = new ArrayList<>();
        if (trimmedQuery.isEmpty()) {
            filteredList.addAll(allServices);
        } else {
            for (SearchServiceItem item : allServices) {
                if (item.getName().toLowerCase().contains(trimmedQuery) ||
                        item.getLocation().toLowerCase().contains(trimmedQuery) ||
                        item.getPrice().toLowerCase().contains(trimmedQuery)) {
                    filteredList.add(item);
                }
            }
        }

        adapter.updateList(filteredList);

        // Controlar visibilidade da mensagem de lista vazia
        if (filteredList.isEmpty()) {
            binding.tvEmptyState.setVisibility(View.VISIBLE);
            binding.rvSearchResults.setVisibility(View.GONE);
        } else {
            binding.tvEmptyState.setVisibility(View.GONE);
            binding.rvSearchResults.setVisibility(View.VISIBLE);
        }
    }
}

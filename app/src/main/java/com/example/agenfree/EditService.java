package com.example.agenfree;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.agenfree.databinding.ActivityEditServiceBinding;
import com.google.android.material.textfield.TextInputEditText;

public class EditService extends AppCompatActivity {

    private ActivityEditServiceBinding binding;
    private final boolean[] selectedDays = new boolean[7]; // DOM, SEG, TER, QUA, QUI, SEX, SAB

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityEditServiceBinding.inflate(getLayoutInflater());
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

        // Opção para adicionar/selecionar imagem do serviço
        binding.layoutAddImage.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            startActivity(Intent.createChooser(intent, "Selecionar Imagem do Serviço"));
        });

        // Configurar seleção visual dos dias da semana (DOM até SAB)
        TextView[] dayButtons = {
                binding.btnDaySun,
                binding.btnDayMon,
                binding.btnDayTue,
                binding.btnDayWed,
                binding.btnDayThu,
                binding.btnDayFri,
                binding.btnDaySat
        };

        for (int i = 0; i < dayButtons.length; i++) {
            final int dayIndex = i;
            TextView dayButton = dayButtons[dayIndex];
            dayButton.setOnClickListener(v -> {
                selectedDays[dayIndex] = !selectedDays[dayIndex];
                updateDayButtonUI(dayButton, selectedDays[dayIndex]);
            });
        }

        // Formatação automática 00:00 para os horários de Início e Fim
        binding.etServiceOpeningTime.addTextChangedListener(new TimeTextWatcher(binding.etServiceOpeningTime));
        binding.etServiceClosingTime.addTextChangedListener(new TimeTextWatcher(binding.etServiceClosingTime));
        binding.etServicePrice.addTextChangedListener(new CurrencyTextWatcher(binding.etServicePrice));

        // Configurar opções de preço (A combinar / Preço específico)
        setPriceMode(false);
        binding.btnPriceNegotiable.setOnClickListener(v -> setPriceMode(true));
        binding.btnPriceSpecific.setOnClickListener(v -> setPriceMode(false));

        // Receber dados do serviço selecionado em MyService
        @SuppressWarnings("deprecation")
        ServiceModel service = (ServiceModel) getIntent().getSerializableExtra("service");
        if (service != null) {
            populateServiceData(service, dayButtons);
        }

        // Botão Finalizar edição: exibe mensagem e retorna para MyService
        binding.btnFinalizarEdicao.setOnClickListener(v -> {
            Toast.makeText(EditService.this, "Informações atualizadas", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(EditService.this, MyService.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    private void populateServiceData(ServiceModel service, TextView[] dayButtons) {
        binding.etServiceTitle.setText(service.getTitle());
        binding.etServiceDesc.setText(service.getDescription());

        // Parse hours (e.g. "08:00 às 18:00")
        String hours = service.getHours();
        if (hours != null) {
            String[] parts = hours.split("(?i)às|-");
            if (parts.length >= 2) {
                binding.etServiceOpeningTime.setText(parts[0].trim().replaceAll("[^\\d:]", ""));
                binding.etServiceClosingTime.setText(parts[1].trim().replaceAll("[^\\d:]", ""));
            }
        }

        // Parse days
        String daysStr = service.getDays();
        if (daysStr != null) {
            if (daysStr.contains("Segunda a Sexta")) {
                for (int i = 1; i <= 5; i++) {
                    selectedDays[i] = true;
                    updateDayButtonUI(dayButtons[i], true);
                }
            } else if (daysStr.contains("Segunda a Sábado")) {
                for (int i = 1; i <= 6; i++) {
                    selectedDays[i] = true;
                    updateDayButtonUI(dayButtons[i], true);
                }
            }
        }

        // Parse price
        String priceStr = service.getPrice();
        if (priceStr != null && priceStr.contains("A combinar")) {
            setPriceMode(true);
        } else {
            setPriceMode(false);
            if (priceStr != null) {
                String digits = priceStr.replaceAll("[^\\d]", "");
                binding.etServicePrice.setText(digits);
            }
        }
    }

    private void updateDayButtonUI(TextView button, boolean isSelected) {
        if (isSelected) {
            button.setBackgroundResource(R.drawable.bg_date_selected);
            button.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        } else {
            button.setBackgroundResource(R.drawable.bg_date_unselected);
            button.setTextColor(android.graphics.Color.parseColor("#7A7890"));
        }
    }

    private void setPriceMode(boolean negotiable) {
        if (negotiable) {
            binding.etServicePrice.setEnabled(true);
            binding.etServicePrice.setText("A combinar");
            binding.etServicePrice.setEnabled(false);
            binding.etServicePrice.setFocusable(false);
            binding.etServicePrice.setFocusableInTouchMode(false);

            // Destaca botão "A combinar"
            binding.btnPriceNegotiable.setBackgroundResource(R.drawable.bg_date_selected);
            binding.btnPriceNegotiable.setTextColor(ContextCompat.getColor(this, android.R.color.white));

            // Retira destaque botão "Preço específico"
            binding.btnPriceSpecific.setBackgroundResource(R.drawable.bg_date_unselected);
            binding.btnPriceSpecific.setTextColor(android.graphics.Color.parseColor("#7A7890"));
        } else {
            binding.etServicePrice.setEnabled(true);
            binding.etServicePrice.setFocusable(true);
            binding.etServicePrice.setFocusableInTouchMode(true);
            binding.etServicePrice.setText("R$ 0,00");
            if (binding.etServicePrice.getText() != null) {
                binding.etServicePrice.setSelection(binding.etServicePrice.getText().length());
            }

            // Destaca botão "Preço específico"
            binding.btnPriceSpecific.setBackgroundResource(R.drawable.bg_date_selected);
            binding.btnPriceSpecific.setTextColor(ContextCompat.getColor(this, android.R.color.white));

            // Retira destaque botão "A combinar"
            binding.btnPriceNegotiable.setBackgroundResource(R.drawable.bg_date_unselected);
            binding.btnPriceNegotiable.setTextColor(android.graphics.Color.parseColor("#7A7890"));
        }
    }

    private static class CurrencyTextWatcher implements TextWatcher {
        private final TextInputEditText editText;
        private boolean isUpdating = false;

        public CurrencyTextWatcher(TextInputEditText editText) {
            this.editText = editText;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}

        @Override
        public void afterTextChanged(Editable s) {
            if (isUpdating) return;
            String text = s.toString();
            if (text.equals("A combinar")) return;

            isUpdating = true;

            String str = text.replaceAll("[^\\d]", "");
            if (str.isEmpty()) {
                str = "0";
            }

            long parsed;
            try {
                parsed = Long.parseLong(str);
            } catch (NumberFormatException e) {
                parsed = 0;
            }

            double value = parsed / 100.0;
            java.text.DecimalFormatSymbols symbols = new java.text.DecimalFormatSymbols(java.util.Locale.forLanguageTag("pt-BR"));
            symbols.setCurrencySymbol("R$");
            java.text.DecimalFormat df = new java.text.DecimalFormat("R$ #,##0.00", symbols);
            String formatted = df.format(value);

            editText.setText(formatted);
            editText.setSelection(formatted.length());

            isUpdating = false;
        }
    }

    private static class TimeTextWatcher implements TextWatcher {
        private final TextInputEditText editText;
        private boolean isUpdating = false;

        public TimeTextWatcher(TextInputEditText editText) {
            this.editText = editText;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {}

        @Override
        public void afterTextChanged(Editable s) {
            if (isUpdating) return;
            isUpdating = true;

            String str = s.toString().replaceAll("[^\\d]", "");
            if (str.length() > 4) {
                str = str.substring(0, 4);
            }

            StringBuilder formatted = new StringBuilder();
            for (int i = 0; i < str.length(); i++) {
                if (i == 2) {
                    formatted.append(":");
                }
                formatted.append(str.charAt(i));
            }

            editText.setText(formatted.toString());
            editText.setSelection(formatted.length());

            isUpdating = false;
        }
    }
}

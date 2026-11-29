package com.example.agenfree;

import android.os.Bundle;
import android.content.Intent;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import com.example.agenfree.databinding.ActivityNewServiceBinding;
import com.google.android.material.textfield.TextInputEditText;

public class NewService extends AppCompatActivity {

    private ActivityNewServiceBinding binding;
    private final boolean[] selectedDays = new boolean[7]; // DOM, SEG, TER, QUA, QUI, SEX, SAB

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityNewServiceBinding.inflate(getLayoutInflater());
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
            dayButtons[dayIndex].setOnClickListener(v -> {
                selectedDays[dayIndex] = !selectedDays[dayIndex];
                updateDayButtonUI(dayButtons[dayIndex], selectedDays[dayIndex]);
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

        // Redireciona para a tela MyService ao clicar no botão de criar serviço
        binding.btnCreateService.setOnClickListener(v -> {
            Intent intent = new Intent(NewService.this, MyService.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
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

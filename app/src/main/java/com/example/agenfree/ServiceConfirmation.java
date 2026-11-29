package com.example.agenfree;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.content.ContextCompat;

import com.example.agenfree.databinding.ActivityServiceConfirmationBinding;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class ServiceConfirmation extends AppCompatActivity {

    // Binding responsável pelo acesso aos componentes do XML.
    private ActivityServiceConfirmationBinding binding;

    // Guarda a data selecionada pelo usuário.
    private final Calendar dataSelecionada = Calendar.getInstance();

    // Guarda o horário selecionado.
    private String horarioSelecionado = "";

    // Horários separados por período.
    private final String[][] horarios = {
            {"08:00", "09:00", "10:00", "14:00", "15:00", "16:00", "21:00"}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Habilita o modo Edge-to-Edge.
        WindowCompat.enableEdgeToEdge(getWindow());

        // Inicializa o View Binding.
        binding = ActivityServiceConfirmationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        // Inicializa os componentes da tela.
        configurarCalendario();
        configurarHorarios();

        // Atualiza o resumo inicial.
        atualizarResumo();

        // Avança para o próximo mês.
        binding.btnProximoMes.setOnClickListener(v -> {

            dataSelecionada.add(Calendar.MONTH, 1);

            horarioSelecionado = "";

            configurarCalendario();
            configurarHorarios();
            atualizarResumo();
        });

        // Botão de confirmação do agendamento.
        binding.btnConfirmar.setOnClickListener(v -> confirmarAgendamento(
        ));
    }

    // =========================================================
    // CALENDÁRIO
    // =========================================================

    // Configura o mês e os seis dias apresentados no calendário.
    private void configurarCalendario() {

        Locale brasil = new Locale("pt", "BR");

        SimpleDateFormat formatoMes =
                new SimpleDateFormat("MMMM, yyyy", brasil);

        String mes = formatoMes.format(dataSelecionada.getTime());

        binding.txtMesAno.setText(
                mes.substring(0, 1).toUpperCase(brasil) + mes.substring(1)
        );

        // Remove os dias anteriores antes de recriar o calendário.
        binding.containerDias.removeAllViews();

        // Cria os seis dias a partir da data selecionada.
        Calendar inicio = (Calendar) dataSelecionada.clone();

        for (int i = 0; i < 6; i++) {

            Calendar dia = (Calendar) inicio.clone();

            dia.add(Calendar.DAY_OF_MONTH, i);

            adicionarDia(dia, brasil);
        }
    }

    // Cria visualmente cada dia do calendário.
    private void adicionarDia(Calendar dia, Locale locale) {

        String[] diasSemana = {
                "Dom", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb"
        };

        int diaSemana = dia.get(Calendar.DAY_OF_WEEK) - 1;

        int numeroDia = dia.get(Calendar.DAY_OF_MONTH);

        // Verifica se o dia atual é o selecionado.
        boolean selecionado =
                dia.get(Calendar.YEAR) == dataSelecionada.get(Calendar.YEAR)
                        && dia.get(Calendar.DAY_OF_YEAR) == dataSelecionada.get(Calendar.DAY_OF_YEAR);

        TextView item = new TextView(this);

        item.setText(diasSemana[diaSemana] + "\n" + numeroDia);

        item.setGravity(Gravity.CENTER);

        item.setTextSize(15);

        item.setLineSpacing(0, 1.0f);

        item.setTextColor(ContextCompat.getColor(
                this,
                selecionado ? android.R.color.white : android.R.color.darker_gray
        ));

        // Altera o fundo conforme a seleção.
        item.setBackgroundResource(
                selecionado
                        ? R.drawable.bg_date_selected
                        : R.drawable.bg_date_unselected
        );

        // Define tamanho e espaçamento do dia.
        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(dp(68), dp(68));

        params.setMargins(dp(2), 0, dp(5), 0);

        item.setLayoutParams(params);

        // Evento de seleção do dia.
        item.setOnClickListener(v -> {

            dataSelecionada.setTimeInMillis(dia.getTimeInMillis());

            // Limpa o horário anterior.
            horarioSelecionado = "";

            configurarCalendario();
            configurarHorarios();
            atualizarResumo();
        });

        binding.containerDias.addView(item);
    }

    // =========================================================
    // HORÁRIOS
    // =========================================================

    // Monta os horários separados em manhã, tarde e noite.

    private void configurarHorarios() {

        binding.containerHorarios.removeAllViews();

        // Cria uma lista horizontal que será dividida em 3 colunas.
        LinearLayout linha = null;

        for (int i = 0; i < horarios.length; i++) {

            for (String horario : horarios[i]) {

                // Cria uma nova linha a cada 3 horários.
                if (linha == null || linha.getChildCount() == 3) {

                    linha = new LinearLayout(this);
                    linha.setOrientation(LinearLayout.HORIZONTAL);
                    linha.setGravity(Gravity.CENTER_VERTICAL);

                    LinearLayout.LayoutParams linhaParams =
                            new LinearLayout.LayoutParams(
                                    LinearLayout.LayoutParams.MATCH_PARENT,
                                    LinearLayout.LayoutParams.WRAP_CONTENT
                            );

                    binding.containerHorarios.addView(linha, linhaParams);
                }

                // Cria o botão do horário.
                Button botao = new Button(this);

                botao.setText(horario);
                botao.setTextSize(13);
                botao.setAllCaps(false);

                botao.setMinWidth(0);
                botao.setMinimumWidth(0);

                botao.setPadding(
                        dp(8), 0, dp(8), 0
                );

                // Verifica se o horário está selecionado.
                boolean ativo = horario.equals(horarioSelecionado);

                botao.setTextColor(
                        ativo ? 0xFFFFFFFF : 0xFF29266F
                );

                botao.setBackgroundTintList(
                        android.content.res.ColorStateList.valueOf(
                                ativo ? 0xFF39327F : 0xFFFFFFFF
                        )
                );

                // Cada botão ocupa 1/3 da largura disponível.
                LinearLayout.LayoutParams botaoParams =
                        new LinearLayout.LayoutParams(
                                0,
                                dp(38),
                                1f
                        );

                botaoParams.setMargins(
                        dp(4), dp(6), dp(4), dp(6)
                );

                linha.addView(botao, botaoParams);

                // Evento de seleção do horário.
                botao.setOnClickListener(v -> {

                    horarioSelecionado = horario;

                    configurarHorarios();

                    atualizarResumo();
                });
            }
        }
    }


    // =========================================================
    // RESUMO DO AGENDAMENTO
    // =========================================================

    // Atualiza automaticamente as informações selecionadas.
    private void atualizarResumo() {

        // Formata a data para o padrão brasileiro.
        SimpleDateFormat formatoData = new SimpleDateFormat(
                "EEEE, dd 'de' MMMM 'de' yyyy",
                new Locale("pt", "BR")
        );

        String data = formatoData.format(
                dataSelecionada.getTime()
        );

        data = data.substring(0, 1).toUpperCase(
                new Locale("pt", "BR")
        ) + data.substring(1);

        binding.txtResumoData.setText(data);

        // Atualiza o horário.
        binding.txtResumoHorario.setText(
                horarioSelecionado.isEmpty()
                        ? "Selecione um horário"
                        : horarioSelecionado
        );
    }

    // =========================================================
    // CONFIRMAÇÃO
    // =========================================================

    // Valida as informações antes de confirmar o agendamento.
    private void confirmarAgendamento() {

        if (horarioSelecionado.isEmpty()) {

            Toast.makeText(
                    this,
                    "Selecione um horário.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        } else {
            Intent intent = new Intent(ServiceConfirmation.this, MainActivity.class);
            intent.putExtra("OPEN_CALENDAR", true);
            Toast.makeText(
                    this,
                    "Data marcada com sucesso",
                    Toast.LENGTH_SHORT
            ).show();
            startActivity(intent);
            finish();

        }
        // Futuramente, os dados poderão ser enviados ao Supabase.
    }

    // =========================================================
    // CONVERSÃO DE DP
    // =========================================================

    // Converte valores DP para pixels de acordo com a tela.
    private int dp(int valor) {

        return (int) (
                valor * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }
}


package com.example.agenfree.fragments;

// Importações relacionadas ao ciclo de vida do Android e à interface
import android.os.Bundle;
import android.transition.TransitionManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agenfree.R;
import com.example.agenfree.databinding.FragmentCalendarBinding;

import java.text.DateFormatSymbols;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CalendarFragment extends Fragment {

    // Binding responsável por acessar os componentes do fragment_calendar.xml
    private FragmentCalendarBinding binding;

    // Controla se o calendário está expandido ou recolhido
    private boolean isExpanded = false;

    // Armazena o mês e o ano atualmente exibidos no calendário
    private Calendar currentCalendar;

    // Armazena o dia selecionado pelo usuário
    private int selectedDay = 15;

    // =========================================================
    // CLASSE DE SERVIÇOS AGENDADOS
    // =========================================================

    // Representa um serviço agendado que será exibido na lista
    private static class ScheduledService {

        int day;                // Dia do agendamento
        String title;           // Nome ou título do serviço
        String client;          // Nome do cliente
        String description;     // Descrição do serviço

        // Construtor responsável por inicializar os dados do serviço
        ScheduledService(int day, String title, String client, String description) {
            this.day = day;
            this.title = title;
            this.client = client;
            this.description = description;
        }
    }

    // Lista que armazena todos os serviços agendados
    private final List<ScheduledService> serviceList = new ArrayList<>();

    // Construtor obrigatório do Fragment
    public CalendarFragment() {
    }

    // CICLO DE VIDA DO FRAGMENT

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        // Inicializa o View Binding utilizando o XML do calendário
        binding = FragmentCalendarBinding.inflate(inflater, container, false);

        // Retorna a interface visual do Fragment
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Inicializa o calendário com a data de setembro de 2026
        currentCalendar = Calendar.getInstance();

        selectedDay = currentCalendar.get(Calendar.DAY_OF_MONTH);

        // Inicializa os dados fictícios dos serviços
        setupMockData();

        // Configura a lista de serviços agendados
        setupScheduledServicesList();

        // Configura o funcionamento do calendário
        setupCalendarView();

        // Configura o botão de expandir e recolher o calendário
        setupExpandToggle();
    }

    // DADOS FICTÍCIOS DOS AGENDAMENTOS

    private void setupMockData() {

        // Limpa a lista antes de adicionar os dados
        serviceList.clear();

        // Adiciona serviços fictícios para testar a interface
        serviceList.add(new ScheduledService(15, "Título do Serviço",
                "Nome do Cliente", "Descrição do atividade"));

        serviceList.add(new ScheduledService(17, "Título do Serviço",
                "Nome do Cliente", "Descrição do atividade"));

        serviceList.add(new ScheduledService(17, "Título do Serviço",
                "Nome do Cliente", "Descrição do atividade"));

        serviceList.add(new ScheduledService(21, "Título do Serviço",
                "Nome do Cliente", "Descrição do atividade"));

        serviceList.add(new ScheduledService(23, "Título do Serviço",
                "Nome do Cliente", "Descrição do atividade"));

        serviceList.add(new ScheduledService(23, "Título do Serviço",
                "Nome do Cliente", "Descrição do atividade"));

        serviceList.add(new ScheduledService(25, "Título do Serviço",
                "Nome do Cliente", "Descrição do atividade"));
    }

    // CONFIGURAÇÃO DA LISTA DE SERVIÇOS (RECYCLERVIEW)

    private void setupScheduledServicesList() {

        // Define que os itens da lista serão organizados verticalmente
        binding.rvScheduledServices.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        // Associa o Adapter à RecyclerView para apresentar os serviços
        binding.rvScheduledServices.setAdapter(
                new ScheduledServicesAdapter(serviceList)
        );
    }

    // EXPANDIR E RECOLHER O CALENDÁRIO

    private void setupExpandToggle() {

        // Detecta quando o usuário clica no botão de expansão
        binding.btnExpandToggle.setOnClickListener(v -> {

            // Inverte o estado atual do calendário
            isExpanded = !isExpanded;

            // Executa uma animação durante a mudança de visibilidade
            TransitionManager.beginDelayedTransition(binding.rootCalendarLayout);

            // Se o calendário estiver expandido, recolhe sua área visual
            if (isExpanded) {

                binding.calendarContainer.setVisibility(View.GONE);

                // Altera o ícone para indicar a possibilidade de expandir
                binding.imgExpandIcon.setImageResource(R.drawable.ic_collapse);

            } else {

                // Torna o calendário visível novamente
                binding.calendarContainer.setVisibility(View.VISIBLE);

                // Altera o ícone para indicar a possibilidade de recolher
                binding.imgExpandIcon.setImageResource(R.drawable.ic_expand);
            }
        });
    }

    // CONFIGURAÇÃO DOS CONTROLES DO CALENDÁRIO

    private void setupCalendarView() {

        // Atualiza o cabeçalho com o mês e o ano atuais
        updateMonthYearHeader();

        // Botão responsável por voltar um mês
        binding.btnPrevMonth.setOnClickListener(v -> {

            // Diminui um mês da data atual
            currentCalendar.add(Calendar.MONTH, -1);

            // Atualiza o cabeçalho e os dias exibidos
            updateMonthYearHeader();
            renderCalendarGrid();
        });

        // Botão responsável por avançar um mês
        binding.btnNextMonth.setOnClickListener(v -> {

            // Adiciona um mês à data atual
            currentCalendar.add(Calendar.MONTH, 1);

            // Atualiza o cabeçalho e os dias exibidos
            updateMonthYearHeader();
            renderCalendarGrid();
        });

        // Desenha o calendário inicialmente
        renderCalendarGrid();
    }

    // ATUALIZAÇÃO DO CABEÇALHO (MÊS E ANO)

    private void updateMonthYearHeader() {

        // Obtém os nomes dos meses no idioma português brasileiro
        String[] monthNames = new DateFormatSymbols(
                Locale.forLanguageTag("pt-BR")
        ).getMonths();

        // Obtém o nome do mês atualmente selecionado
        String rawMonth = monthNames[currentCalendar.get(Calendar.MONTH)];

        // Verifica se o nome do mês é válido
        if (rawMonth != null && !rawMonth.isEmpty()) {

            // Transforma a primeira letra do mês em maiúscula
            binding.txtMonthName.setText(
                    rawMonth.substring(0, 1).toUpperCase() + rawMonth.substring(1)
            );

        } else {

            // Caso não exista um nome válido, deixa o campo vazio
            binding.txtMonthName.setText("");
        }

        // Atualiza o texto do ano
        binding.txtYearNumber.setText(
                String.valueOf(currentCalendar.get(Calendar.YEAR))
        );
    }


    // CONSTRUÇÃO E ATUALIZAÇÃO DOS DIAS DO CALENDÁRIO

    private void renderCalendarGrid() {

        // Remove os dias anteriormente desenhados
        binding.calendarGrid.removeAllViews();

        // Cria uma cópia do calendário para realizar os cálculos
        Calendar tempCal = (Calendar) currentCalendar.clone();

        // Define o primeiro dia do mês como referência
        tempCal.set(Calendar.DAY_OF_MONTH, 1);

        // Obtém o dia da semana em que o mês começa
        // Domingo = 1, Segunda-feira = 2, e assim por diante
        int firstDayOfWeek = tempCal.get(Calendar.DAY_OF_WEEK);

        // Obtém a quantidade total de dias do mês
        int daysInMonth = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH);

        // Calcula quantos espaços vazios devem aparecer antes do primeiro dia
        int offset = firstDayOfWeek - 1;

        // Mapa que associa cada dia à quantidade de indicadores (pontos)
        Map<Integer, Integer> dotsMap = new HashMap<>();

        // Verifica se o mês exibido é setembro de 2026
        if (currentCalendar.get(Calendar.YEAR) == 2026 &&
                currentCalendar.get(Calendar.MONTH) == Calendar.SEPTEMBER) {

            // Define quantos indicadores cada dia deverá apresentar
            dotsMap.put(15, 1);
            dotsMap.put(17, 2);
            dotsMap.put(21, 1);
            dotsMap.put(23, 2);
            dotsMap.put(25, 1);
            dotsMap.put(30, 1);
        }

        // Obtém o LayoutInflater para criar os itens do calendário
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        // Calcula a quantidade total de células necessárias
        int totalCells = offset + daysInMonth;

        // Percorre todas as células que serão adicionadas ao calendário
        for (int i = 0; i < totalCells; i++) {

            // Infla o layout XML responsável por representar um dia
            View cellView = inflater.inflate(
                    R.layout.item_calendar_day,
                    binding.calendarGrid,
                    false
            );

            // Define os parâmetros de posicionamento da célula
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();

            // Faz cada célula ocupar uma fração igual da largura disponível
            params.width = 0;

            // Define a altura conforme o conteúdo do item
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;

            // Define a coluna da célula (7 colunas por semana)
            params.columnSpec = GridLayout.spec(i % 7, 1f);

            // Define a linha da célula
            params.rowSpec = GridLayout.spec(i / 7);

            // Aplica os parâmetros ao item
            cellView.setLayoutParams(params);

            // Localiza os componentes internos do layout do dia
            TextView txtDayNumber = cellView.findViewById(R.id.txt_day_number);

            FrameLayout dayNumberContainer = cellView.findViewById(
                    R.id.day_number_container
            );

            // Indicadores visuais de agendamentos
            View dot1 = cellView.findViewById(R.id.dot1);
            View dot2 = cellView.findViewById(R.id.dot2);

            // Verifica se a célula representa um espaço vazio
            if (i < offset) {

                // Oculta o número e os indicadores
                txtDayNumber.setText("");
                dayNumberContainer.setBackground(null);

                dot1.setVisibility(View.GONE);
                dot2.setVisibility(View.GONE);

            } else {

                // Calcula o número do dia correspondente à célula
                int day = i - offset + 1;

                // Exibe o número do dia
                txtDayNumber.setText(String.valueOf(day));

                // Verifica se o calendário está exibindo setembro de 2026
                boolean isSept2026 =
                        currentCalendar.get(Calendar.YEAR) == 2026 &&
                                currentCalendar.get(Calendar.MONTH) == Calendar.SEPTEMBER;

                // Verifica se o dia atual deve receber o destaque de seleção
                if (isSept2026 && day == selectedDay) {

                    // Aplica o fundo de seleção ao dia
                    dayNumberContainer.setBackgroundResource(
                            R.drawable.bg_calendar_day_selected
                    );

                    // Altera a cor do número selecionado
                    txtDayNumber.setTextColor(0xFF120A23);

                } else {

                    // Remove o fundo de seleção dos outros dias
                    dayNumberContainer.setBackground(null);

                    // Define a cor branca para os números não selecionados
                    txtDayNumber.setTextColor(0xFFFFFFFF);
                }

                // Obtém a quantidade de agendamentos representados por pontos
                Integer dotCount = dotsMap.get(day);

                // Caso o dia não possua registros, considera zero indicadores
                int dots = (dotCount != null) ? dotCount : 0;

                // Exibe o primeiro indicador quando houver pelo menos um agendamento
                dot1.setVisibility(dots >= 1 ? View.VISIBLE : View.GONE);

                // Exibe o segundo indicador quando houver pelo menos dois agendamentos
                dot2.setVisibility(dots >= 2 ? View.VISIBLE : View.GONE);

                // Detecta quando o usuário seleciona um dia do calendário
                cellView.setOnClickListener(v -> {

                    // Atualiza o dia selecionado
                    selectedDay = day;

                    // Redesenha o calendário para atualizar o destaque visual
                    renderCalendarGrid();
                });
            }

            // Adiciona a célula criada ao GridLayout
            binding.calendarGrid.addView(cellView);
        }
    }

    // ADAPTER DA RECYCLERVIEW

    private static class ScheduledServicesAdapter
            extends RecyclerView.Adapter<ScheduledServicesAdapter.ViewHolder> {

        // Lista de serviços que será apresentada na RecyclerView
        private final List<ScheduledService> items;

        // Recebe a lista de serviços durante a criação do Adapter
        ScheduledServicesAdapter(List<ScheduledService> items) {
            this.items = items;
        }

        // Cria cada item visual da lista
        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

            // Infla o XML responsável pelo visual de cada serviço
            View view = LayoutInflater.from(parent.getContext()).inflate(
                    R.layout.item_scheduled_service,
                    parent,
                    false
            );

            // Retorna o ViewHolder com a interface criada
            return new ViewHolder(view);
        }

        // Preenche cada item com os dados do serviço correspondente
        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

            // Obtém o serviço correspondente à posição atual
            ScheduledService item = items.get(position);

            // Define as informações nos componentes visuais
            holder.txtDay.setText(String.valueOf(item.day));
            holder.txtTitle.setText(item.title);
            holder.txtClient.setText(item.client);
            holder.txtDesc.setText(item.description);
        }

        // Informa quantos itens existem na lista
        @Override
        public int getItemCount() {
            return items.size();
        }

        // VIEWHOLDER

        // Mantém referências aos componentes visuais de cada item
        static class ViewHolder extends RecyclerView.ViewHolder {

            TextView txtDay, txtTitle, txtClient, txtDesc;

            ViewHolder(@NonNull View itemView) {
                super(itemView);

                // Localiza os componentes do layout do serviço
                txtDay = itemView.findViewById(R.id.txt_service_day);
                txtTitle = itemView.findViewById(R.id.txt_service_title);
                txtClient = itemView.findViewById(R.id.txt_client_name);
                txtDesc = itemView.findViewById(R.id.txt_service_desc);
            }
        }
    }

    // LIBERAÇÃO DO BINDING

    @Override
    public void onDestroyView() {

        // Executa o método original do ciclo de vida do Fragment
        super.onDestroyView();

        // Remove a referência à interface para evitar vazamentos de memória
        binding = null;
    }
}

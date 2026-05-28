package saloon;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;

public class SimulationGUI extends JFrame {
    private static final Color COLOR_BG_DARK = new Color(66, 66, 66);
    private static final Color COLOR_HEADER = new Color(45, 45, 45);
    private static final Color COLOR_BUTTON_GREEN = new Color(13, 130, 30);
    private static final Color COLOR_BUTTON_ORANGE = new Color(255, 152, 0);
    private static final Color COLOR_BUTTON_BLUE = new Color(33, 150, 243);
    private static final Color COLOR_BUTTON_RED = new Color(244, 67, 54);
    private static final int WINDOW_WIDTH = 1200;
    private static final int WINDOW_HEIGHT = 800;
    private static final int WORK_DAY_MINUTES = 600;
    private static final int CLIENT_GEN_INTERVAL = 15;
    private static final int STEP_MINUTES = 30;

    private Simulation simulation;
    private JTextField daysField;

    private JTable barbersTable;
    private DefaultTableModel barbersTableModel;
    private JTable queueTable;
    private DefaultTableModel queueTableModel;

    private JLabel currentDayLabel;
    private JLabel currentTimeLabel;
    private JLabel totalMoneyLabel;
    private JLabel clientsServedLabel;

    private JButton startBtn;
    private JButton pauseBtn;
    private JButton stepBtn;
    private JSlider speedSlider;
    private JLabel speedValueLabel;

    private ChartPanel chartPanel;
    private IncomeChartPanel incomeChartPanel;

    private volatile boolean running = false;
    private volatile boolean paused = false;
    private int currentDay = 0;
    private int currentMinute = 0;
    private Thread simulationThread;

    public SimulationGUI() {
        setTitle("Парикмахерская");
        setSize(WINDOW_WIDTH, WINDOW_HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setBackground(Color.WHITE);
        initUI();
    }
    private void initUI() {
        setLayout(new BorderLayout(10, 10));
        add(createTopPanel(), BorderLayout.NORTH);
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 12));
        tabbedPane.addTab("Парикмахеры", createBarbersPanel());
        tabbedPane.addTab("Очередь клиентов", createQueuePanel());
        tabbedPane.addTab("Статистика", createStatisticsPanel());
        add(tabbedPane, BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(COLOR_BG_DARK);
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        controlPanel.setBackground(COLOR_BG_DARK);
        JLabel daysLabel = new JLabel("Количество дней:");
        daysLabel.setForeground(Color.WHITE);
        controlPanel.add(daysLabel);
        daysField = new JTextField("7", 5);
        daysField.setFont(new Font("Arial", Font.PLAIN, 14));
        controlPanel.add(daysField);
        startBtn = createStyledButton("Запустить", COLOR_BUTTON_GREEN);
        startBtn.addActionListener(e -> startRealtimeSimulation());
        controlPanel.add(startBtn);
        pauseBtn = createStyledButton("Пауза", COLOR_BUTTON_ORANGE);
        pauseBtn.setEnabled(false);
        pauseBtn.addActionListener(e -> togglePause());
        controlPanel.add(pauseBtn);
        stepBtn = createStyledButton("Пропустить (30мин)", COLOR_BUTTON_BLUE);
        stepBtn.setEnabled(false);
        stepBtn.addActionListener(e -> stepMinute());
        controlPanel.add(stepBtn);
        JButton stopBtn = createStyledButton("Стоп", COLOR_BUTTON_RED);
        stopBtn.addActionListener(e -> stopSimulation());
        controlPanel.add(stopBtn);
        JPanel speedPanel = createSpeedPanel();
        controlPanel.add(speedPanel);
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 5));
        statsPanel.setBackground(COLOR_BG_DARK);
        totalMoneyLabel = createStatLabel("0 руб.", new Color(76, 175, 80));
        clientsServedLabel = createStatLabel("Обслужено: 0", Color.WHITE);
        statsPanel.add(totalMoneyLabel);
        statsPanel.add(clientsServedLabel);
        panel.add(controlPanel, BorderLayout.WEST);
        panel.add(statsPanel, BorderLayout.EAST);
        return panel;
    }
    private JPanel createSpeedPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panel.setBackground(new Color(80, 80, 80));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 100, 100), 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        JLabel speedLabel = new JLabel("Скорость:");
        speedLabel.setForeground(Color.WHITE);
        speedLabel.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(speedLabel);
        speedSlider = new JSlider(JSlider.HORIZONTAL, 0, 100, 50);
        speedSlider.setPreferredSize(new Dimension(120, 30));
        speedSlider.setBackground(new Color(80, 80, 80));
        speedSlider.setForeground(Color.WHITE);
        speedSlider.setOpaque(true);
        speedSlider.setPaintTicks(false);
        speedSlider.setPaintLabels(false);
        panel.add(speedSlider);
        speedValueLabel = new JLabel("средне");
        speedValueLabel.setForeground(Color.WHITE);
        speedValueLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        speedSlider.addChangeListener(e -> {
            int val = speedSlider.getValue();
            if (val < 30) speedValueLabel.setText("медленно");
            else if (val < 70) speedValueLabel.setText("средне");
            else speedValueLabel.setText("быстро");
        });
        panel.add(speedValueLabel);
        return panel;
    }
    private JLabel createStatLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        return label;
    }
    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });
        return button;
    }
    private JPanel createBarbersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        String[] columns = {"Статус", "Имя", "Уровень", "Текущий клиент", "Очередь", "Доход (руб.)", "Простой (мин/день)", "Услуги"};
        barbersTableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        barbersTable = new JTable(barbersTableModel);
        setupTable(barbersTable, 40);
        setupHeaderRenderer(barbersTable);
        int[] widths = {80, 100, 80, 150, 60, 100, 120, 200};
        for (int i = 0; i < widths.length; i++) {
            barbersTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        barbersTable.getColumnModel().getColumn(0).setCellRenderer(new StatusRenderer());
        JScrollPane scrollPane = new JScrollPane(barbersTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    private JPanel createQueuePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        String[] columns = {"№", "Услуга", "Категория", "Время ожидания (мин)", "Назначен мастеру"};
        queueTableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        queueTable = new JTable(queueTableModel);
        setupTable(queueTable, 30);
        setupHeaderRenderer(queueTable);
        int[] widths = {50, 150, 100, 120, 120};
        for (int i = 0; i < widths.length; i++) {
            queueTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        JScrollPane scrollPane = new JScrollPane(queueTable);
        scrollPane.getViewport().setBackground(Color.WHITE);
        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }
    private void setupTable(JTable table, int rowHeight) {
        table.setRowHeight(rowHeight);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setGridColor(new Color(200, 200, 200));
        table.setShowGrid(true);
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(COLOR_HEADER);
        header.setForeground(Color.WHITE);
        header.setOpaque(true);
    }
    private void setupHeaderRenderer(JTable table) {
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean isSel, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, isSel, hasFocus, row, col);
                c.setBackground(COLOR_HEADER);
                c.setForeground(Color.WHITE);
                c.setFont(new Font("Arial", Font.BOLD, 13));
                setHorizontalAlignment(CENTER);
                return c;
            }
        });
    }
    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel chartsPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        chartPanel = new ChartPanel();
        chartPanel.setBorder(BorderFactory.createTitledBorder("Выручка по категориям услуг"));
        incomeChartPanel = new IncomeChartPanel();
        incomeChartPanel.setBorder(BorderFactory.createTitledBorder("Доход по парикмахерам"));
        chartsPanel.add(chartPanel);
        chartsPanel.add(incomeChartPanel);
        panel.add(chartsPanel, BorderLayout.CENTER);
        return panel;
    }
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        panel.setBackground(COLOR_BG_DARK);
        currentDayLabel = createBottomLabel("День: 0", new Color(33, 150, 243));
        currentTimeLabel = createBottomLabel("Время: 00:00", new Color(255, 152, 0));
        panel.add(currentDayLabel);
        panel.add(currentTimeLabel);
        return panel;
    }
    private JLabel createBottomLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setForeground(color);
        return label;
    }
    private void startRealtimeSimulation() {
        try {
            int days = Integer.parseInt(daysField.getText());
            if (days <= 0) throw new NumberFormatException();
            simulation = new Simulation();
            simulation.totalDays = days;
            currentDay = 0;
            currentMinute = 0;
            running = true;
            paused = false;
            startBtn.setEnabled(false);
            pauseBtn.setEnabled(true);
            stepBtn.setEnabled(true);
            daysField.setEnabled(false);
            barbersTableModel.setRowCount(0);
            queueTableModel.setRowCount(0);
            for (Barber b : simulation.barbers) {
                String level = getMasterLevel(b);
                barbersTableModel.addRow(new Object[]{"Ожидание", b.getNameMaster(), level, "-", 0, 0, 0, getServicesString(b)});
            }
            simulationThread = new Thread(this::runRealtimeSimulation);
            simulationThread.start();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Введите корректное число дней", "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }
    private String getMasterLevel(Barber b) {
        if (b.getLvl() == 1) return "Начинающий";
        if (b.getLvl() == 2) return "Опытный";
        return "Мастер";
    }
    private void runRealtimeSimulation() {
        for (int day = 0; day < simulation.totalDays && running; day++) {
            currentDay = day;
            for (Barber b : simulation.barbers) {
                b.isWorkingToday = b.isWorkingToday(day);
                b.busyUntil = 0;
            }
            simulation.withoutWork = new int[simulation.barbers.size()];
            for (int minute = 0; minute < WORK_DAY_MINUTES && running; minute++) {
                if (paused) {
                    minute--;
                    try { Thread.sleep(100); } catch (InterruptedException e) { break; }
                    continue;
                }
                currentMinute = minute;
                if (minute % CLIENT_GEN_INTERVAL == 0 && minute < WORK_DAY_MINUTES) {
                    generateClientRealtime(minute);
                }
                processServicesRealtime(minute);
                SwingUtilities.invokeLater(() -> {
                    updateBarbersTable();
                    updateQueueTable();
                    updateBottomPanel();
                });
                int delay = 100 - speedSlider.getValue();
                if (delay < 10) delay = 10;
                try { Thread.sleep(delay); } catch (InterruptedException e) { break; }
            }
        }

        finishSimulation();
    }
    private void finishSimulation() {
        running = false;
        SwingUtilities.invokeLater(() -> {
            startBtn.setEnabled(true);
            pauseBtn.setEnabled(false);
            stepBtn.setEnabled(false);
            daysField.setEnabled(true);
            showFinalStatistics();
            JOptionPane.showMessageDialog(SimulationGUI.this, "Симуляция завершена", "Готово", JOptionPane.INFORMATION_MESSAGE);
        });
    }
    private void generateClientRealtime(int minute) {
        Service s = simulation.allServices.get(simulation.rand.nextInt(simulation.allServices.size()));
        Client client = new Client(s.getNameHaircut());
        client.setArriveTime(minute);
        for (int i = 0; i < simulation.barbers.size(); i++) {
            Barber b = simulation.barbers.get(i);
            if (b.isWorkingToday && b.getLvl() >= s.getCutNum() && b.canService(s.getCutNum(), s.getNameHaircut())) {
                simulation.queues.get(i).add(client);
                return;
            }
        }
        String type = simulation.rand.nextInt(100) < 70 ? "Случайный" : "Постоянный";
        if (type.equals("Постоянный")) simulation.leftRegular++;
        else simulation.leftRandom++;
    }
    private void processServicesRealtime(int minute) {
        for (int i = 0; i < simulation.barbers.size(); i++) {
            Barber b = simulation.barbers.get(i);
            ArrayList<Client> q = simulation.queues.get(i);
            if (b.isWorkingToday && b.busyUntil <= minute && !q.isEmpty()) {
                Client client = q.remove(0);
                Service s = findService(client.getNameHaircut());
                if (s != null) {
                    client.setStartService(minute);
                    b.busyUntil = minute + s.getTimeService();
                    addIncome(s, b);
                }
            }
            if (b.isWorkingToday && b.busyUntil <= minute) {
                simulation.withoutWork[i]++;
            }
        }
    }
    private void addIncome(Service s, Barber b) {
        String cut = s.getCategory();
        if (cut.equals("базовая")) simulation.incomeBasic += s.getCostService();
        else if (cut.equals("обычная")) simulation.incomeNormal += s.getCostService();
        else if (cut.equals("сложная")) simulation.incomeHard += s.getCostService();
        else if (cut.equals("нестандартная")) simulation.incomeNoStandard += s.getCostService();

        b.income += s.getCostService();
        simulation.totalMoney += s.getCostService();
        simulation.waitTimes.add(s.getTimeService());
    }
    private Service findService(String name) {
        for (Service s : simulation.allServices) {
            if (s.getNameHaircut().equals(name)) return s;
        }
        return null;
    }
    private void updateBarbersTable() {
        for (int i = 0; i < simulation.barbers.size(); i++) {
            Barber b = simulation.barbers.get(i);
            barbersTableModel.setValueAt(getMasterStatus(b), i, 0);
            barbersTableModel.setValueAt(getCurrentClientText(b), i, 3);
            barbersTableModel.setValueAt(simulation.queues.get(i).size(), i, 4);
            barbersTableModel.setValueAt(b.getIncome(), i, 5);
            barbersTableModel.setValueAt(getIdleTime(i), i, 6);
        }
        barbersTable.repaint();
    }
    private String getMasterStatus(Barber b) {
        if (!b.isWorkingToday) return "Выходной";
        if (b.busyUntil > currentMinute) return "Работает";
        return "Свободен";
    }
    private String getCurrentClientText(Barber b) {
        if (!b.isWorkingToday) return "Не работает";
        if (b.busyUntil > currentMinute) {
            return "Занят (еще " + (b.busyUntil - currentMinute) + " мин)";
        }
        return "Ожидает клиента";
    }
    private String getIdleTime(int index) {
        if (simulation.withoutWork != null && index < simulation.withoutWork.length && currentDay > 0) {
            return String.format("%.1f", (double) simulation.withoutWork[index] / (currentDay + 1));
        }
        return "0.0";
    }
    private void updateQueueTable() {
        queueTableModel.setRowCount(0);
        int num = 1;
        for (int i = 0; i < simulation.queues.size(); i++) {
            for (Client c : simulation.queues.get(i)) {
                Service s = findService(c.getNameHaircut());
                queueTableModel.addRow(new Object[]{
                        num++,
                        c.getNameHaircut(),
                        s != null ? s.getCategory() : "-",
                        currentMinute - c.getArriveTime(),
                        simulation.barbers.get(i).getNameMaster()
                });
            }
        }
        if (num == 1) {
            queueTableModel.addRow(new Object[]{"-", "Нет клиентов в очереди", "-", "-", "-"});
        }
    }
    private void updateBottomPanel() {
        currentDayLabel.setText(String.format("День: %d / %d", currentDay + 1, simulation.totalDays));
        currentTimeLabel.setText(String.format("Время: %02d:%02d", currentMinute / 60, currentMinute % 60));
        totalMoneyLabel.setText(String.format("%d руб.", simulation.totalMoney));
        clientsServedLabel.setText(String.format("Обслужено: %d", simulation.waitTimes.size()));
    }
    private void togglePause() {
        paused = !paused;
        pauseBtn.setText(paused ? "Продолжить" : "Пауза");
    }
    private void stepMinute() {
        if (!paused) return;
        paused = false;
        int steps = Math.min(STEP_MINUTES, WORK_DAY_MINUTES - currentMinute);
        for (int step = 0; step < steps; step++) {
            if (currentMinute % CLIENT_GEN_INTERVAL == 0 && currentMinute < WORK_DAY_MINUTES) {
                generateClientRealtime(currentMinute);
            }
            processServicesRealtime(currentMinute);
            currentMinute++;
            final int cm = currentMinute;
            SwingUtilities.invokeLater(() -> {
                updateBarbersTable();
                updateQueueTable();
                updateBottomPanel();
                currentTimeLabel.setText(String.format("Время: %02d:%02d", cm / 60, cm % 60));
            });
            try { Thread.sleep(20); } catch (InterruptedException e) {}
        }
        if (currentMinute >= WORK_DAY_MINUTES) {
            currentMinute = 0;
            currentDay++;
            SwingUtilities.invokeLater(() ->
                    currentDayLabel.setText(String.format("День: %d / %d", currentDay + 1, simulation.totalDays))
            );
        }
        paused = true;
    }
    private void stopSimulation() {
        running = false;
        paused = false;
        if (simulationThread != null) simulationThread.interrupt();
        SwingUtilities.invokeLater(() -> {
            startBtn.setEnabled(true);
            pauseBtn.setEnabled(false);
            stepBtn.setEnabled(false);
            daysField.setEnabled(true);
        });
    }
    private void showFinalStatistics() {
        if (chartPanel != null && simulation != null) {
            chartPanel.updateData(
                    simulation.incomeBasic,
                    simulation.incomeNormal,
                    simulation.incomeHard,
                    simulation.incomeNoStandard
            );
        }
        if (incomeChartPanel != null && simulation != null) {
            incomeChartPanel.updateData(simulation.barbers);
        }
    }
    private String getServicesString(Barber b) {
        if (b.services.isEmpty()) return "Базовые услуги";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(b.services.size(), 3); i++) {
            if (i > 0) sb.append(", ");
            sb.append(b.services.get(i));
        }
        if (b.services.size() > 3) sb.append("...");
        return sb.toString();
    }
    class ChartPanel extends JPanel {
        private int[] values = new int[4];
        private String[] categories = {"Базовая", "Обычная", "Сложная", "Нестандартная"};
        private Color[] colors = {
                new Color(103, 155, 198),
                new Color(79, 156, 53),
                new Color(195, 7, 54),
                new Color(255, 126, 12)
        };
        public void updateData(int basic, int normal, int hard, int noStandard) {
            values[0] = basic;
            values[1] = normal;
            values[2] = hard;
            values[3] = noStandard;
            repaint();
        }
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, getWidth(), getHeight());
            int total = 0;
            for (int v : values) total += v;
            if (total == 0) {
                g2d.setColor(Color.BLACK);
                g2d.drawString("Нет данных", getWidth() / 2 - 40, getHeight() / 2);
                return;
            }
            int pieSize = Math.min(getWidth() - 220, getHeight() - 60);
            int pieX = 40, pieY = 30, startAngle = 0;
            for (int i = 0; i < values.length; i++) {
                if (values[i] > 0) {
                    int angle = (int) Math.round(360.0 * values[i] / total);
                    g2d.setColor(colors[i]);
                    g2d.fillArc(pieX, pieY, pieSize, pieSize, startAngle, angle);
                    startAngle += angle;
                }
            }
            g2d.setColor(Color.BLACK);
            g2d.drawOval(pieX, pieY, pieSize, pieSize);
            int legendX = pieX + pieSize + 20, legendY = pieY;
            g2d.setColor(Color.WHITE);
            g2d.fillRect(legendX - 5, legendY - 5, 160, categories.length * 28 + 10);
            g2d.setFont(new Font("Arial", Font.PLAIN, 11));
            for (int i = 0; i < categories.length; i++) {
                g2d.setColor(colors[i]);
                g2d.fillRect(legendX, legendY + i * 28, 16, 12);
                g2d.setColor(Color.BLACK);
                g2d.drawRect(legendX, legendY + i * 28, 16, 12);
                g2d.drawString(categories[i] + ": " + String.format("%.1f", values[i] * 100.0 / total) + "%",
                        legendX + 22, legendY + i * 28 + 10);
            }
            g2d.setFont(new Font("Arial", Font.BOLD, 14));
            String title = "Распределение выручки по категориям";
            int tw = g2d.getFontMetrics().stringWidth(title);
            g2d.drawString(title, getWidth() / 2 - tw / 2, 20);
        }
    }
    class IncomeChartPanel extends JPanel {
        private String[] barberNames = new String[0];
        private int[] incomes = new int[0];
        private Color[] colors = {
                new Color(33, 150, 243), new Color(76, 175, 80),
                new Color(255, 152, 0), new Color(156, 39, 176),
                new Color(244, 67, 54), new Color(5, 232, 153)
        };
        public void updateData(ArrayList<Barber> barbers) {
            if (barbers == null || barbers.isEmpty()) return;
            barberNames = new String[barbers.size()];
            incomes = new int[barbers.size()];
            for (int i = 0; i < barbers.size(); i++) {
                barberNames[i] = barbers.get(i).getNameMaster();
                incomes[i] = barbers.get(i).getIncome();
            }
            repaint();
        }
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(Color.WHITE);
            g2d.fillRect(0, 0, getWidth(), getHeight());
            if (barberNames.length == 0) {
                g2d.setColor(Color.BLACK);
                g2d.drawString("Нет данных", getWidth() / 2 - 40, getHeight() / 2);
                return;
            }
            int total = 0;
            for (int inc : incomes) total += inc;
            if (total == 0) {
                g2d.drawString("Нет данных", getWidth() / 2 - 40, getHeight() / 2);
                return;
            }
            int pieSize = Math.min(getWidth() - 250, getHeight() - 60);
            int pieX = 40, pieY = 30, startAngle = 0;
            for (int i = 0; i < incomes.length; i++) {
                if (incomes[i] > 0) {
                    int angle = (int) Math.round(360.0 * incomes[i] / total);
                    g2d.setColor(colors[i % colors.length]);
                    g2d.fillArc(pieX, pieY, pieSize, pieSize, startAngle, angle);
                    startAngle += angle;
                }
            }
            g2d.setColor(Color.BLACK);
            g2d.drawOval(pieX, pieY, pieSize, pieSize);
            int legendX = pieX + pieSize + 20, legendY = pieY;
            g2d.setColor(Color.WHITE);
            g2d.fillRect(legendX - 5, legendY - 5, 180, barberNames.length * 28 + 10);
            g2d.setFont(new Font("Arial", Font.PLAIN, 11));
            for (int i = 0; i < barberNames.length; i++) {
                g2d.setColor(colors[i % colors.length]);
                g2d.fillRect(legendX, legendY + i * 28, 16, 12);
                g2d.setColor(Color.BLACK);
                g2d.drawRect(legendX, legendY + i * 28, 16, 12);
                g2d.drawString(barberNames[i] + ": " + String.format("%.1f", incomes[i] * 100.0 / total) + "%",
                        legendX + 22, legendY + i * 28 + 10);
            }
            g2d.setFont(new Font("Arial", Font.BOLD, 14));
            String title = "Доход по парикмахерам";
            int tw = g2d.getFontMetrics().stringWidth(title);
            g2d.drawString(title, getWidth() / 2 - tw / 2, 20);
        }
    }
    class StatusRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
            if (value != null && !isSelected) {
                String status = value.toString();
                if (status.contains("Работает")) {
                    c.setBackground(new Color(33, 150, 243));
                    c.setForeground(Color.WHITE);
                } else if (status.contains("Свободен")) {
                    c.setBackground(new Color(255, 152, 0));
                    c.setForeground(Color.WHITE);
                } else if (status.contains("Выходной")) {
                    c.setBackground(new Color(158, 158, 158));
                    c.setForeground(Color.WHITE);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Color.BLACK);
                }
            } else if (!isSelected) {
                c.setBackground(Color.WHITE);
                c.setForeground(Color.BLACK);
            }
            setHorizontalAlignment(CENTER);
            return c;
        }
    }
}
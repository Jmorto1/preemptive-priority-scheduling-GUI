package schedulerapp;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class SchedulerGUI extends JFrame {
    private DefaultTableModel model;
    private JTable table;
    private JTextArea outputArea;
    private JButton runButton, addButton, clearButton;
    private GanttChartPanel ganttPanel;
    private JScrollPane ganttScroll;
    private JPanel inputPanel;

    public SchedulerGUI() {
        setTitle("Preemptive Priority Scheduling");
        setSize(950, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel mainPanel = new JPanel();
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        setContentPane(mainPanel);
        mainPanel.setBackground(new Color(200, 200, 200));

        JLabel titleLabel = new JLabel("Preemptive Priority Scheduling Simulator");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleLabel.setForeground(new Color(30, 30, 60));
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        buttonsPanel.setOpaque(false);

        addButton = createCustomButton("Add Process", new Color(70, 130, 180));
        clearButton = createCustomButton("Clear All", new Color(220, 20, 60));
        runButton = createCustomButton("Run Scheduling", new Color(34, 139, 34));
        runButton.setEnabled(false);

        buttonsPanel.add(addButton);
        buttonsPanel.add(clearButton);
        buttonsPanel.add(runButton);
        mainPanel.add(buttonsPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setOpaque(false);

        JLabel inputLabel = new JLabel("Process Input Table (Edit Arrival, Burst, Priority):");
        inputLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        inputLabel.setForeground(new Color(55, 55, 85));
        inputPanel.add(inputLabel, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[] { "PID", "Arrival Time", "Burst Time", "Priority" }, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col != 0;
            }
        };

        table = new JTable(model);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setPreferredSize(new Dimension(850, 180));
        inputPanel.add(tableScroll, BorderLayout.CENTER);

        inputPanel.setVisible(false);
        mainPanel.add(inputPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        outputArea = new JTextArea(10, 70);
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Consolas", Font.PLAIN, 14));
        outputArea.setBackground(new Color(245, 245, 245));
        outputArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Scheduling Result"),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        JScrollPane outputScroll = new JScrollPane(outputArea);
        outputScroll.setBorder(null);
        mainPanel.add(outputScroll);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        ganttPanel = new GanttChartPanel();
        ganttPanel.setBackground(new Color(250, 250, 250));
        ganttPanel.setBorder(BorderFactory.createTitledBorder("Gantt Chart"));

        ganttScroll = new JScrollPane(ganttPanel);
        ganttScroll.setPreferredSize(new Dimension(870, 170)); // 10px taller
        ganttScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        ganttScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);

        mainPanel.add(ganttScroll);

        addButton.addActionListener(e -> addProcess());
        clearButton.addActionListener(e -> clearAll());
        runButton.addActionListener(e -> runScheduling());
    }

    private JButton createCustomButton(String text, Color baseColor) {
        JButton btn = new JButton(text);
        btn.setBackground(baseColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btn.setPreferredSize(new Dimension(160, 38));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        btn.setBorderPainted(false);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(baseColor.darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(baseColor);
            }
        });

        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(btn.getBackground());
                g2.fillRoundRect(0, 0, btn.getWidth(), btn.getHeight(), 20, 20);
                g2.dispose();
                super.paint(g, c);
            }
        });

        return btn;
    }

    private void addProcess() {
        if (!inputPanel.isVisible()) {
            inputPanel.setVisible(true);
            revalidate();
            repaint();
        }
        int nextPid = model.getRowCount() + 1;
        model.addRow(new Object[] { "P" + nextPid, 0, 1, 1 });
        runButton.setEnabled(true);
    }

    private void clearAll() {
        model.setRowCount(0);
        outputArea.setText("");
        ganttPanel.clearChart();
        inputPanel.setVisible(false);
        runButton.setEnabled(false);
        revalidate();
        repaint();
    }

    private void runScheduling() {
        if (table.isEditing()) {
            table.getCellEditor().stopCellEditing();
        }

        List<Process> processList = new ArrayList<>();
        StringBuilder errorMsg = new StringBuilder();

        for (int i = 0; i < model.getRowCount(); i++) {
            String pid = model.getValueAt(i, 0).toString().trim();
            String arrivalStr = model.getValueAt(i, 1).toString().trim();
            String burstStr = model.getValueAt(i, 2).toString().trim();
            String priorityStr = model.getValueAt(i, 3).toString().trim();

            int arrival = -1, burst = -1, priority = -1;
            boolean isRowValid = true;
            StringBuilder rowError = new StringBuilder("Row " + (i + 1) + ": ");

            try {
                arrival = Integer.parseInt(arrivalStr);
                if (arrival < 0) {
                    rowError.append("Arrival Time must be ≥ 0. ");
                    isRowValid = false;
                }
            } catch (NumberFormatException e) {
                rowError.append("Arrival Time must be an integer. ");
                isRowValid = false;
            }

            try {
                burst = Integer.parseInt(burstStr);
                if (burst <= 0) {
                    rowError.append("Burst Time must be > 0. ");
                    isRowValid = false;
                }
            } catch (NumberFormatException e) {
                rowError.append("Burst Time must be an integer. ");
                isRowValid = false;
            }

            try {
                priority = Integer.parseInt(priorityStr);
                if (priority < 1) {
                    rowError.append("Priority must be ≥ 1. ");
                    isRowValid = false;
                }
            } catch (NumberFormatException e) {
                rowError.append("Priority must be an integer. ");
                isRowValid = false;
            }

            if (isRowValid) {
                processList.add(new Process(pid, arrival, burst, priority));
            } else {
                errorMsg.append(rowError).append("\n");
            }
        }

        if (errorMsg.length() > 0) {
            JOptionPane.showMessageDialog(this, errorMsg.toString(), "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Scheduler scheduler = new Scheduler();
        List<String> gantt = scheduler.schedule(processList);

        List<String> ganttChart = new ArrayList<>();
        List<String> metrics = new ArrayList<>();
        for (String val : gantt) {
            if (val.startsWith("AVG") || val.startsWith("THROUGHPUT")) {
                metrics.add(val);
            } else {
                ganttChart.add(val);
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("%-6s%-8s%-8s%-8s%-8s\n", "PID", "CT", "TAT", "WT", "RT"));
        sb.append("------------------------------------------\n");
        for (Process p : processList) {
            sb.append(String.format("%-6s%-8d%-8d%-8d%-8d\n", p.pid, p.completionTime, p.getTurnaroundTime(),
                    p.getWaitingTime(), p.responseTime));
        }

        sb.append("\n");
        for (String metric : metrics) {
            sb.append(metric).append("\n");
        }

        outputArea.setText(sb.toString());
        ganttPanel.setGanttData(ganttChart);
    }
}

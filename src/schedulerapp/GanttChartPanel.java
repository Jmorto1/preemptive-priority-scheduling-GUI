package schedulerapp;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class GanttChartPanel extends JPanel {
    private List<String> gantt;
    private Map<String, Color> colorMap = new HashMap<>();

    private static final int BLOCK_WIDTH = 50; // fixed width for each grouped block
    private static final int BLOCK_HEIGHT = 40;
    private static final int LABEL_HEIGHT = 30;
    private static final int TIME_LABEL_HEIGHT = 20;

    public void setGanttData(List<String> gantt) {
        this.gantt = gantt;
        assignColors();
        revalidate();
        repaint();
    }

    public void clearChart() {
        gantt = null;
        colorMap.clear();
        revalidate();
        repaint();
    }

    private void assignColors() {
        colorMap.clear();
        if (gantt == null)
            return;
        Random rand = new Random(1234);
        for (String pid : gantt) {
            if (!colorMap.containsKey(pid)) {
                if (pid.equalsIgnoreCase("Idle")) {
                    colorMap.put(pid, new Color(200, 200, 200));
                } else {
                    colorMap.put(pid, new Color(
                            150 + rand.nextInt(100),
                            150 + rand.nextInt(100),
                            150 + rand.nextInt(100)));
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (gantt == null || gantt.isEmpty())
            return;

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        Font pidFont = new Font("Segoe UI", Font.BOLD, 14);
        FontMetrics pidFm = g2.getFontMetrics(pidFont);
        Font timeFont = new Font("Segoe UI", Font.PLAIN, 12);
        FontMetrics timeFm = g2.getFontMetrics(timeFont);

        int yPidLabel = LABEL_HEIGHT;
        int yBlock = yPidLabel + 5;
        int yTimeLabel = yBlock + BLOCK_HEIGHT + TIME_LABEL_HEIGHT - 5;

        int x = 0;
        int time = 0;

        // Group consecutive same processes
        List<String> groupedPids = new ArrayList<>();
        List<Integer> startTimes = new ArrayList<>();
        List<Integer> durations = new ArrayList<>();

        String prev = gantt.get(0);
        int start = 0;

        for (int i = 1; i < gantt.size(); i++) {
            String curr = gantt.get(i);
            if (!curr.equals(prev)) {
                groupedPids.add(prev);
                startTimes.add(start);
                durations.add(i - start);
                start = i;
                prev = curr;
            }
        }
        // Add last group
        groupedPids.add(prev);
        startTimes.add(start);
        durations.add(gantt.size() - start);

        for (int i = 0; i < groupedPids.size(); i++) {
            String pid = groupedPids.get(i);
            Color blockColor = colorMap.getOrDefault(pid, Color.LIGHT_GRAY);

            // Draw block
            g2.setColor(blockColor);
            g2.fillRect(x, yBlock, BLOCK_WIDTH, BLOCK_HEIGHT);

            g2.setColor(Color.DARK_GRAY);
            g2.drawRect(x, yBlock, BLOCK_WIDTH, BLOCK_HEIGHT);

            // Draw label
            g2.setFont(pidFont);
            String label = pid.toUpperCase();
            int labelWidth = pidFm.stringWidth(label);
            int labelX = x + (BLOCK_WIDTH - labelWidth) / 2;
            g2.setColor(Color.BLACK);
            g2.drawString(label, labelX, yPidLabel);

            // Draw start time
            g2.setFont(timeFont);
            String startTimeStr = String.valueOf(startTimes.get(i));
            int timeWidth = timeFm.stringWidth(startTimeStr);
            g2.drawString(startTimeStr, x - timeWidth / 2 + 2, yTimeLabel);

            x += BLOCK_WIDTH;
        }

        // Final time at the end
        String endTimeStr = String.valueOf(gantt.size());
        int timeWidth = timeFm.stringWidth(endTimeStr);
        g2.drawString(endTimeStr, x - timeWidth / 2 + 2, yTimeLabel);
    }

    @Override
    public Dimension getPreferredSize() {
        if (gantt == null || gantt.isEmpty()) {
            return new Dimension(600, BLOCK_HEIGHT + LABEL_HEIGHT + TIME_LABEL_HEIGHT + 30); // +10 height
        }

        // Count number of blocks (grouped by consecutive same processes)
        int blockCount = 1;
        for (int i = 1; i < gantt.size(); i++) {
            if (!gantt.get(i).equals(gantt.get(i - 1))) {
                blockCount++;
            }
        }

        int width = blockCount * BLOCK_WIDTH;
        int height = BLOCK_HEIGHT + LABEL_HEIGHT + TIME_LABEL_HEIGHT + 30; // +10 to avoid Gantt chart label overlap
        return new Dimension(width, height);
    }
}

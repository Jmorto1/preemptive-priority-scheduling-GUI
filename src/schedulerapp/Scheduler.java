package schedulerapp;

import java.util.ArrayList;
import java.util.List;

public class Scheduler {

    public List<String> schedule(List<Process> processes) {
        List<String> ganttChart = new ArrayList<>();
        int time = 0;

        while (true) {
            Process highestPriority = null;

            for (Process p : processes) {
                if (p.arrivalTime <= time && p.remainingTime > 0) {
                    if (highestPriority == null || p.priority < highestPriority.priority) {
                        highestPriority = p;
                    }
                }
            }

            if (highestPriority == null) {
                if (processes.stream().allMatch(p -> p.remainingTime == 0))
                    break;
                ganttChart.add("Idle");
                time++;
                continue;
            }

            if (highestPriority.responseTime == -1) {
                highestPriority.responseTime = time - highestPriority.arrivalTime;
            }

            ganttChart.add(highestPriority.pid);
            highestPriority.remainingTime--;
            time++;

            if (highestPriority.remainingTime == 0) {
                highestPriority.completionTime = time;
            }
        }

        // Compute averages
        double totalWT = 0, totalTAT = 0, totalRT = 0;
        int n = processes.size();
        for (Process p : processes) {
            totalWT += p.getWaitingTime();
            totalTAT += p.getTurnaroundTime();
            totalRT += p.responseTime;
        }
        double avgWT = totalWT / n;
        double avgTAT = totalTAT / n;
        double avgRT = totalRT / n;
        double throughput = (double) n / time;

        // Append metrics at the end of ganttChart list
        ganttChart.add(String.format("AVGWT=%.2f", avgWT));
        ganttChart.add(String.format("AVGTAT=%.2f", avgTAT));
        ganttChart.add(String.format("AVGRT=%.2f", avgRT));
        ganttChart.add(String.format("THROUGHPUT=%.2f", throughput));

        return ganttChart;
    }
}

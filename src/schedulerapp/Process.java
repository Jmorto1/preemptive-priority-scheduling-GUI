package schedulerapp;

public class Process {
    public String pid;
    public int arrivalTime;
    public int burstTime;
    public int remainingTime;
    public int priority;
    public int completionTime;
    public int responseTime = -1;  // Added field

    public Process(String pid, int arrivalTime, int burstTime, int priority) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
        this.priority = priority;
    }

    public int getTurnaroundTime() {
        return completionTime - arrivalTime;
    }

    public int getWaitingTime() {
        return getTurnaroundTime() - burstTime;
    }
}

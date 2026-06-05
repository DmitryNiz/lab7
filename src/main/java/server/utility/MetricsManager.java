package server.utility;

public class MetricsManager {
    private int successCount = 0;
    private int failureCount = 0;
    private long time = 0;

    public void success() {
        this.successCount++;
    }

    public void failure() {
        this.failureCount++;
    }

    public void addTime(long time) {
        this.time += time;
    }

    public long getAverageTime() {
        try {
            return this.time / (successCount);
        } catch (ArithmeticException e) {
            return this.time;
        }
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getFailureCount() {
        return failureCount;
    }

    public void setMetrics(int successCount, int failureCount, long time) {
        this.failureCount = failureCount;
        this.successCount = successCount;
        this.time = time;
    }
}


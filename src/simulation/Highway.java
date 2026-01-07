package simulation;

// Highway class represents the shared resource used by all vehicle threads.
// It stores the total distance travelled by ALL vehicles combined.

public class Highway {
    // Make it volatile so all threads see the latest value
    private volatile int totalDistance = 0;
    
    // Unsynchronized method - causes race condition in increments,
    public void addDistanceUnsafe(int distance) {
        int current = this.totalDistance;
        try { 
            Thread.sleep(5); 
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        this.totalDistance = current + distance;
    }
    
    // Synchronized method: it fixes the race condition
    public synchronized void addDistanceSafe(int distance) {
        this.totalDistance += distance;
    }
    
    public int getTotalDistance() {
        return this.totalDistance;
    }

    public void reset() {
        this.totalDistance = 0;
    }
}

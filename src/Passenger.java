import java.util.Date;

public final class Passenger {
    private final int number;
    private final int fromFloor;
    private final int toFloor;
    private final int weight;
    private final long callTime;

    public Passenger(int number, int fromFloor, int toFloor, int weight) {
        this.number = number;
        this.fromFloor = fromFloor;
        this.toFloor = toFloor;
        this.weight = weight;
        callTime = new Date().getTime();
    }

    public int getNumber() {
        return number;
    }

    public int getFromFloor() {
        return fromFloor;
    }

    public int getToFloor() {
        return toFloor;
    }

    public int getWeight() {
        return weight;
    }

    public int getDirection() {
        return toFloor > fromFloor ? 1 : -1;
    }

    public long getWaitingTime() {
        return Math.max(0, new Date().getTime() - callTime);
    }
}

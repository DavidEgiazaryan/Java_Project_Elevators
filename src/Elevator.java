import java.util.Date;

public final class Elevator implements Runnable {
    private static final int FLOOR_TIME = 150;
    private static final int DOOR_TIME = 100;

    private final int number;
    private final int capacity;
    private final ElevatorRoute route;
    private int nextFloor = 1;
    private long readyAt;
    private boolean finished;
    private int delivered;
    private long floorsPassed;
    private long totalWait;
    private long maxWait;

    public Elevator(int number, int capacity) {
        this.number = number;
        this.capacity = capacity;
        route = new ElevatorRoute(capacity);
    }

    public int getNumber() {
        return number;
    }

    public int getCapacity() {
        return capacity;
    }

    public synchronized void addRequest(Passenger passenger) {
        route.add(passenger);
        notifyAll();
    }

    public synchronized void finishRequests() {
        finished = true;
        notifyAll();
    }

    public synchronized long estimateWait(Passenger request) {
        ElevatorRoute copy = new ElevatorRoute(route);
        copy.add(request);
        long time = Math.max(0, readyAt - new Date().getTime());
        copy.setFloor(nextFloor);

        while (true) {
            boolean stop = false;
            while (copy.leave() != null) {
                stop = true;
            }
            Passenger passenger = copy.board();
            while (passenger != null) {
                if (passenger == request) {
                    return time;
                }
                stop = true;
                passenger = copy.board();
            }
            if (stop) {
                time += DOOR_TIME;
            }
            int floor = copy.getNextStop();
            int distance = Math.max(floor - copy.getFloor(), copy.getFloor() - floor);
            time += (long) distance * FLOOR_TIME;
            copy.setFloor(floor);
        }
    }

    @Override
    public void run() {
        try {
            while (true) {
                boolean doorsOpen;
                int delay;
                synchronized (this) {
                    while (route.isEmpty() && !finished) {
                        wait();
                    }
                    if (route.isEmpty()) {
                        return;
                    }
                    doorsOpen = serveFloor();
                    if (!doorsOpen) {
                        nextFloor = route.getFloor() + route.getTravelDirection();
                    }
                    delay = doorsOpen ? DOOR_TIME : FLOOR_TIME;
                    readyAt = new Date().getTime() + delay;
                }

                Thread.sleep(delay);

                synchronized (this) {
                    readyAt = 0;
                    if (doorsOpen) {
                        System.out.printf("Лифт %d закрывает двери. Вес %d из %d кг.%n",
                                number, route.getLoad(), capacity);
                    } else {
                        route.setFloor(nextFloor);
                        floorsPassed++;
                    }
                }
            }
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
        }
    }

    private boolean serveFloor() {
        boolean stop = false;
        Passenger passenger = route.leave();
        while (passenger != null) {
            stop = true;
            delivered++;
            System.out.printf("Лифт %d, этаж %d. Пассажир %d вышел.%n",
                    number, route.getFloor(), passenger.getNumber());
            passenger = route.leave();
        }
        passenger = route.board();
        while (passenger != null) {
            stop = true;
            long waitTime = passenger.getWaitingTime();
            totalWait += waitTime;
            maxWait = Math.max(maxWait, waitTime);
            System.out.printf("Лифт %d, этаж %d. Пассажир %d вошёл и выбрал этаж %d.%n",
                    number, route.getFloor(), passenger.getNumber(), passenger.getToFloor());
            passenger = route.board();
        }
        return stop;
    }

    public int getDelivered() {
        return delivered;
    }

    public long getFloorsPassed() {
        return floorsPassed;
    }

    public long getTotalWait() {
        return totalWait;
    }

    public long getMaxWait() {
        return maxWait;
    }
}

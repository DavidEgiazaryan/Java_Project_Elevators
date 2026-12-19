import java.util.ArrayList;
import java.util.Iterator;

final class ElevatorRoute {
    private final int capacity;
    private final ArrayList<Passenger> waiting = new ArrayList<>();
    private final ArrayList<Passenger> inside = new ArrayList<>();
    private int floor = 1;
    private int load;

    ElevatorRoute(int capacity) {
        this.capacity = capacity;
    }

    ElevatorRoute(ElevatorRoute route) {
        capacity = route.capacity;
        floor = route.floor;
        load = route.load;
        waiting.addAll(route.waiting);
        inside.addAll(route.inside);
    }

    void add(Passenger passenger) {
        waiting.add(passenger);
    }

    boolean isEmpty() {
        return waiting.isEmpty() && inside.isEmpty();
    }

    int getFloor() {
        return floor;
    }

    void setFloor(int floor) {
        this.floor = floor;
    }

    int getLoad() {
        return load;
    }

    Passenger leave() {
        Iterator<Passenger> iterator = inside.iterator();
        while (iterator.hasNext()) {
            Passenger passenger = iterator.next();
            if (passenger.getToFloor() == floor) {
                iterator.remove();
                load -= passenger.getWeight();
                return passenger;
            }
        }
        return null;
    }

    Passenger board() {
        if (waiting.isEmpty()) {
            return null;
        }
        int direction = getTravelDirection();

        Iterator<Passenger> iterator = waiting.iterator();
        while (iterator.hasNext()) {
            Passenger passenger = iterator.next();
            if (passenger.getFromFloor() == floor && passenger.getDirection() == direction
                    && passenger.getWeight() <= capacity - load) {
                iterator.remove();
                inside.add(passenger);
                load += passenger.getWeight();
                return passenger;
            }
        }
        return null;
    }

    int getTravelDirection() {
        if (!inside.isEmpty()) {
            return inside.get(0).getDirection();
        }
        Passenger first = waiting.get(0);
        if (first.getFromFloor() == floor) {
            return first.getDirection();
        }
        return first.getFromFloor() > floor ? 1 : -1;
    }

    int getNextStop() {
        int direction = getTravelDirection();
        int distance = Integer.MAX_VALUE;
        if (inside.isEmpty()) {
            distance = (waiting.get(0).getFromFloor() - floor) * direction;
        }
        for (Passenger passenger : inside) {
            distance = Math.min(distance, (passenger.getToFloor() - floor) * direction);
        }
        for (Passenger passenger : waiting) {
            int pickupDistance = (passenger.getFromFloor() - floor) * direction;
            if (pickupDistance > 0 && pickupDistance < distance
                    && passenger.getDirection() == direction && passenger.getWeight() <= capacity - load) {
                distance = pickupDistance;
            }
        }
        return floor + direction * distance;
    }
}

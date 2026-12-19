import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Scanner;

public class Main {
    private static final int MAX_ELEVATORS = 100;

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            int floorCount = readNumber(scanner, "Количество этажей", 2);
            int elevatorCount = readNumber(scanner, "Количество лифтов (до " + MAX_ELEVATORS + ")", 1);
            while (elevatorCount > MAX_ELEVATORS) {
                System.out.println("Можно указать не больше " + MAX_ELEVATORS + " лифтов.");
                elevatorCount = readNumber(scanner, "Количество лифтов", 1);
            }
            Elevator[] elevators = new Elevator[elevatorCount];
            for (int i = 0; i < elevators.length; i++) {
                int capacity = readNumber(scanner, "Грузоподъёмность лифта " + (i + 1) + " (кг)", 1);
                elevators[i] = new Elevator(i + 1, capacity);
            }
            int callCount = readNumber(scanner, "Количество вызовов", 1);
            int minDelay = readNumber(scanner, "Минимальный интервал между вызовами (мс)", 1);
            int maxDelay = readNumber(scanner, "Максимальный интервал между вызовами (мс)", minDelay);
            int minWeight = readNumber(scanner, "Минимальный вес пассажира (кг)", 1);
            int maxWeight = readNumber(scanner, "Максимальный вес пассажира (кг)", minWeight);

            runSimulation(elevators, floorCount, callCount, minDelay, maxDelay, minWeight, maxWeight);
        } catch (NoSuchElementException error) {
            System.out.println("Ввод закончился до настройки симуляции.");
        } catch (InterruptedException error) {
            System.out.println("Симуляция прервана.");
            Thread.currentThread().interrupt();
        }
    }

    private static int readNumber(Scanner scanner, String prompt, int minimum) {
        while (true) {
            System.out.print(prompt + ": ");
            if (scanner.hasNextInt()) {
                int number = scanner.nextInt();
                if (number >= minimum) {
                    return number;
                }
            } else {
                scanner.next();
            }
            System.out.println("Введите целое число от " + minimum + ".");
        }
    }

    private static void runSimulation(Elevator[] elevators, int floorCount, int callCount,
                                      int minDelay, int maxDelay, int minWeight, int maxWeight)
            throws InterruptedException {
        Thread[] threads = new Thread[elevators.length];
        for (int i = 0; i < elevators.length; i++) {
            threads[i] = new Thread(elevators[i]);
            threads[i].start();
        }

        Random random = new Random();
        int rejected = 0;
        System.out.println();
        try {
            for (int i = 0; i < callCount; i++) {
                Thread.sleep(randomBetween(random, minDelay, maxDelay));
                int fromFloor = randomBetween(random, 1, floorCount);
                int toFloor = randomBetween(random, 1, floorCount - 1);
                if (toFloor >= fromFloor) {
                    toFloor++;
                }
                int weight = randomBetween(random, minWeight, maxWeight);
                Passenger passenger = new Passenger(i + 1, fromFloor, toFloor, weight);
                if (!sendRequest(elevators, passenger)) {
                    rejected++;
                }
            }
        } finally {
            for (Elevator elevator : elevators) {
                elevator.finishRequests();
            }
        }

        for (Thread thread : threads) {
            thread.join();
        }
        printReport(elevators, callCount, rejected);
    }

    private static int randomBetween(Random random, int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    private static boolean sendRequest(Elevator[] elevators, Passenger passenger) {
        String direction = passenger.getDirection() == 1 ? "вверх" : "вниз";
        System.out.printf("Вызов %d с этажа %d, %s. Вес пассажира %d кг.%n",
                passenger.getNumber(), passenger.getFromFloor(), direction, passenger.getWeight());

        Elevator best = null;
        long bestWait = Long.MAX_VALUE;
        for (Elevator elevator : elevators) {
            if (passenger.getWeight() <= elevator.getCapacity()) {
                long wait = elevator.estimateWait(passenger);
                if (wait < bestWait) {
                    best = elevator;
                    bestWait = wait;
                }
            }
        }
        if (best == null) {
            System.out.printf("Вызов %d отклонён. Вес выше грузоподъёмности всех лифтов.%n",
                    passenger.getNumber());
            return false;
        }
        System.out.printf("На вызов %d назначен лифт %d. Ожидание по маршруту %d мс.%n",
                passenger.getNumber(), best.getNumber(), bestWait);
        best.addRequest(passenger);
        return true;
    }

    private static void printReport(Elevator[] elevators, int calls, int rejected) {
        int delivered = 0;
        long totalWait = 0;
        long maxWait = 0;
        System.out.println();
        System.out.println("Итоговый отчёт");
        for (Elevator elevator : elevators) {
            delivered += elevator.getDelivered();
            totalWait += elevator.getTotalWait();
            maxWait = Math.max(maxWait, elevator.getMaxWait());
            System.out.printf("Лифт %d. Перевезено пассажиров: %d. Пройдено этажей: %d.%n",
                    elevator.getNumber(), elevator.getDelivered(), elevator.getFloorsPassed());
        }
        System.out.println("Всего вызовов: " + calls);
        System.out.println("Выполнено: " + delivered);
        System.out.println("Отклонено по весу: " + rejected);
        if (delivered > 0) {
            System.out.printf("Среднее ожидание: %.1f мс.%n", (double) totalWait / delivered);
            System.out.println("Максимальное ожидание: " + maxWait + " мс.");
        }
    }
}

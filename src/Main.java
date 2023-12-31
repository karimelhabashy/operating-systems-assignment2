import java.io.FileWriter;
import java.io.IOException;
import java.util.Queue;
import java.util.LinkedList;
import java.util.Scanner;

class Synchronization {
    private int value;

    public Synchronization(int initialValue) {
        this.value = initialValue;
    }

    public synchronized void waitOperation() {
        value--;
        if (value < 0) {
            try {
                wait();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public synchronized void signalOperation() {
        value++;
        if (value <= 0) {
            notify();
        }
    }
}

class Router {
    private int maxConnections;
    private int currentConnections;
    private Queue<Device> waitingDevices;
    private Synchronization connectionSemaphore;

    public Router(int maxConnections) {
        this.maxConnections = maxConnections;
        this.currentConnections = 0;
        this.waitingDevices = new LinkedList<>();
        this.connectionSemaphore = new Synchronization(maxConnections);
    }

    public void occupyConnection(Device device) {
        connectionSemaphore.waitOperation();
        synchronized (this) {
            currentConnections++;
            System.out.println("- Connection " + currentConnections + ": " + device.getName1() + " Occupied");
        }
    }

    public void releaseConnection(String deviceName) {
        synchronized (this) {
            currentConnections--;
            System.out.println("- Connection " + (currentConnections + 1) + ": " + deviceName + " Logged out");
        }

        if (!waitingDevices.isEmpty()) {
            Device waitingDevice = waitingDevices.poll();
            waitingDevice.connect(this);
        }

        connectionSemaphore.signalOperation();
    }

    public void addToWaitingList(Device device) {
        waitingDevices.add(device);
    }

    public int getCurrentConnections() {
        return currentConnections;
    }

    public int getMaxConnections() {
        return maxConnections;
    }
}


class Device extends Thread {
    private String name;
    private String type;
    private Router router;

    public Device(String name, String type, Router router) {
        this.name = name;
        this.type = type;
        this.router = router;
    }

    public String getName1() {
        return name;
    }

    public void connect(Router router) {
        router.occupyConnection(this);
        System.out.println("- Connection " + router.getCurrentConnections() + ": " + name + " login");

        // Simulate online activity with random waiting time
        try {
            Thread.sleep((long) (Math.random() * 5000));
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("- Connection " + router.getCurrentConnections() + ": " + name + " performs online activity");
        router.releaseConnection(name);
    }

    @Override
    public void run() {
        System.out.println("- (" + name + ")(" + type + ") arrived");
        if (router.getCurrentConnections() < router.getMaxConnections()) {
            connect(router);
        } else {
            System.out.println("- " + name + " arrived and waiting");
            router.addToWaitingList(this);
        }
    }
}

class Network {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("What is the number of Wi-Fi Connections? ");
        int maxConnections = scanner.nextInt();
        scanner.nextLine();

        System.out.print("What is the number of devices Clients want to connect? ");
        int totalDevices = scanner.nextInt();
        scanner.nextLine();

        Router router = new Router(maxConnections);
        Device[] devices = new Device[totalDevices];

        for (int i = 0; i < totalDevices; i++) {
            System.out.print("Enter the name and type of device (e.g., C1 mobile): ");
            String[] input = scanner.nextLine().split(" ");
            String name = input[0];
            String type = input[1];
            devices[i] = new Device(name, type, router);
        }

        try {
            FileWriter fileWriter = new FileWriter("output_logs.txt");

            for (Device device : devices) {
                device.start();
                fileWriter.write(device.getName1() + " started.\n");
            }

            fileWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
        }

        scanner.close();
    }
}

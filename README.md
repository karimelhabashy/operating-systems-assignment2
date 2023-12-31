# Operating Systems — Assignment 2: Router Connection Management with Synchronization

Java multithreading simulation of a Wi-Fi router managing multiple device connections using a custom semaphore implementation.

## How it works

- **`Synchronization` class**: A manual semaphore built using Java's `synchronized` keyword with `wait()` and `notify()`. `waitOperation()` decrements the counter and blocks if it goes negative; `signalOperation()` increments and wakes a waiting thread.
- **`Router` class**: Maintains a connection count and a waiting queue. When a device wants to connect, it acquires the semaphore. If the router is full, the device is queued and connected when a slot is freed.
- **`Device` extends Thread**: Each device runs in its own thread, connects to the router, simulates online activity with a random delay, then releases the connection.

## Run
```bash
javac src/Main.java
java Network
```
**Input prompts:**
```
What is the number of Wi-Fi Connections? [n]
What is the number of devices? [m]
Enter the name and type of device (e.g., C1 mobile)
```

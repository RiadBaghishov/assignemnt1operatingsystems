Assignment 1: Readers-Writers Problem with Load Balancing

Overview
This project implements a readers-writer synchronization system using Java threads.

Features
- Writer priority over readers
- Load balancing across 3 replicas
- Thread-safe synchronization using synchronized, wait(), notifyAll()
- Detailed logging of all operations

Files
Main.java – starts the simulation
ReplicaManager.java – synchronization logic
ReaderTask.java – reader thread behavior
WriterTask.java – writer thread behavior

Compilation
javac -d out *.java

Run
java -cp out Main

Output
Logs stored in data/log.txt
Replicas stored in:
data/replica1.txt
data/replica2.txt
data/replica3.txt
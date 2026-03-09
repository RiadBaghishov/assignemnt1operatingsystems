import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.Arrays;

public class ReplicaManager {

    private final Path[] replicas;
    private final Path logFile;

    private final int[] activeReaders = new int[3];

    private boolean writerActive = false;
    private int waitingWriters = 0;

    public ReplicaManager(Path[] replicas, Path logFile) {
        this.replicas = replicas;
        this.logFile = logFile;
    }

    public synchronized int enterRead(String readerName) throws InterruptedException {

        while (writerActive || waitingWriters > 0) {
            wait();
        }

        int replicaIndex = getLeastLoadedReplica();

        activeReaders[replicaIndex]++;

        logState("READ-ENTER", readerName + " started reading replica " + (replicaIndex + 1));

        return replicaIndex;
    }

    public String readReplica(int replicaIndex) throws IOException {
        return Files.readString(replicas[replicaIndex]);
    }

    public synchronized void exitRead(String readerName, int replicaIndex) {

        activeReaders[replicaIndex]--;

        logState("READ-EXIT", readerName + " finished reading replica " + (replicaIndex + 1));

        if (getTotalReaders() == 0) {
            notifyAll();
        }
    }

    public synchronized void enterWrite(String writerName) throws InterruptedException {

        waitingWriters++;

        while (writerActive || getTotalReaders() > 0) {
            wait();
        }

        waitingWriters--;

        writerActive = true;

        logState("WRITE-ENTER", writerName + " started writing");
    }

    public void writeAllReplicas(String newContent) throws IOException {

        for (Path replica : replicas) {
            Files.writeString(
                    replica,
                    newContent,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            );
        }
    }

    public synchronized void exitWrite(String writerName, String newContent) {

        writerActive = false;

        logState("WRITE-EXIT", writerName + " finished writing. New content: " + newContent);

        notifyAll();
    }

    private int getLeastLoadedReplica() {

        int minIndex = 0;

        for (int i = 1; i < activeReaders.length; i++) {

            if (activeReaders[i] < activeReaders[minIndex]) {
                minIndex = i;
            }
        }

        return minIndex;
    }

    private int getTotalReaders() {

        int total = 0;

        for (int count : activeReaders) {
            total += count;
        }

        return total;
    }

    private synchronized void logState(String action, String details) {

        try {

            StringBuilder snapshot = new StringBuilder();

            for (int i = 0; i < replicas.length; i++) {

                String content = Files.readString(replicas[i]).replace("\n", "\\n");

                snapshot.append("Replica")
                        .append(i + 1)
                        .append("=\"")
                        .append(content)
                        .append("\"");

                if (i < replicas.length - 1) {
                    snapshot.append(", ");
                }
            }

            String logEntry = String.format(
                    "[%s] %s | %s | readers=%s | writerActive=%s | %s%n",
                    LocalDateTime.now(),
                    action,
                    details,
                    Arrays.toString(activeReaders),
                    writerActive,
                    snapshot
            );

            Files.writeString(
                    logFile,
                    logEntry,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
import java.io.IOException;
import java.nio.file.*;
import java.util.Random;

public class Main {
    public static void main(String[] args) throws Exception {
        Path dataDir = Paths.get("data");

        if (!Files.exists(dataDir)) {
            Files.createDirectories(dataDir);
        }

        Path[] replicas = new Path[] {
                dataDir.resolve("replica1.txt"),
                dataDir.resolve("replica2.txt"),
                dataDir.resolve("replica3.txt")
        };

        Path logFile = dataDir.resolve("log.txt");

        initializeReplicas(replicas);
        initializeLog(logFile);

        ReplicaManager manager = new ReplicaManager(replicas, logFile);

        int totalReaders = 20;
        int totalWrites = 8;

        Thread writerThread = new Thread(new WriterTask(manager, totalWrites), "Writer-1");
        writerThread.start();

        // Spawn readers
        Random random = new Random();

        for (int i = 1; i <= totalReaders; i++) {
            Thread.sleep(300 + random.nextInt(700));

            Thread readerThread = new Thread(new ReaderTask(manager, i), "Reader-" + i);
            readerThread.start();
        }

        writerThread.join();

        // Give remaining readers time to finish
        Thread.sleep(5000);

        System.out.println("Simulation finished.");
        System.out.println("Check the data folder for replica files and log.txt");
    }

    private static void initializeReplicas(Path[] replicas) throws IOException {
        String initialContent = "Initial shared content";
        for (Path replica : replicas) {
            Files.writeString(replica, initialContent,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);
        }
    }

    private static void initializeLog(Path logFile) throws IOException {
        Files.writeString(logFile, "===== LOG START =====\n",
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);
    }
}
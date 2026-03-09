import java.util.Random;

public class ReaderTask implements Runnable {
    private final ReplicaManager manager;
    private final int readerId;
    private final Random random = new Random();

    public ReaderTask(ReplicaManager manager, int readerId) {
        this.manager = manager;
        this.readerId = readerId;
    }

    @Override
    public void run() {
        String readerName = "Reader-" + readerId;
        int replicaIndex = -1;

        try {
            // Request access
            replicaIndex = manager.enterRead(readerName);
            Thread.sleep(500 + random.nextInt(1000));
            String content = manager.readReplica(replicaIndex);

            System.out.println(readerName + " read from replica "
                    + (replicaIndex + 1) + ": " + content);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println(readerName + " was interrupted.");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (replicaIndex != -1) {
                manager.exitRead(readerName, replicaIndex);
            }
        }
    }
}
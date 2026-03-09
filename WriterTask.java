import java.util.Random;

public class WriterTask implements Runnable {
    private final ReplicaManager manager;
    private final int totalWrites;
    private final Random random = new Random();

    public WriterTask(ReplicaManager manager, int totalWrites) {
        this.manager = manager;
        this.totalWrites = totalWrites;
    }

    @Override
    public void run() {
        String writerName = "Writer-1";

        for (int i = 1; i <= totalWrites; i++) {
            try {
    
                Thread.sleep(1500 + random.nextInt(2000));

                manager.enterWrite(writerName);

                String newContent = "Written by " + writerName
                        + " | version " + i
                        + " | time=" + System.currentTimeMillis();


                Thread.sleep(700 + random.nextInt(800));

                manager.writeAllReplicas(newContent);

                System.out.println(writerName + " updated all replicas: " + newContent);

                manager.exitWrite(writerName, newContent);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println(writerName + " was interrupted.");
                return;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
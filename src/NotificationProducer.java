/**
 * Producer thread responsible for posting notification alerts into the shared buffer.
 */
public class NotificationProducer implements Runnable {

    private final NotificationBuffer buffer;
    private final String message;

    public NotificationProducer(NotificationBuffer buffer, String message) {
        this.buffer = buffer;
        this.message = message;
    }

    @Override
    public void run() {
        try {
            buffer.produce(message);
        } catch (InterruptedException e) {
            System.err.println("[Producer] Thread interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}

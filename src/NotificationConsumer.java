/**
 * Consumer thread responsible for listening and processing alerts from the shared buffer.
 */
public class NotificationConsumer implements Runnable {

    private final NotificationBuffer buffer;

    public NotificationConsumer(NotificationBuffer buffer) {
        this.buffer = buffer;
    }

    @Override
    public void run() {
        try {
            String received = buffer.consume();
            System.out.println("[Notification Service] Delivered alert: " + received);
        } catch (InterruptedException e) {
            System.err.println("[Consumer] Thread interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
}

/**
 * Thread-safe bounded buffer for asynchronous notification dispatch.
 * Implements the classic Producer-Consumer pattern using intrinsic locks,
 * wait(), and notifyAll().
 */
public class NotificationBuffer {

    private String message;
    private boolean hasMessage = false;

    public synchronized void produce(String msg) throws InterruptedException {
        while (hasMessage) {
            wait();
        }

        this.message = msg;
        this.hasMessage = true;
        System.out.println("[Notification Service] Event queued: " + msg);
        notifyAll();
    }

    public synchronized String consume() throws InterruptedException {
        while (!hasMessage) {
            wait();
        }

        String readMessage = this.message;
        this.hasMessage = false;
        notifyAll();
        return readMessage;
    }
}

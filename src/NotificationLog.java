import java.util.ArrayList;
import java.util.List;

public class NotificationLog {

    public static class Entry {
        private final String message;
        private boolean delivered;

        public Entry(String message) {
            this.message   = message;
            this.delivered = false;
        }

        public String  getMessage()    { return message;   }
        public boolean isDelivered()   { return delivered; }
        public void    markDelivered() { delivered = true; }
    }

    private final List<Entry> entries = new ArrayList<>();

    public synchronized void addEntry(String message) {
        entries.add(new Entry(message));
    }

    public synchronized List<Entry> getAll() {
        return new ArrayList<>(entries);
    }

    public synchronized List<Entry> getPending() {
        List<Entry> pending = new ArrayList<>();
        for (Entry e : entries) {
            if (!e.isDelivered()) pending.add(e);
        }
        return pending;
    }

    public synchronized List<Entry> getDelivered() {
        List<Entry> delivered = new ArrayList<>();
        for (Entry e : entries) {
            if (e.isDelivered()) delivered.add(e);
        }
        return delivered;
    }

    public synchronized int totalCount() { return entries.size(); }
}

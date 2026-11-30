import java.util.List;

// Generic class demonstrating Java Generics with Bounded Type Parameters (<T extends Printable>)
public class GenericPrinter<T extends Printable> {

    public void print(T item) {
        if (item != null) {
            item.printDetails();
        } else {
            System.out.println("No details available (null record).");
        }
    }

    public void printAll(List<T> items) {
        if (items == null || items.isEmpty()) {
            System.out.println("No records found.");
            return;
        }

        for (int i = 0; i < items.size(); i++) {
            System.out.println("--- Record #" + (i + 1) + " ---");
            items.get(i).printDetails();
        }
    }
}

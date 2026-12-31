import java.util.*;

public class Menu {
    // A review queue exists only for the lifetime of this menu.
    record Entry(String license, String code) {}
    public static void main(String[] args) {
        ArrayList<Entry> queue = new ArrayList<>();
        try (Scanner input = new Scanner(System.in)) {
            System.out.println("1 Add | 2 Display | 3 Remove | 4 List | 0 Exit");
            while (true) {
                System.out.print("Choice: ");
                if (!input.hasNextLine()) return;
                String choice = input.nextLine().strip();
                if (choice.equals("0")) return;
                if (choice.equals("4")) {
                    if (queue.isEmpty()) System.out.println("Queue empty.");
                    for (Entry item : queue) System.out.println(item);
                    continue;
                }
                if (!choice.matches("[123]")) {
                    System.out.println("Choose 0 to 4.");
                    continue;
                }
                System.out.print("License and code: ");
                if (!input.hasNextLine()) return;
                String[] pair = Protocol.clean(input.nextLine()).split("\\s+");
                if (pair.length != 2 || !Protocol.error(pair[0], pair[1]).isEmpty()) {
                    System.out.println("Enter two valid IDs, e.g. L101 V02.");
                    continue;
                }
                Entry item = new Entry(pair[0], pair[1]);
                // Record equality compares both fields, avoiding ambiguous removal.
                int index = queue.indexOf(item);
                if (choice.equals("1")) {
                    if (index >= 0) System.out.println("Already queued.");
                    else {
                        queue.add(item);
                        System.out.println("Added.");
                    }
                } else if (index < 0) System.out.println("Entry not found.");
                else if (choice.equals("2")) System.out.println(queue.get(index));
                else System.out.println("Removed " + queue.remove(index));
            }
        }
    }
}

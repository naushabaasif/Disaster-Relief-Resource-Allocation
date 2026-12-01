import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

public class DataLogger {
    private static final String AUDIT_FILE = "data/audit_log.txt";
    private static final String DISPATCH_FILE = "data/dispatch_log.txt";
    private static final String INVENTORY_FILE = "data/inventory_log.txt";

    private static String timeStamp() {
        return "[" + LocalDateTime.now() + "] ";
    }

    public static void logAudit(String message) {
        write(AUDIT_FILE, timeStamp() + message);
    }

    public static void logDispatch(DispatchRecord record) {
        write(DISPATCH_FILE, record.toString());
    }

    public static void logInventory(List<Supply> inventory) {
        write(INVENTORY_FILE, "---- Inventory State " + timeStamp() + " ----");
        for (Supply s : inventory) {
            write(INVENTORY_FILE, s.toString());
        }
        write(INVENTORY_FILE, "----------------------------------------\n");
    }

    private static void write(String file, String text) {
        try (FileWriter fw = new FileWriter(file, true)) {
            fw.write(text + "\n");
        } catch (IOException e) {
            System.out.println("File error: " + file);
        }
    }
}
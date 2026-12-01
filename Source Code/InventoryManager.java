import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.io.*;
public class InventoryManager {
    private final List<Supply> inventory = new ArrayList<>();

    public List<Supply> getInventory() {
        return inventory;
    }
    public void addItem(Supply supply) {
        this.inventory.add(supply);
    }
    public Supply findItem(String itemName){
        for (Supply supply : this.inventory) {
            if (supply.getItemName().equals(itemName)) {
                return supply;
            }
        }
        return null;
    }
    public void deductSupply(Supply supply) throws Exception {
        Supply s = findItem(supply.getItemName());
        if (s == null)
            throw new Exception("Supply Not Found");

        s.reduceQuantity(supply.getQuantity());
        DataLogger.logAudit("Deducted " + supply.getQuantity() + " of " + supply.getItemName());
        DataLogger.logInventory(inventory);
        saveInventoryState();
    }

    public void restoreSupply(Supply supply) throws Exception {
        Supply s = findItem(supply.getItemName());
        if (s == null) throw new Exception("Supply not found");

        s.addQuantity(supply.getQuantity());
        DataLogger.logAudit("Restored " + supply.getQuantity() + " of " + supply.getItemName());
        DataLogger.logInventory(inventory);
        saveInventoryState();
    }

    public void restockSupply(String itemName, int amount) throws Exception {
        Supply s = findItem(itemName);
        if (s == null)
            throw new Exception("Supply not found");
        s.addQuantity(amount);
        DataLogger.logAudit("Restocked " + amount + " of " + itemName);
        DataLogger.logInventory(inventory);
        saveInventoryState();
        System.out.println("Successfully restocked "+amount+ " units of "+itemName);
    }

    public void showInventory(){
        System.out.println("\n--- CURRENT INVENTORY ---");
        if (inventory.isEmpty()){
            System.out.println("No inventory available");
        }else {
            inventory.forEach(System.out::println);
        }
        System.out.println("-------------------------");
    }


    public void saveInventoryState() {
        try (FileWriter fw = new FileWriter("data/inventory_data.txt", false)) {
            for (Supply s : inventory) {
                fw.write(s.getItemName() + "," + s.getQuantity() + "\n");
            }
        } catch (IOException e) {
            System.out.println("Error saving inventory.");
        }
    }

    public void loadInventory() {
        File file = new File("data/inventory_data.txt");
        if (!file.exists())
            return;
        inventory.clear();

        try (Scanner fs = new Scanner(file)) {
            while (fs.hasNextLine()) {
                String line = fs.nextLine().trim();
                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split(",");
                if (parts.length == 2) {
                    inventory.add(new Supply(parts[0], Integer.parseInt(parts[1])));
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading inventory.");
        }
    }

}
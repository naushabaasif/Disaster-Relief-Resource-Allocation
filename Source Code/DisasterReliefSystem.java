import java.util.Scanner;
public class DisasterReliefSystem {
    private static int safeIntInput(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = sc.nextInt();
                sc.nextLine();
                return value;
            } catch (Exception e) {
                System.out.println("Invalid input. Please enter a number.");
                sc.nextLine();
            }
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        InventoryManager inventory = new InventoryManager();
        AreaManager areaManager = new AreaManager();
        DispatchManager dispatchManager = new DispatchManager(inventory);

        inventory.loadInventory();
        areaManager.loadAreas();

        if (inventory.getInventory().isEmpty()) {
            inventory.addItem(new Supply("Food Boxes", 1500));
            inventory.addItem(new Supply("First Aid Kits", 300));
            inventory.addItem(new Supply("Water Bottles", 10000));
            inventory.saveInventoryState();
        }

        DataLogger.logAudit("System Initialized");
        System.out.println("\n=== DISASTER RELIEF MANAGEMENT SYSTEM ===");

        while (true) {
            System.out.println("\n=== MAIN MENU ===");
            System.out.println("1. Add Disaster Area");
            System.out.println("2. Dispatch Supplies");
            System.out.println("3. Undo Last Dispatch");
            System.out.println("4. Show Inventory");
            System.out.println("5. Restock Inventory");
            System.out.println("6. Exit");

            int choice = safeIntInput(sc, "\nChoice: ");

            try {
                switch (choice) {
                    case 1 -> {
                        System.out.print("Area Name: ");
                        String name = sc.nextLine();

                        int pop = safeIntInput(sc, "Population: ");
                        int inj = safeIntInput(sc, "Injuries: ");

                        int sev;
                        do {
                            sev = safeIntInput(sc, "Severity (1–10): ");
                            if (sev < 1 || sev > 10)
                                System.out.println("Severity must be between 1 and 10.");
                        } while (sev < 1 || sev > 10);

                        DisasterArea area = new DisasterArea(name, pop, inj, sev);
                        areaManager.addArea(area);

                        DataLogger.logAudit("Added area: " + name + " Severity: " + sev);
                        System.out.println("Area added successfully.");
                    }
                    case 2 -> {

                        DisasterArea area = areaManager.serveNextArea();
                        System.out.println("\nDispatching to:");
                        System.out.println(area);

                        int batchId = dispatchManager.startNewBatch();

                        int food = safeIntInput(sc, "Food Boxes: ");
                        int medical = safeIntInput(sc, "First Aid Kits: ");
                        int water = safeIntInput(sc, "Water Bottles: ");

                        if(food > 0)
                            dispatchManager.dispatch(area, new Supply("Food Boxes", food), batchId);

                        if (medical > 0)
                            dispatchManager.dispatch(area, new Supply("First Aid Kits", medical), batchId);

                        if (water > 0)
                            dispatchManager.dispatch(area, new Supply("Water Bottles", water), batchId);

                        areaManager.confirmAreasServed();
                        System.out.println("Dispatch completed.");
                    }
                    case 3 -> {
                        dispatchManager.undoLastDispatch(areaManager);
                        System.out.println("Last dispatch undone.");
                    }
                    case 4 -> inventory.showInventory();
                    case 5 -> {
                        System.out.println("\n--- RESTOCK INVENTORY ---");
                        inventory.showInventory();

                        System.out.print("\nEnter item name to restock: ");
                        String itemName = sc.nextLine();

                        int amount = safeIntInput(sc, "Enter quantity to add: ");
                        if (amount <= 0) {
                            System.out.println("Amount must be positive.");
                            break;
                        }

                        inventory.restockSupply(itemName, amount);
                    }
                    case 6 -> {
                        DataLogger.logAudit("System shutdown All data saved");
                        System.out.println("Exiting system...");
                        return;
                    }
                    default -> System.out.println("Invalid menu option.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
                DataLogger.logAudit("Error occurred: " + e.getMessage());
            }
        }
    }
}
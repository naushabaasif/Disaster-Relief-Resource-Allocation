import java.io.*;
import java.util.Scanner;

public class DispatchManager {
    private InventoryManager inventory;
    private Stack<DispatchRecord> history;
    private int currentbatchId = 1;

    public DispatchManager(InventoryManager inventory) {
        this.inventory = inventory;
        this.history = new Stack<>();
        loadHistory();
    }

    public int startNewBatch() {
        return currentbatchId++;
    }


    public void dispatch(DisasterArea area, Supply supply, int batchId) throws Exception {
        inventory.deductSupply(supply);
        DispatchRecord record = new DispatchRecord(area, supply, supply.getQuantity(),  batchId);

        history.push(record);
        DataLogger.logDispatch(record);
        saveHistory();
    }

    public void undoLastDispatch(AreaManager areaManager) throws Exception {
        if (history.isEmpty())
            throw new Exception("No dispatch to undo.");

        int lastBatchId = history.peek().getBatchId();
        DisasterArea areaToRestore = history.peek().getArea();
        System.out.println("Undoing dispatch for area: " + areaToRestore.getAreaName());

        while (!history.isEmpty() && history.peek().getBatchId() == lastBatchId) {
            DispatchRecord r = history.pop();
            inventory.restoreSupply(new Supply(r.getSupply().getItemName(), r.getQuantityDispatched()));
        }

        areaManager.addArea(areaToRestore);
        saveHistory();
        DataLogger.logAudit("UNDO completed for batch " + lastBatchId);
    }


    private  void saveHistory() {

        try(FileWriter fw = new FileWriter("data/dispatch_history.txt",false)) {
            Stack<DispatchRecord> temp = new Stack<>();
            while(!history.isEmpty()){
                try {
                    DispatchRecord r = history.pop();
                    fw.write(r.getArea().getAreaName() + "|" + r.getArea().getPopulation() + "|" + r.getArea().getInjuries() + "|" + r.getArea().getSeverityScore() + "|" + r.getSupply().getItemName() + "|" + r.getQuantityDispatched() + "|" + r.getBatchId() + "|" + r.getTimestamp() + "\n");
                    temp.push(r);
                } catch (Exception e) {
                    break;
                }
            }
            while (!temp.isEmpty()) {
                try {
                    history.push(temp.pop());
                } catch (Exception e) {
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Error Saving Dispatch History");
        }

    }

    public void loadHistory() {

        File file = new File("data/dispatch_history.txt");
        if (!file.exists())
            return;

        try (Scanner fs = new Scanner(file)) {

            while (fs.hasNextLine()) {

                String line = fs.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\|");
                if (parts.length != 8) continue;

                DisasterArea area = new DisasterArea(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
                Supply supply = new Supply(parts[4], Integer.parseInt(parts[5]));

                int batchId = Integer.parseInt(parts[6]);
                String timestamp = parts[7];

                DispatchRecord record = new DispatchRecord(area, supply, Integer.parseInt(parts[5]), timestamp, batchId);
                history.push(record);
                currentbatchId = Math.max(currentbatchId, batchId + 1);
            }

        } catch (Exception e) {
            System.out.println("Error loading dispatch history.");
        }
    }
}
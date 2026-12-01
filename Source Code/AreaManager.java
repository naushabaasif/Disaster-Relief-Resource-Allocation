import java.io.*;
import java.util.Scanner;

public class AreaManager {
    private final PriorityQueue<DisasterArea> highSeverityArea = new PriorityQueue<>();
    private final Queue<DisasterArea> normalSeverityArea = new Queue<>();
    private int highCounter=0;

    public void addArea(DisasterArea area) {
        if (area.getSeverityType().equalsIgnoreCase("HIGH")) {
            highSeverityArea.enqueuePriority(area, area.getSeverityScore());
        } else {
            normalSeverityArea.enqueue(area);
        }
        saveAreas();
    }

    public DisasterArea serveNextArea()throws Exception{
        if (highCounter>=3 && !normalSeverityArea.isEmpty()){
            highCounter = 0;
            return normalSeverityArea.dequeue();
        }
        else if (!highSeverityArea.isEmpty()) {
            highCounter++;
            return  highSeverityArea.dequeue();
        }
        else if (!normalSeverityArea.isEmpty()) {
            highCounter=0;
            return normalSeverityArea.dequeue();
        }
        throw new Exception("No areas available for dispatch.");

    }

    public void confirmAreasServed(){
        saveAreas();
    }

    private void saveAreas() {
        try (FileWriter fw = new FileWriter("data/areas_data.txt", false)) {
            PriorityQueue<DisasterArea> tempHigh = new PriorityQueue<>();
            while (!highSeverityArea.isEmpty()) {
                try {
                    DisasterArea a = highSeverityArea.dequeue();
                    fw.write(a.getAreaName()+ ","+a.getPopulation()+","+a.getInjuries()+","+a.getSeverityScore()+"\n");
                    tempHigh.enqueuePriority(a, a.getSeverityScore());
                } catch (Exception e) {
                    break;
                }
            }
            while (!tempHigh.isEmpty()) {
                try {
                    DisasterArea a = tempHigh.dequeue();
                    highSeverityArea.enqueuePriority(a, a.getSeverityScore());
                    // highSeverityArea.enqueuePriority(tempHigh.dequeue(), tempHigh.peek().getSeverityScore());
                } catch (Exception e) {
                    break;
                }
            }

            Queue<DisasterArea> tempNormal = new Queue<>();
            while (!normalSeverityArea.isEmpty()) {
                try {
                    DisasterArea a = normalSeverityArea.dequeue();
                    fw.write(a.getAreaName() + "," + a.getPopulation() + "," +
                            a.getInjuries() + "," + a.getSeverityScore() + "\n");
                    tempNormal.enqueue(a);
                } catch (Exception e) {
                    break;
                }
            }
            while (!tempNormal.isEmpty()) {
                try {
                    normalSeverityArea.enqueue(tempNormal.dequeue());
                } catch (Exception e) {
                    break;
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving areas to file.");
        }
    }

    public void loadAreas() {
        File file = new File("data/areas_data.txt");
        if (!file.exists()) return;

        try (Scanner fs = new Scanner(file)) {
            while (fs.hasNextLine()) {
                String line = fs.nextLine().trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(",");
                if (parts.length == 4) {
                    DisasterArea area = new DisasterArea(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));

                    if (area.getSeverityType().equalsIgnoreCase("HIGH")) {
                        highSeverityArea.enqueuePriority(area, area.getSeverityScore());
                    } else {
                        normalSeverityArea.enqueue(area);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading areas.");
        }
    }
}
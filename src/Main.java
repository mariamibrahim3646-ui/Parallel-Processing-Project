
import java.util.Scanner;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String choice;

        while (true) {
            System.out.println("Parallel Pathfinding on Grid");
            System.out.println("1) Run performance experiment");
            System.out.println("2) Open GUI");
            System.out.print("Choose 1 or 2: ");

            choice = scanner.nextLine().trim();

            if (choice.equals("1") || choice.equals("experiment")) {
                new PathfindingExperiment().run();
            } else if (choice.equals("2") || choice.equals("gui")) {
                SwingUtilities.invokeLater(()
                        -> new PathfindingGUI().setVisible(true)
                );
            } else {
                System.out.println("Unknown option: " + choice);
            }
        }
    }
}

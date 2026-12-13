import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class Path {
    private final List<Cell> cells;
    private final boolean found;
    private final double totalCost;

    public Path(List<Cell> cells, double totalCost) {
        this.cells = cells;
        this.found = true;
        this.totalCost = totalCost;
    }

    private Path() {
        this.cells = new ArrayList<>();
        this.found = false;
        this.totalCost = 0;
    }

    public static Path noPath() {
        return new Path();
    }

    public static Path buildFromParents(Map<Cell, Cell> parent, Cell start, Cell goal, Grid grid) {
        List<Cell> cells = new ArrayList<>();
        Cell current = goal;
        while (current != null) {
            cells.add(current);
            if (current.equals(start)) {
                break;
            }
            current = parent.get(current);
        }
        Collections.reverse(cells);

        double cost = 0;
        for (int i = 1; i < cells.size(); i++) {
            cost += grid.getMoveCost(cells.get(i - 1), cells.get(i));
        }
        return new Path(cells, cost);
    }

    public boolean isFound() {
        return found;
    }

    public List<Cell> getCells() {
        return Collections.unmodifiableList(cells);
    }

    public int getLength() {
        if (!found) {
            return -1;
        }
        return cells.size() - 1;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public boolean sameAs(Path other) {
        if (other == null || found != other.found) {
            return false;
        }
        return cells.equals(other.cells) && Math.abs(totalCost - other.totalCost) < 1e-9;
    }

    @Override
    public String toString() {
        if (!found) {
            return "No path";
        }
        return "Path with " + getLength() + " moves, cost " + String.format("%.1f", totalCost) + ": " + cells;
    }
}

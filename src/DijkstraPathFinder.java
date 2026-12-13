import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class DijkstraPathFinder implements PathFinder {
    private static class QueueEntry implements Comparable<QueueEntry> {
        Cell cell;
        double cost;

        QueueEntry(Cell cell, double cost) {
            this.cell = cell;
            this.cost = cost;
        }

        @Override
        public int compareTo(QueueEntry other) {
            return Double.compare(cost, other.cost);
        }
    }

    @Override
    public Path findPath(PathRequest request) {
        Grid grid = request.getGrid();
        Cell start = request.getStart();
        Cell goal = request.getGoal();

        if (!grid.isWalkable(start) || !grid.isWalkable(goal)) {
            return Path.noPath();
        }

        double[][] distance = new double[grid.getRows()][grid.getCols()];
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                distance[r][c] = Double.MAX_VALUE;
            }
        }
        boolean[][] finished = new boolean[grid.getRows()][grid.getCols()];
        Map<Cell, Cell> parent = new HashMap<>();
        PriorityQueue<QueueEntry> queue = new PriorityQueue<>();

        distance[start.getRow()][start.getCol()] = 0;
        queue.add(new QueueEntry(start, 0));

        while (!queue.isEmpty()) {
            QueueEntry entry = queue.poll();
            Cell current = entry.cell;
            if (finished[current.getRow()][current.getCol()]) {
                continue;
            }
            finished[current.getRow()][current.getCol()] = true;

            if (current.equals(goal)) {
                return Path.buildFromParents(parent, start, goal, grid);
            }

            for (Cell next : grid.getNeighbors(current, request.isDiagonalAllowed())) {
                if (finished[next.getRow()][next.getCol()]) {
                    continue;
                }
                double newCost = entry.cost + grid.getMoveCost(current, next);
                if (newCost < distance[next.getRow()][next.getCol()]) {
                    distance[next.getRow()][next.getCol()] = newCost;
                    parent.put(next, current);
                    queue.add(new QueueEntry(next, newCost));
                }
            }
        }
        return Path.noPath();
    }
}

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;

public class BFSPathFinder implements PathFinder {
    @Override
    public Path findPath(PathRequest request) {
        Grid grid = request.getGrid();
        Cell start = request.getStart();
        Cell goal = request.getGoal();

        if (!grid.isWalkable(start) || !grid.isWalkable(goal)) {
            return Path.noPath();
        }

        Queue<Cell> queue = new ArrayDeque<>();
        boolean[][] visited = new boolean[grid.getRows()][grid.getCols()];
        Map<Cell, Cell> parent = new HashMap<>();

        queue.add(start);
        visited[start.getRow()][start.getCol()] = true;

        while (!queue.isEmpty()) {
            Cell current = queue.poll();
            if (current.equals(goal)) {
                return Path.buildFromParents(parent, start, goal, grid);
            }
            for (Cell next : grid.getNeighbors(current, request.isDiagonalAllowed())) {
                if (!visited[next.getRow()][next.getCol()]) {
                    visited[next.getRow()][next.getCol()] = true;
                    parent.put(next, current);
                    queue.add(next);
                }
            }
        }
        return Path.noPath();
    }
}

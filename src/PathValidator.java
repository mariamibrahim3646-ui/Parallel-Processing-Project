public class PathValidator {
    public static boolean isValidPath(PathRequest request, Path path) {
        Grid grid = request.getGrid();
        if (!path.isFound() || path.getCells().isEmpty()) {
            return false;
        }

        if (!path.getCells().get(0).equals(request.getStart())) {
            return false;
        }

        if (!path.getCells().get(path.getCells().size() - 1).equals(request.getGoal())) {
            return false;
        }

        for (Cell cell : path.getCells()) {
            if (!grid.isWalkable(cell)) {
                return false;
            }
        }

        for (int i = 1; i < path.getCells().size(); i++) {
            if (!isLegalMove(grid, path.getCells().get(i - 1), path.getCells().get(i), request.isDiagonalAllowed())) {
                return false;
            }
        }
        return true;
    }

    public static boolean isLegalMove(Grid grid, Cell from, Cell to, boolean allowDiagonal) {
        int rowDiff = Math.abs(from.getRow() - to.getRow());
        int colDiff = Math.abs(from.getCol() - to.getCol());
        if (!grid.isWalkable(from) || !grid.isWalkable(to)) {
            return false;
        }
        if (rowDiff + colDiff == 1) {
            return true;
        }
        if (rowDiff == 1 && colDiff == 1) {
            return allowDiagonal
                    && grid.isWalkable(from.getRow(), to.getCol())
                    && grid.isWalkable(to.getRow(), from.getCol());
        }
        return false;
    }

    public static double minimumCost(Grid grid, Cell start, Cell goal, boolean allowDiagonal, boolean useWeights) {
        if (!grid.isWalkable(start) || !grid.isWalkable(goal)) {
            return -1;
        }
        double[][] best = new double[grid.getRows()][grid.getCols()];
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                best[r][c] = Double.MAX_VALUE;
            }
        }
        best[start.getRow()][start.getCol()] = 0;

        boolean changed = true;
        while (changed) {
            changed = false;
            for (int r = 0; r < grid.getRows(); r++) {
                for (int c = 0; c < grid.getCols(); c++) {
                    if (best[r][c] == Double.MAX_VALUE) {
                        continue;
                    }
                    Cell from = new Cell(r, c);
                    for (int dr = -1; dr <= 1; dr++) {
                        for (int dc = -1; dc <= 1; dc++) {
                            Cell to = new Cell(r + dr, c + dc);
                            if ((dr == 0 && dc == 0) || !isLegalMove(grid, from, to, allowDiagonal)) {
                                continue;
                            }
                            double step = useWeights ? grid.getMoveCost(from, to) : 1;
                            if (best[r][c] + step < best[to.getRow()][to.getCol()] - 1e-9) {
                                best[to.getRow()][to.getCol()] = best[r][c] + step;
                                changed = true;
                            }
                        }
                    }
                }
            }
        }
        double result = best[goal.getRow()][goal.getCol()];
        return result == Double.MAX_VALUE ? -1 : result;
    }

    public static boolean isShortestPath(PathRequest request, Path path, boolean useWeights) {
        double best = minimumCost(request.getGrid(), request.getStart(), request.getGoal(),
                request.isDiagonalAllowed(), useWeights);
        if (best < 0) {
            return !path.isFound();
        }
        if (!isValidPath(request, path)) {
            return false;
        }
        double found = useWeights ? path.getTotalCost() : path.getLength();
        return Math.abs(found - best) < 1e-6;
    }
}

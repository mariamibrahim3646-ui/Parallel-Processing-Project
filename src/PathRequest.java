public class PathRequest {
    private final int id;
    private final Grid grid;
    private final Cell start;
    private final Cell goal;
    private final boolean allowDiagonal;

    public PathRequest(int id, Grid grid, Cell start, Cell goal, boolean allowDiagonal) {
        this.id = id;
        this.grid = grid;
        this.start = start;
        this.goal = goal;
        this.allowDiagonal = allowDiagonal;
    }

    public PathRequest(int id, Grid grid, Cell start, Cell goal) {
        this(id, grid, start, goal, false);
    }

    public int getId() {
        return id;
    }

    public Grid getGrid() {
        return grid;
    }

    public Cell getStart() {
        return start;
    }

    public Cell getGoal() {
        return goal;
    }

    public boolean isDiagonalAllowed() {
        return allowDiagonal;
    }

    @Override
    public String toString() {
        return "Request " + id + ": " + start + " -> " + goal + (allowDiagonal ? " (8 directions)" : " (4 directions)");
    }
}

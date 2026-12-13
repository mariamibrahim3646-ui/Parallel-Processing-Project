import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Grid {
    public static final double DIAGONAL_FACTOR = 1.4;

    private static final int[] ROW_MOVES = {-1, 1, 0, 0, -1, -1, 1, 1};
    private static final int[] COL_MOVES = {0, 0, -1, 1, -1, 1, -1, 1};

    private final int rows;
    private final int cols;
    private final boolean[][] blocked;
    private final int[][] weights;

    public Grid(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.blocked = new boolean[rows][cols];
        this.weights = new int[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                weights[r][c] = 1;
            }
        }
    }

    public static Grid fromLines(String[] lines) {
        Grid grid = new Grid(lines.length, lines[0].length());
        for (int r = 0; r < lines.length; r++) {
            for (int c = 0; c < lines[r].length(); c++) {
                char ch = lines[r].charAt(c);
                if (ch == '#') {
                    grid.setBlocked(r, c, true);
                } else if (ch >= '1' && ch <= '9') {
                    grid.setWeight(r, c, ch - '0');
                }
            }
        }
        return grid;
    }

    public static Grid createRandom(int rows, int cols, double wallChance, boolean weighted, Random random) {
        Grid grid = new Grid(rows, cols);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (random.nextDouble() < wallChance) {
                    grid.setBlocked(r, c, true);
                } else if (weighted) {
                    double x = random.nextDouble();
                    if (x < 0.6) {
                        grid.setWeight(r, c, 1);
                    } else if (x < 0.85) {
                        grid.setWeight(r, c, 3);
                    } else {
                        grid.setWeight(r, c, 5);
                    }
                }
            }
        }
        return grid;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public boolean isInside(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    public boolean isInside(Cell cell) {
        return cell != null && isInside(cell.getRow(), cell.getCol());
    }

    public boolean isWalkable(int row, int col) {
        return isInside(row, col) && !blocked[row][col];
    }

    public boolean isWalkable(Cell cell) {
        return cell != null && isWalkable(cell.getRow(), cell.getCol());
    }

    public boolean isBlocked(int row, int col) {
        return blocked[row][col];
    }

    public void setBlocked(int row, int col, boolean isBlocked) {
        blocked[row][col] = isBlocked;
    }

    public int getWeight(int row, int col) {
        return weights[row][col];
    }

    public int getWeight(Cell cell) {
        return weights[cell.getRow()][cell.getCol()];
    }

    public void setWeight(int row, int col, int weight) {
        if (weight < 1) {
            throw new IllegalArgumentException("Weight must be positive");
        }
        weights[row][col] = weight;
    }

    public boolean isWeighted() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (!blocked[r][c] && weights[r][c] != 1) {
                    return true;
                }
            }
        }
        return false;
    }

    public List<Cell> getNeighbors(Cell cell, boolean allowDiagonal) {
        List<Cell> neighbors = new ArrayList<>();
        int directions = allowDiagonal ? 8 : 4;
        for (int i = 0; i < directions; i++) {
            int newRow = cell.getRow() + ROW_MOVES[i];
            int newCol = cell.getCol() + COL_MOVES[i];
            if (!isWalkable(newRow, newCol)) {
                continue;
            }
            if (i >= 4) {
                if (!isWalkable(cell.getRow(), newCol) || !isWalkable(newRow, cell.getCol())) {
                    continue;
                }
            }
            neighbors.add(new Cell(newRow, newCol));
        }
        return neighbors;
    }

    public static boolean isDiagonalMove(Cell from, Cell to) {
        return from.getRow() != to.getRow() && from.getCol() != to.getCol();
    }

    public double getMoveCost(Cell from, Cell to) {
        double cost = getWeight(to);
        if (isDiagonalMove(from, to)) {
            cost = cost * DIAGONAL_FACTOR;
        }
        return cost;
    }
}

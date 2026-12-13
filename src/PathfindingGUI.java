import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.BasicStroke;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Random;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class PathfindingGUI extends JFrame {
    private static final int ROWS = 20;
    private static final int COLS = 30;
    private static final int CELL_SIZE = 26;

    private static final Color WALL_COLOR = new Color(60, 60, 60);
    private static final Color EMPTY_COLOR = Color.WHITE;
    private static final Color WEIGHT3_COLOR = new Color(255, 228, 170);
    private static final Color WEIGHT5_COLOR = new Color(240, 180, 100);
    private static final Color PATH_COLOR = new Color(110, 170, 255);
    private static final Color START_COLOR = new Color(40, 170, 60);
    private static final Color GOAL_COLOR = new Color(220, 50, 50);

    private Grid grid;
    private Cell start = new Cell(1, 1);
    private Cell goal = new Cell(ROWS - 2, COLS - 2);
    private Path currentPath = null;

    private final GridPanel gridPanel = new GridPanel();
    private final JComboBox<String> algorithmBox = new JComboBox<>(new String[]{"BFS", "Dijkstra"});
    private final JCheckBox diagonalBox = new JCheckBox("Diagonal moves (8 directions)");
    private final JComboBox<String> clickModeBox = new JComboBox<>(
            new String[]{"Set start", "Set goal", "Wall", "Weight 3", "Weight 5", "Erase"});
    private final JLabel resultLabel = new JLabel("Choose an algorithm and press Find Path.");

    public PathfindingGUI() {
        super("Parallel Pathfinding on Grid - Visualizer");
        grid = Grid.createRandom(ROWS, COLS, 0.22, true, new Random(3));
        makeStartAndGoalWalkable();

        JButton findButton = new JButton("Find Path");
        JButton clearPathButton = new JButton("Clear Path");
        JButton randomButton = new JButton("Random Map");
        JButton randomWeightedButton = new JButton("Random Weighted Map");
        JButton clearMapButton = new JButton("Clear Map");

        findButton.addActionListener(e -> findPath());
        clearPathButton.addActionListener(e -> {
            currentPath = null;
            resultLabel.setText("Path cleared.");
            gridPanel.repaint();
        });
        randomButton.addActionListener(e -> newMap(false));
        randomWeightedButton.addActionListener(e -> newMap(true));
        clearMapButton.addActionListener(e -> {
            grid = new Grid(ROWS, COLS);
            currentPath = null;
            resultLabel.setText("Empty map.");
            gridPanel.repaint();
        });

        algorithmBox.addActionListener(e -> clearPath());
        diagonalBox.addActionListener(e -> clearPath());

        JPanel settings = new JPanel(new FlowLayout(FlowLayout.LEFT));
        settings.add(new JLabel("Algorithm:"));
        settings.add(algorithmBox);
        settings.add(diagonalBox);
        settings.add(new JLabel("   Mouse click:"));
        settings.add(clickModeBox);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(findButton);
        buttons.add(clearPathButton);
        buttons.add(randomButton);
        buttons.add(randomWeightedButton);
        buttons.add(clearMapButton);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(settings);
        top.add(buttons);

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        resultLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        resultLabel.setFont(resultLabel.getFont().deriveFont(Font.BOLD, 13f));
        bottom.add(resultLabel);
        bottom.add(createLegend());

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(gridPanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pack();
        setLocationRelativeTo(null);
    }

    private void findPath() {
        boolean diagonal = diagonalBox.isSelected();
        String algorithm = (String) algorithmBox.getSelectedItem();
        PathFinder finder = algorithm.equals("BFS") ? new BFSPathFinder() : new DijkstraPathFinder();
        PathRequest request = new PathRequest(1, grid, start, goal, diagonal);

        long startTime = System.nanoTime();
        currentPath = finder.findPath(request);
        double ms = (System.nanoTime() - startTime) / 1_000_000.0;

        String mode = diagonal ? "8 directions" : "4 directions";
        if (currentPath.isFound()) {
            String text = String.format("%s (%s): path found - %d moves, total cost %.1f, time %.2f ms",
                    algorithm, mode, currentPath.getLength(), currentPath.getTotalCost(), ms);
            if (algorithm.equals("BFS") && grid.isWeighted()) {
                text += "  (BFS ignores weights)";
            }
            resultLabel.setText(text);
        } else {
            resultLabel.setText(algorithm + " (" + mode + "): no path from " + start + " to " + goal);
        }
        gridPanel.repaint();
    }

    private void clearPath() {
        currentPath = null;
        gridPanel.repaint();
    }

    private void newMap(boolean weighted) {
        grid = Grid.createRandom(ROWS, COLS, 0.25, weighted, new Random());
        makeStartAndGoalWalkable();
        currentPath = null;
        resultLabel.setText(weighted ? "New random weighted map." : "New random map.");
        gridPanel.repaint();
    }

    private void makeStartAndGoalWalkable() {
        grid.setBlocked(start.getRow(), start.getCol(), false);
        grid.setBlocked(goal.getRow(), goal.getCol(), false);
    }

    private void handleClick(int row, int col, boolean dragging) {
        if (!grid.isInside(row, col)) {
            return;
        }
        Cell cell = new Cell(row, col);
        String mode = (String) clickModeBox.getSelectedItem();
        boolean isStartOrGoal = cell.equals(start) || cell.equals(goal);

        if (mode.equals("Set start") && !dragging) {
            grid.setBlocked(row, col, false);
            start = cell;
        } else if (mode.equals("Set goal") && !dragging) {
            grid.setBlocked(row, col, false);
            goal = cell;
        } else if (mode.equals("Wall") && !isStartOrGoal) {
            grid.setBlocked(row, col, true);
        } else if (mode.equals("Weight 3")) {
            grid.setBlocked(row, col, false);
            grid.setWeight(row, col, 3);
        } else if (mode.equals("Weight 5")) {
            grid.setBlocked(row, col, false);
            grid.setWeight(row, col, 5);
        } else if (mode.equals("Erase")) {
            grid.setBlocked(row, col, false);
            grid.setWeight(row, col, 1);
        }
        currentPath = null;
        gridPanel.repaint();
    }

    private JPanel createLegend() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addLegendItem(legend, START_COLOR, "Start");
        addLegendItem(legend, GOAL_COLOR, "Goal");
        addLegendItem(legend, WALL_COLOR, "Wall");
        addLegendItem(legend, EMPTY_COLOR, "Cost 1");
        addLegendItem(legend, WEIGHT3_COLOR, "Cost 3");
        addLegendItem(legend, WEIGHT5_COLOR, "Cost 5");
        addLegendItem(legend, PATH_COLOR, "Path");
        legend.add(new JLabel("   (diagonal move = cost x " + Grid.DIAGONAL_FACTOR + ")"));
        return legend;
    }

    private void addLegendItem(JPanel legend, Color color, String text) {
        JLabel box = new JLabel("    ");
        box.setOpaque(true);
        box.setBackground(color);
        box.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        legend.add(box);
        legend.add(new JLabel(text + "  "));
    }

    private class GridPanel extends JPanel {
        GridPanel() {
            setPreferredSize(new Dimension(COLS * CELL_SIZE + 1, ROWS * CELL_SIZE + 1));
            MouseAdapter mouse = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    handleClick(e.getY() / CELL_SIZE, e.getX() / CELL_SIZE, false);
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    handleClick(e.getY() / CELL_SIZE, e.getX() / CELL_SIZE, true);
                }
            };
            addMouseListener(mouse);
            addMouseMotionListener(mouse);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    g.setColor(getCellColor(r, c));
                    g.fillRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                    g.setColor(Color.LIGHT_GRAY);
                    g.drawRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                    if (!grid.isBlocked(r, c) && grid.getWeight(r, c) > 1) {
                        g.setColor(Color.DARK_GRAY);
                        g.drawString(String.valueOf(grid.getWeight(r, c)), c * CELL_SIZE + 9, r * CELL_SIZE + 18);
                    }
                }
            }

            if (currentPath != null && currentPath.isFound()) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(20, 60, 160));
                g2.setStroke(new BasicStroke(2));
                List<Cell> cells = currentPath.getCells();
                for (int i = 1; i < cells.size(); i++) {
                    Cell a = cells.get(i - 1);
                    Cell b = cells.get(i);
                    g2.drawLine(a.getCol() * CELL_SIZE + CELL_SIZE / 2, a.getRow() * CELL_SIZE + CELL_SIZE / 2,
                            b.getCol() * CELL_SIZE + CELL_SIZE / 2, b.getRow() * CELL_SIZE + CELL_SIZE / 2);
                }
            }
        }

        private Color getCellColor(int r, int c) {
            Cell cell = new Cell(r, c);
            if (cell.equals(start)) {
                return START_COLOR;
            }
            if (cell.equals(goal)) {
                return GOAL_COLOR;
            }
            if (grid.isBlocked(r, c)) {
                return WALL_COLOR;
            }
            if (currentPath != null && currentPath.getCells().contains(cell)) {
                return PATH_COLOR;
            }
            if (grid.getWeight(r, c) >= 5) {
                return WEIGHT5_COLOR;
            }
            if (grid.getWeight(r, c) >= 3) {
                return WEIGHT3_COLOR;
            }
            return EMPTY_COLOR;
        }
    }
}

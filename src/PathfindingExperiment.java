import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class PathfindingExperiment {
    private static final int GRID_SIZE = 300;          // 300 x 300 cells
    private static final int SMALL_GRID_SIZE = 20;     // used to show thread overhead
    private static final double WALL_CHANCE = 0.2;    // 20% of cells are walls
    private static final long SEED = 42;               // fixed seed -> same grid and requests every run
    private static final int[] REQUEST_COUNTS = {10, 50, 100};
    private static final int[] THREAD_COUNTS = {2, 4, 8};
    private static final int REPEATS = 5;              // each time is the average of 5 runs

    public void run() {
        System.out.println("=== Parallel pathfinding experiment ===");
        System.out.println("Grid: " + GRID_SIZE + " x " + GRID_SIZE + ", walls: " + (int) (WALL_CHANCE * 100)
                + "%, seed: " + SEED + ", repeats per measurement: " + REPEATS);
        System.out.println("Available processors: " + Runtime.getRuntime().availableProcessors());

        Grid unweighted = Grid.createRandom(GRID_SIZE, GRID_SIZE, WALL_CHANCE, false, new Random(SEED));
        Grid weighted = Grid.createRandom(GRID_SIZE, GRID_SIZE, WALL_CHANCE, true, new Random(SEED));

        // a very small grid: each search takes only microseconds, so thread overhead is visible
        Grid small = Grid.createRandom(SMALL_GRID_SIZE, SMALL_GRID_SIZE, WALL_CHANCE, false, new Random(SEED));
        runForAlgorithm("Small workload: BFS on " + SMALL_GRID_SIZE + " x " + SMALL_GRID_SIZE + " grid (4 directions)",
                small, new BFSPathFinder(), false);

        runForAlgorithm("BFS on unweighted grid (4 directions)", unweighted, new BFSPathFinder(), false);
        runForAlgorithm("Dijkstra on weighted grid (4 directions)", weighted, new DijkstraPathFinder(), false);
        runForAlgorithm("Dijkstra on weighted grid (8 directions)", weighted, new DijkstraPathFinder(), true);
    }

    private void runForAlgorithm(String title, Grid grid, PathFinder finder, boolean diagonal) {
        System.out.println();
        System.out.println("--- " + title + " ---");

        List<PathRequest> warmUp = createRequests(grid, 100, diagonal, new Random(1));
        for (int i = 0; i < 3; i++) {
            ParallelPathfindingEngine.runSequential(warmUp, finder);
            new ParallelPathfindingEngine(4).runParallel(warmUp, finder);
        }

        System.out.println("| Requests | Execution Mode | Threads |  Time (ms) | Throughput (req/s) | Speedup | Results match |");
        System.out.println("|----------|----------------|---------|------------|--------------------|---------|---------------|");

        for (int count : REQUEST_COUNTS) {
            List<PathRequest> requests = createRequests(grid, count, diagonal, new Random(SEED + count));

            List<Path> sequentialResults = ParallelPathfindingEngine.runSequential(requests, finder);
            int validPaths = countValid(requests, sequentialResults);

            double sequentialMs = 0;
            for (int i = 0; i < REPEATS; i++) {
                long startTime = System.nanoTime();
                ParallelPathfindingEngine.runSequential(requests, finder);
                sequentialMs += (System.nanoTime() - startTime) / 1_000_000.0;
            }
            sequentialMs = sequentialMs / REPEATS;
            printRow(count, "Sequential", 1, sequentialMs, 1.0, "-");

            for (int threads : THREAD_COUNTS) {
                ParallelPathfindingEngine engine = new ParallelPathfindingEngine(threads);
                double parallelMs = 0;
                boolean allMatch = true;
                for (int i = 0; i < REPEATS; i++) {
                    long startTime = System.nanoTime();
                    List<Path> parallelResults = engine.runParallel(requests, finder);
                    parallelMs += (System.nanoTime() - startTime) / 1_000_000.0;
                    if (!sameResults(sequentialResults, parallelResults)) {
                        allMatch = false;
                    }
                }
                parallelMs = parallelMs / REPEATS;
                printRow(count, "Parallel", threads, parallelMs, sequentialMs / parallelMs, allMatch ? "YES" : "NO");
            }
            int found = 0;
            for (Path p : sequentialResults) {
                if (p.isFound()) {
                    found++;
                }
            }
            System.out.println("|          (" + count + " requests: " + found + " paths found, " + (count - found)
                    + " unreachable, " + validPaths + " found paths passed the validator)");
        }
    }

    // Creates requests with random walkable start and goal cells on the same grid.
    public static List<PathRequest> createRequests(Grid grid, int count, boolean diagonal, Random random) {
        List<PathRequest> requests = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            requests.add(new PathRequest(i, grid, randomWalkableCell(grid, random), randomWalkableCell(grid, random), diagonal));
        }
        return requests;
    }

    private static Cell randomWalkableCell(Grid grid, Random random) {
        while (true) {
            Cell cell = new Cell(random.nextInt(grid.getRows()), random.nextInt(grid.getCols()));
            if (grid.isWalkable(cell)) {
                return cell;
            }
        }
    }

    private boolean sameResults(List<Path> a, List<Path> b) {
        if (a.size() != b.size()) {
            return false;
        }
        for (int i = 0; i < a.size(); i++) {
            if (!a.get(i).sameAs(b.get(i))) {
                return false;
            }
        }
        return true;
    }

    private int countValid(List<PathRequest> requests, List<Path> results) {
        int valid = 0;
        for (int i = 0; i < requests.size(); i++) {
            if (results.get(i).isFound() && PathValidator.isValidPath(requests.get(i), results.get(i))) {
                valid++;
            }
        }
        return valid;
    }

    private void printRow(int requests, String mode, int threads, double timeMs, double speedup, String match) {
        double throughput = requests / (timeMs / 1000.0);
        System.out.printf("| %8d | %-14s | %7d | %10.2f | %18.1f | %7.2f | %-13s |%n",
                requests, mode, threads, timeMs, throughput, speedup, match);
    }
}

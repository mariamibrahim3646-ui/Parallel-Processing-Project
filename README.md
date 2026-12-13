# Parallel Pathfinding on Grid (Multiple Shortest Paths)

Java university project (Project 6). Shortest paths on a 2D grid with walls using BFS (unweighted) and
Dijkstra (weighted cells), with 4- or 8-direction movement, plus parallel processing of many independent
path requests with `ExecutorService`, `Callable<Path>` and `Future<Path>`.
Plain Java (JDK 8 or newer), no external libraries.

## Compile and run

```
javac -d out src/*.java
java -cp out Main experiment   # correctness checks, then the performance experiment (a few minutes)
java -cp out Main gui          # Swing visualizer
java -cp out Main              # menu: 1 = experiment, 2 = GUI
```

## Folders

- `src/` – source code
- `results/` – output of the correctness checks, three experiment runs and the GUI check

## Classes

| Class | Purpose |
|---|---|
| `Cell` | (row, col) position, usable as a HashMap key |
| `Grid` | walls, weights, neighbors (4 or 8 directions, no corner cutting), move cost |
| `Path` | result path, length, cost, "no path", path reconstruction from parents |
| `PathRequest` | id + grid + start + goal + movement mode |
| `PathFinder` | interface `Path findPath(PathRequest)` |
| `BFSPathFinder` | BFS: fewest moves (unweighted grids) |
| `DijkstraPathFinder` | Dijkstra: minimum total cost (weighted grids) |
| `ParallelPathfindingEngine` | runs a batch sequentially or in parallel on a fixed thread pool |
| `PathValidator` | path checks (start, goal, walkable cells, legal moves) and an independent shortest-path check |
| `PathfindingExperiment` | experiment: 10/50/100 requests × sequential/2/4/8 threads; time, throughput, speedup, results match |
| `PathfindingGUI` | Swing visualizer |
| `Main` | entry point and menu |

## Algorithms and rules

- BFS returns the path with the fewest moves; it ignores weights.
- Dijkstra returns the path with the minimum total cost.
- Move cost = weight of the entered cell (1, 3 or 5), × 1.4 for a diagonal move.
- Diagonal moves are allowed only in 8-direction mode and only if both side cells are walkable (no corner cutting).
- A start or goal on a wall or outside the grid, or an unreachable goal, gives "no path" (`isFound() = false`, length -1).


## Parallel design

- One `Callable<Path>` task per request on `Executors.newFixedThreadPool(n)`; futures are read in request order.
- Safe without locks: the grid is only read during a batch, and all search data (queue, visited/distance, parents)
  is local to each `findPath` call.
- Pool size: the work is CPU-bound, so the best pool size is about the number of CPU cores.

## Experiment

300 × 300 grid, 20% walls, seed 42; 10, 50 and 100 random requests; sequential and 2, 4 and 8 threads;
each time is the mean of 5 repeats after a JVM warm-up. Workloads: BFS (4 directions), Dijkstra (4 directions),
Dijkstra (8 directions), and BFS on a small 20 × 20 grid to show thread overhead.

## Bonus features

- GUI: grid, walls, weights, start/goal and path in colors; draw walls and weights with the mouse; BFS or Dijkstra;
  diagonal moves on/off; random and weighted maps; moves, cost and time of the result.
- Weighted cells with Dijkstra.
- Different movement rules: 4 or 8 directions.

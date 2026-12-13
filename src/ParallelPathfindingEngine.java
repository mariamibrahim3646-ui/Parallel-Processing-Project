import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ParallelPathfindingEngine {
    private final int threadCount;

    public ParallelPathfindingEngine(int threadCount) {
        if (threadCount < 1) {
            throw new IllegalArgumentException("Thread count must be at least 1");
        }
        this.threadCount = threadCount;
    }

    public int getThreadCount() {
        return threadCount;
    }

    public static List<Path> runSequential(List<PathRequest> requests, PathFinder finder) {
        List<Path> results = new ArrayList<>();
        for (PathRequest request : requests) {
            results.add(finder.findPath(request));
        }
        return results;
    }

    public List<Path> runParallel(List<PathRequest> requests, PathFinder finder) {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Future<Path>> futures = new ArrayList<>();
        List<Path> results = new ArrayList<>();
        try {
            for (PathRequest request : requests) {
                Callable<Path> task = () -> finder.findPath(request);
                futures.add(executor.submit(task));
            }

            for (int i = 0; i < futures.size(); i++) {
                try {
                    results.add(futures.get(i).get());
                } catch (ExecutionException e) {
                    System.err.println("Request " + requests.get(i).getId() + " failed: " + e.getCause());
                    results.add(Path.noPath());
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Parallel run was interrupted", e);
        } finally {
            executor.shutdown();
        }
        return results;
    }
}

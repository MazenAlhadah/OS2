/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package algorithm;

/**
 *
 * @author mmazn
 */
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import model.Maze;
import model.MazeEvent;

public class MazeWorker implements Runnable {

    private final Maze maze;
    private final int startRow;
    private final int startCol;
    private final int threadId;

    private final ExecutorService executor;
    private final BlockingQueue<MazeEvent> events;

    private final boolean[][] visited;
    private final Object visitedLock;

    private final AtomicBoolean solutionFound;
    private final AtomicBoolean stopRequested;

    private final AtomicInteger activeTasks;
    private final AtomicInteger activeWorkers;
    private final AtomicInteger maxConcurrentThreads;
    private final AtomicInteger threadIdGenerator;
    private final AtomicInteger visitedCells;
    private final AtomicInteger totalThreads;

    private final AtomicReference<List<Point>> solutionPath;

    private final List<Point> path;

    private final SearchPacer pacer;

    public MazeWorker(
            Maze maze,
            int row,
            int col,
            int threadId,
            ExecutorService executor,
            BlockingQueue<MazeEvent> events,
            boolean[][] visited,
            Object visitedLock,
            AtomicBoolean solutionFound,
            AtomicBoolean stopRequested,
            AtomicInteger activeTasks,
            AtomicInteger threadIdGenerator,
            AtomicInteger visitedCells,
            AtomicInteger totalThreads,
            AtomicInteger activeWorkers,
            AtomicInteger maxConcurrentThreads,
            AtomicReference<List<Point>> solutionPath,
            List<Point> path,
            SearchPacer pacer) {

        this.maze = maze;
        this.startRow = row;
        this.startCol = col;
        this.threadId = threadId;
        this.executor = executor;
        this.events = events;
        this.visited = visited;
        this.visitedLock = visitedLock;
        this.solutionFound = solutionFound;
        this.stopRequested = stopRequested;
        this.activeTasks = activeTasks;
        this.activeWorkers = activeWorkers;
        this.maxConcurrentThreads = maxConcurrentThreads;
        this.threadIdGenerator = threadIdGenerator;
        this.visitedCells = visitedCells;
        this.totalThreads = totalThreads;
        this.solutionPath = solutionPath;
        this.path = path;
        this.pacer = pacer;
    }

    @Override
    public void run() {

        int active = activeWorkers.incrementAndGet();
        maxConcurrentThreads.updateAndGet(
                current -> Math.max(current, active)
        );


        publish(new MazeEvent(MazeEvent.EventType.THREAD_CREATED,threadId,new Point(startCol, startRow),null));
        
        try {
            explore(startRow, startCol, new ArrayList<>(path));

        } finally {

            activeWorkers.decrementAndGet();

            publish(new MazeEvent(
                    MazeEvent.EventType.THREAD_FINISHED,
                    threadId,
                    null,
                    null
            ));

            if (activeTasks.decrementAndGet() == 0) {

                publish(new MazeEvent(
                        MazeEvent.EventType.SEARCH_FINISHED,
                        threadId,
                        null,
                        null
                ));

                executor.shutdown();
            }
        }
    }

    private void explore(int row, int col, List<Point> currentPath) {

        
        boolean isFirstStep = true;
        
        while (!solutionFound.get() && !stopRequested.get()) {

            if (row < 0 || col < 0 ||
                    row >= maze.getSize() ||
                    col >= maze.getSize()) {
                return;
            }

            if (maze.isWall(row, col)) {
                return;
            }

            synchronized (visitedLock) {
                if (isFirstStep && threadId > 1) {
                    isFirstStep = false;
                } else {
                    if (visited[row][col]) {
                        return;
                    }
                    visited[row][col] = true;
                    visitedCells.incrementAndGet();
                }
            }
            isFirstStep = false;

            currentPath.add(new Point(col, row));

            publish(new MazeEvent(
                    MazeEvent.EventType.VISITED,
                    threadId,
                    new Point(col, row),
                    null
            ));

            publish(new MazeEvent(
                    MazeEvent.EventType.MOVE,
                    threadId,
                    new Point(col, row),
                    null
            ));

            int last = maze.getSize() - 1;

            if (row == last && col == last) {

                if (solutionFound.compareAndSet(false, true)) {

                    solutionPath.set(new ArrayList<>(currentPath));

                    publish(new MazeEvent(
                            MazeEvent.EventType.SOLUTION_FOUND,
                            threadId,
                            new Point(col, row),
                            currentPath
                    ));
                }

                return;
            }

            try {
                pacer.step();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }

            // another worker may have finished the search while we waited
            if (solutionFound.get() || stopRequested.get()) {
                return;
            }

            boolean canRight;
            boolean canDown;
            int childId = -1;
            synchronized (visitedLock) {
                canRight = col + 1 < maze.getSize()
                        && !maze.isWall(row, col + 1)
                        && !visited[row][col + 1];

                canDown = row + 1 < maze.getSize()
                        && !maze.isWall(row + 1, col)
                        && !visited[row + 1][col];
                
                if (canRight && canDown) {
                    visited[row][col + 1] = true;
                    visitedCells.incrementAndGet();
                    childId = threadIdGenerator.incrementAndGet();
                }
            }
            
            if (canRight && canDown) {

                publish(new MazeEvent(
                        MazeEvent.EventType.THREAD_CREATED,
                        childId,
                        new Point(col + 1, row),
                        null
                ));
                
                List<Point> childPath = new ArrayList<>(currentPath);

                activeTasks.incrementAndGet();
                totalThreads.incrementAndGet();

                try {

                    executor.execute(new MazeWorker(
                            maze,
                            row,
                            col + 1,
                            childId,
                            executor,
                            events,
                            visited,
                            visitedLock,
                            solutionFound,
                            stopRequested,
                            activeTasks,
                            threadIdGenerator,
                            visitedCells,
                            totalThreads,
                            activeWorkers,
                            maxConcurrentThreads,
                            solutionPath,
                            childPath,
                            pacer
                    ));

                } catch (RejectedExecutionException ex) {

                    activeTasks.decrementAndGet();
                    totalThreads.decrementAndGet();

                    if (!stopRequested.get() && !solutionFound.get()) {
                        throw ex;
                    }

                    return;
                }

                row++;

            } else if (canRight) {

                col++;

            } else if (canDown) {

                row++;

            } else {

                return;
            }
        }
    }

    private void publish(MazeEvent event) {
        events.offer(event);
    }
}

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
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import model.Maze;
import model.MazeEvent;
import model.SearchResult;

public class MazeSolver {

    private final Maze maze;

    private final SearchPacer pacer = new SearchPacer();

    private ExecutorService executor;

    private BlockingQueue<MazeEvent> events;

    private boolean[][] visited;

    private Object visitedLock;

    private AtomicBoolean solutionFound;
    private AtomicBoolean stopRequested;

    private AtomicInteger activeTasks;
    private AtomicInteger threadIdGenerator;
    private AtomicInteger visitedCells;
    private AtomicInteger totalThreads;
    private AtomicInteger activeWorkers;
    private AtomicInteger maxConcurrentThreads;

    private AtomicReference<List<Point>> solutionPath;

    public MazeSolver(Maze maze) {
        this.maze = maze;
    }

    public void start() {

        if (executor != null && !executor.isTerminated()) {
            throw new IllegalStateException("Solver is already running");
        }

        int size = maze.getSize();

        events = new LinkedBlockingQueue<>();

        visited = new boolean[size][size];

        visitedLock = new Object();

        solutionFound = new AtomicBoolean(false);
        stopRequested = new AtomicBoolean(false);

        activeTasks = new AtomicInteger(1);
        threadIdGenerator = new AtomicInteger(1);

        visitedCells = new AtomicInteger(0);
        totalThreads = new AtomicInteger(1);
        activeWorkers = new AtomicInteger(0);
        maxConcurrentThreads = new AtomicInteger(0);

        solutionPath = new AtomicReference<>(new ArrayList<>());

        int numberOfThreads = Math.max(
                1,
                Runtime.getRuntime().availableProcessors()
        );

        executor = Executors.newFixedThreadPool(numberOfThreads);

        MazeWorker firstWorker = new MazeWorker(
                maze,
                0,
                0,
                1,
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
                new ArrayList<>(),
                pacer
        );

        executor.execute(firstWorker);
    }

    public void stop() {

        if (stopRequested != null) {
            stopRequested.set(true);
        }

        if (executor != null) {
            executor.shutdownNow();
        }
    }

    /** Delay after each worker step, in milliseconds. 0 means full speed. */
    public void setStepDelay(int stepDelayMs) {
        pacer.setStepDelay(stepDelayMs);
    }

    public void pause() {
        pacer.pause();
    }

    public void resume() {
        pacer.resume();
    }

    public BlockingQueue<MazeEvent> getEvents() {
        return events;
    }

    public boolean isSolutionFound() {
        return solutionFound != null && solutionFound.get();
    }

    public boolean isStopped() {
        return stopRequested != null && stopRequested.get();
    }

    public boolean isFinished() {
        return executor != null && executor.isTerminated();
    }

    public SearchResult getSearchResult() {

        SearchResult result = new SearchResult();

        result.setSolutionFound(solutionFound.get());
        result.setSolutionPath(solutionPath.get());
        result.setVisitedCells(visitedCells.get());
        result.setTotalWorkers(totalThreads.get());
        result.setMaxConcurrentThreads(maxConcurrentThreads.get());

        return result;
    }
   
    public int getActiveWorkers() {
        int active = activeWorkers == null ? -1 : activeWorkers.get();


        return active;
    }
    
    public int getMaxConcurrentWorkers() {
        return maxConcurrentThreads == null
                ? 0
                : maxConcurrentThreads.get();
    }
}

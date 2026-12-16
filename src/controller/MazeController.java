/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author mmazn
 */


import algorithm.MazeSolver;
import gui.MazePanel;
import model.Maze;
import model.MazeEvent;
import model.SearchResult;

import java.awt.Point;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.TreeMap;
import java.util.concurrent.BlockingQueue;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

public class MazeController {

    private final MazePanel mazePanel;

    private final JTable threadsTable;
    private final JLabel visitedLabel;
    private final JLabel activeThreadsLabel;
    
    private final JLabel resultLabel;
    
    // how often the screen reads new events, in milliseconds
    private static final int REFRESH_MS = 30;

    // how long each worker waits after a step, in milliseconds
    private int stepDelay = 200;
    private boolean paused = false;
    private boolean searchFinished = false;
    
    private MazeSolver solver;
    private Timer timer;

    private int visitedCount;
    
    private final Map<Integer, Queue<MazeEvent>> perThreadEvents = new TreeMap<>();
    private boolean searchFinishedEventReceived = false;
    private MazeEvent finalSearchEvent = null;

    private final Map<Integer, Object[]> threadData = new TreeMap<>();

    public MazeController(
            MazePanel mazePanel,
            JTable threadsTable,
            JLabel visitedLabel,
            JLabel activeThreadsLabel,
            JLabel resultLabel) {

        this.mazePanel = mazePanel;
        this.threadsTable = threadsTable;
        this.visitedLabel = visitedLabel;
        this.activeThreadsLabel = activeThreadsLabel;
        this.resultLabel = resultLabel;

    }

    public void start(Maze maze) {

        reset();
        mazePanel.setEditable(false);
        paused = false;
        searchFinished = false;

        visitedCount = 0;

        solver = new MazeSolver(maze);
        solver.setStepDelay(stepDelay);
        solver.start();

        BlockingQueue<MazeEvent> events = solver.getEvents();

        timer = new Timer(REFRESH_MS, e -> processEvents(events));
        timer.start();
    }

    private void processEvents(BlockingQueue<MazeEvent> events) {

        // show everything the workers have done since the last refresh
        MazeEvent event;

        while ((event = events.poll()) != null) {

            int threadId = event.getThreadId();

            switch (event.getType()) {

                
                case THREAD_CREATED:
                    Point startPt = event.getPosition();
                    updateThread(threadId, "Waiting", "(" + startPt.y + ", " + startPt.x + ")");
                    break;
                    
                
                case VISITED:
                    visitedCount++;
                    Point visitedPoint = event.getPosition();
                    mazePanel.markVisited(visitedPoint.y,visitedPoint.x,threadId);
                    updateThread(threadId,"Running","(" + visitedPoint.y + ", " + visitedPoint.x + ")");
                    break;

                case MOVE:
                    Point movePoint = event.getPosition();
                    mazePanel.moveRat(threadId,movePoint.y,movePoint.x);
                    break;

                case SOLUTION_FOUND:
                    List<Point> path = event.getPath();
                    mazePanel.setSolutionPath(path);
                    updateThread(threadId,"Solution Found","(" + movePointY(path) + ", " + movePointX(path) + ")");
                    break;

                case THREAD_FINISHED:
                    Object[] data = threadData.get(threadId);
                    if (data != null && !"Solution Found".equals(data[1])) {
                        updateThread(threadId, "Finished", (String) data[2]);
                        //mazePanel.removeRat(threadId);
                    }
                    break;

                case SEARCH_FINISHED:

                    timer.stop();
                    paused = false;
                    searchFinished = true;
                    mazePanel.setEditable(true);
                    
                    SearchResult result = solver.getSearchResult();

                    resultLabel.setText("Result: " +(result.isSolutionFound() ? "Found" : "Not Found")+ " | Total Workers: " + result.getTotalWorkers()+ " | Max Concurrent: " + result.getMaxConcurrentThreads());
                    
                    break;

                default:
                    break;
            }
        }
        refreshTable();
        updateLabels();
        mazePanel.repaint();
    }

    private int movePointY(List<Point> path) {
        return path.get(path.size() - 1).y;
    }

    private int movePointX(List<Point> path) {
        return path.get(path.size() - 1).x;
    }

    private void updateThread(int threadId, String status, String position) {

        Object[] data = threadData.get(threadId);

        if (data == null) {
            data = new Object[]{threadId, status, position, position};
            threadData.put(threadId, data);
        } else {
            data[1] = status;
            if (!position.equals(data[2])) {
                data[3] = data[3] + " -> " + position;
            }
            data[2] = position;
        }
    }

    private void refreshTable() {

        DefaultTableModel model =
                (DefaultTableModel) threadsTable.getModel();

        model.setRowCount(0);

        for (Object[] data : threadData.values()) {
            model.addRow(data);
        }
    }

    private void updateLabels() {

        visitedLabel.setText("Visited: " + visitedCount);

        long runningCount = threadData.values().stream().filter(d -> "Running".equals(d[1]) || "Paused".equals(d[1])).count();
        int maxCores = Math.max(1, Runtime.getRuntime().availableProcessors());
        activeThreadsLabel.setText("Active: " + runningCount + " (Max: " + maxCores + ")");
    
        //int active = (solver == null) ? 0 : solver.getMaxConcurrentWorkers();

        //activeThreadsLabel.setText("Active Threads: " + active);
    }

    public void stop() {

        if (solver == null || searchFinished) {
            return;
        }

        if (!paused) {

            solver.pause();
            timer.stop();
            paused = true;

            for (Object[] data : threadData.values()) {
                if ("Running".equals(data[1])) {
                    data[1] = "Paused";
                }
            }

        } else {

            solver.resume();
            timer.start();
            paused = false;

            for (Object[] data : threadData.values()) {
                if ("Paused".equals(data[1])) {
                    data[1] = "Running";
                }
            }
        }

        refreshTable();
        updateLabels();
    }

    public void reset() {

        if (solver != null) {
            solver.stop();
            solver = null;
        }

        if (timer != null) {
            timer.stop();
            timer = null;
        }

        visitedCount = 0;
        threadData.clear();

        DefaultTableModel model =
                (DefaultTableModel) threadsTable.getModel();

        model.setRowCount(0);

        visitedLabel.setText("Visited: 0");
        activeThreadsLabel.setText("Active Threads: 0");

        mazePanel.clearSearch();
        mazePanel.setEditable(true);
        
        paused = false;
        searchFinished = false;
        resultLabel.setText("Result: -");
        
        perThreadEvents.clear();
        searchFinishedEventReceived = false;
        finalSearchEvent = null;

    }

    public int getVisitedCount() {
        return visitedCount;
    }
    
    
    public void setAnimationSpeed(int speed) {

        int inverted = 11 - speed;
        stepDelay = Math.max(5, inverted * inverted * 5);

        if (solver != null) {
            solver.setStepDelay(stepDelay);
        }
}
    
}

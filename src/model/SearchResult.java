/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author mmazn
 */
import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

public class SearchResult {

    private boolean solutionFound;
    private List<Point> solutionPath;
    private int visitedCells;
    private int totalWorkers;
    private int maxConcurrentThreads;


    public SearchResult() {
        solutionFound = false;
        solutionPath = new ArrayList<>();
        visitedCells = 0;
        totalWorkers = 0;
        maxConcurrentThreads = 0;
    }
    
    public boolean isSolutionFound() {
        return solutionFound;
    }

    public void setSolutionFound(boolean solutionFound) {
        this.solutionFound = solutionFound;
    }

    public List<Point> getSolutionPath() {
        return solutionPath;
    }

    public void setSolutionPath(List<Point> solutionPath) {
        this.solutionPath = new ArrayList<>(solutionPath);
    }

    public int getVisitedCells() {
        return visitedCells;
    }

    public void setVisitedCells(int visitedCells) {
        this.visitedCells = visitedCells;
    }

    public int getTotalWorkers() {
        return totalWorkers;
    }

    public void setTotalWorkers(int totalWorkers) {
        this.totalWorkers = totalWorkers;
    }

    public int getMaxConcurrentThreads() {
        return maxConcurrentThreads;
    }

    public void setMaxConcurrentThreads(int maxConcurrentThreads) {
        this.maxConcurrentThreads = maxConcurrentThreads;
    }
}
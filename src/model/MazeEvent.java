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
import java.util.List;

public class MazeEvent {

    
    public enum EventType {
        THREAD_CREATED,
        VISITED,
        MOVE,
        SOLUTION_FOUND,
        THREAD_FINISHED,
        SEARCH_FINISHED
    }


    private final EventType type;
    private final int threadId;
    private final Point position;
    private final List<Point> path;

    public MazeEvent(
            EventType type,
            int threadId,
            Point position,
            List<Point> path) {

        this.type = type;
        this.threadId = threadId;
        this.position = position;
        this.path = path;
    }

    public EventType getType() {
        return type;
    }

    public int getThreadId() {
        return threadId;
    }

    public Point getPosition() {
        return position;
    }

    public List<Point> getPath() {
        return path;
    }
}

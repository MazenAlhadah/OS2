/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gui;

/**
 *
 * @author mmazn
 */



import model.Maze;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class MazePanel extends JPanel {

    private Maze maze;

    private final int padding = 20;

    private final Color openColor = new Color(220, 235, 220);
    private final Color wallColor = new Color(65, 65, 65);
    private final Color startColor = new Color(255, 210, 50);
    private final Color endColor = new Color(50, 190, 90);
    private final Color gridColor = Color.GRAY;
    private final Color solutionColor = new Color(255, 215, 0);

    private final Color[] threadColors = {
        new Color(50, 130, 230),
        new Color(230, 70, 70),
        new Color(160, 90, 210),
        new Color(230, 140, 40),
        new Color(30, 170, 170),
        new Color(200, 80, 150),
        new Color(100, 150, 60),
        new Color(100, 100, 200)
    };

    private int[][] visitedByThread;

    private boolean[][] solutionPath;

    private int ratRow = 0;
    private int ratCol = 0;
private final Map<Integer, Point> ratPositions = new HashMap<>();
    private boolean ratVisible = true;
    private boolean editingEnabled = true;

    public MazePanel(Maze initialMaze) {

    this.maze = initialMaze;

        setBackground(Color.WHITE);

        setPreferredSize(
                new java.awt.Dimension(600, 450)
        );

        initializeSearchData();

        addMouseListener(new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                   
                
                if (!editingEnabled) {
                    return;
                }

                int cellSize = getCellSize();

                if (cellSize <= 0) {
                    return;
                }

                int offsetX = getOffsetX(cellSize);
                int offsetY = getOffsetY(cellSize);

                int x = e.getX() - offsetX;
                int y = e.getY() - offsetY;

                int mazePixels = cellSize * maze.getSize();

                if (x < 0 || y < 0 ||
                        x >= mazePixels || y >= mazePixels) {
                    return;
                }

                int col = x / cellSize;
                int row = y / cellSize;

                maze.toggleWall(row, col);
                
                repaint();
            }
        });
    }

    private void initializeSearchData() {

        int size = maze.getSize();

        visitedByThread = new int[size][size];

        solutionPath = new boolean[size][size];

        for (int row = 0; row < size; row++) {

            for (int col = 0; col < size; col++) {

                visitedByThread[row][col] = -1;
            }
        }
    }

    public void setMaze(Maze maze) {

        this.maze = maze;

        ratRow = 0;
        ratCol = 0;
        ratVisible = true;

        initializeSearchData();

        revalidate();
        repaint();
    }

    public void setEditable(boolean enabled) {

        editingEnabled = enabled;
    }


    public void moveRat(int threadId,int row, int col) {

        ratRow = row;
        ratCol = col;

        ratVisible = true;
        ratPositions.put(threadId, new Point(col, row));


        repaint();
    }
    
    public void removeRat(int threadId) {
        ratPositions.remove(threadId);
        repaint();
    }

    public void markVisited(int row, int col, int threadId) {

        if (row < 0 || row >= maze.getSize()
                || col < 0 || col >= maze.getSize()) {
            return;
        }

        if (visitedByThread[row][col] == -1) {

            visitedByThread[row][col] = threadId;
        }

        repaint();
    }

    public void setSolutionPath(List<Point> path) {

        for (Point point : path) {
            solutionPath[point.y][point.x] = true;
        }

        repaint();
    }

    public void clearSearch() {

        initializeSearchData();

        ratRow = 0;
        ratCol = 0;
        ratVisible = true;
        ratPositions.clear();
        repaint();
    }

    private int getCellSize() {

        int availableWidth = getWidth() - 2 * padding;
        int availableHeight = getHeight() - 2 * padding;

        return Math.min(
                availableWidth,
                availableHeight
        ) / maze.getSize();
    }

    private int getOffsetX(int cellSize) {

        return (getWidth() - cellSize * maze.getSize()) / 2;
    }

    private int getOffsetY(int cellSize) {

        return (getHeight() - cellSize * maze.getSize()) / 2;
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

   
        
        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        int size = maze.getSize();
        

        
        int cellSize = getCellSize();

        if (cellSize <= 0) {

            g2.dispose();
            return;
        }

        int offsetX = getOffsetX(cellSize);
        int offsetY = getOffsetY(cellSize);

        for (int row = 0; row < size; row++) {

            for (int col = 0; col < size; col++) {

                int x = offsetX + col * cellSize;
                int y = offsetY + row * cellSize;


            
                Color cellColor = openColor;

                if (maze.isWall(row, col)) {


                g2.setColor(wallColor);
                g2.fillRect(x, y, cellSize, cellSize);
                g2.setColor(gridColor);
                g2.drawRect(x, y, cellSize, cellSize);

                continue;

                } else {

                    if (visitedByThread[row][col] != -1) {

                        int index = Math.floorMod(
                                visitedByThread[row][col],
                                threadColors.length
                        );

                        cellColor = threadColors[index];
                    }

                    if (solutionPath[row][col]) {
                        cellColor = solutionColor;
                    }

                    if (row == 0 && col == 0) {
                        cellColor = startColor;
                    }

                    if (row == size - 1 && col == size - 1) {
                        cellColor = endColor;
                    }
                }

                g2.setColor(cellColor);
                g2.fillRect(x, y, cellSize, cellSize);

                g2.setColor(gridColor);
                g2.drawRect(x, y, cellSize, cellSize);

            }
        }

        drawStartAndEnd(g2, cellSize, offsetX, offsetY);
        
        
        for (Map.Entry<Integer, Point> entry : ratPositions.entrySet()) {

            int threadId = entry.getKey();
            Point position = entry.getValue();

            drawRat(
                    g2,
                    cellSize,
                    offsetX,
                    offsetY,
                    position.y,
                    position.x,
                    threadId
            );
        }

        
        
        

        g2.dispose();
    }

    
    public Maze getMaze() {
        return maze;
    }

    
    private void drawStartAndEnd(
            Graphics2D g2,
            int cellSize,
            int offsetX,
            int offsetY) {

        g2.setColor(Color.BLACK);

        g2.drawString(
                "S",
                offsetX + cellSize / 2 - 4,
                offsetY + cellSize / 2 + 5
        );

        int endX = offsetX + (maze.getSize() - 1) * cellSize;
        int endY = offsetY + (maze.getSize() - 1) * cellSize;

        g2.drawString(
                "E",
                endX + cellSize / 2 - 4,
                endY + cellSize / 2 + 5
        );
    }
    
    
    
    public void clearWalls() {

        int size = maze.getSize();

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                maze.setWall(row, col, false);
            }
        }

        clearSearch();
    }

    public void generateRandomWalls(double probability) {

        Random random = new Random();

        int size = maze.getSize();

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {

                if ((row == 0 && col == 0)
                        || (row == size - 1 && col == size - 1)) {
                    continue;
                }

                maze.setWall(
                        row,
                        col,
                        random.nextDouble() < probability
                );
            }
        }

        clearSearch();
        repaint();
    }

    private void drawRat(
            Graphics2D g2,
            int cellSize,
            int offsetX,
            int offsetY,
            int row,
            int col,
            int threadId) {

        int x = offsetX + col * cellSize;
        int y = offsetY + row * cellSize;

        int diameter = Math.max(8, cellSize / 2);

        int centerX = x + (cellSize - diameter) / 2;
        int centerY = y + (cellSize - diameter) / 2;

        g2.setColor(Color.BLACK);

        g2.fillOval(
                centerX,
                centerY,
                diameter,
                diameter
        );
        g2.setColor(Color.WHITE);
        g2.drawString(String.valueOf(threadId), centerX + diameter / 4, centerY + (3 * diameter) / 4);
    }
}

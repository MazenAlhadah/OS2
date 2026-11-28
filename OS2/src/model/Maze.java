/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author mmazn
 */
public class Maze {

    private int size;
    private Cell[][] cells;

    public Maze(int size) {

        if (size < 2 || size > 50) {
            throw new IllegalArgumentException(
                    "Maze size must be between 2 and 50"
            );
        }

        this.size = size;
        cells = new Cell[size][size];

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {
                cells[row][col] = new Cell(row, col);
            }
        }
    }

    public int getSize() {
        return size;
    }

    public Cell getCell(int row, int col) {
        return cells[row][col];
    }

    public boolean isWall(int row, int col) {
        return cells[row][col].isWall();
    }

    public void toggleWall(int row, int col) {

        if ((row == 0 && col == 0) ||
            (row == size - 1 && col == size - 1)) {
            return;
        }

        Cell cell = cells[row][col];
        cell.setWall(!cell.isWall());
    }

    public void setWall(int row, int col, boolean wall) {

        if ((row == 0 && col == 0) ||
            (row == size - 1 && col == size - 1)) {
            return;
        }

        cells[row][col].setWall(wall);
    }
}
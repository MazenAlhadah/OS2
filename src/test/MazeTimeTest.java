/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package test;

/**
 *
 * @author mmazn
 */

import model.Maze;
import algorithm.MazeSolver;

public class MazeTimeTest {

    public static void main(String[] args) throws InterruptedException {

        int[] mazeSizes = {10, 20, 25, 30, 50};

        System.out.println("Maze Execution Time Test");
        System.out.println("------------------------");

        for (int size : mazeSizes) {

            Maze maze = new Maze(size);
            MazeSolver solver = new MazeSolver(maze);

            long startTime = System.nanoTime();

            solver.start();

            while (!solver.isFinished()) {
                Thread.sleep(1);
            }

            long endTime = System.nanoTime();

            double elapsedTime =
                    (endTime - startTime) / 1_000_000_000.0;

            System.out.println("Maze Size: " + size + "x" + size);
            System.out.println(
                    "Solution Found: " + solver.isSolutionFound()
            );
            System.out.printf(
                    "Execution Time: %.6f seconds%n",
                    elapsedTime
            );
            System.out.println("------------------------");
        }
    }
}

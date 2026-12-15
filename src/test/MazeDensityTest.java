/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package test;

/**
 *
 * @author mmazn
 */

import algorithm.MazeSolver;
import model.Maze;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class MazeDensityTest {

    private static final int MAZE_SIZE = 20;
    private static final int NUMBER_OF_RUNS = 10;
    private static final long TIMEOUT_SECONDS = 30;

    private static final int[] WALL_PERCENTAGES = {30, 50, 70};

    public static void main(String[] args) throws InterruptedException {

        System.out.println("Maze Wall Density Test");
        System.out.println("======================");

        for (int percentage : WALL_PERCENTAGES) {

            int successfulRuns = 0;
            double totalTime = 0;

            System.out.println("\nWall Density: " + percentage + "%");

            for (int run = 1; run <= NUMBER_OF_RUNS; run++) {

                Maze maze = generateMaze(
                        MAZE_SIZE,
                        percentage,
                        run
                );

                MazeSolver solver = new MazeSolver(maze);

                long startTime = System.nanoTime();

                solver.start();

                long timeout = System.currentTimeMillis()
                        + TIMEOUT_SECONDS * 1000;

                while (!solver.isFinished()
                        && System.currentTimeMillis() < timeout) {

                    Thread.sleep(1);
                }

                if (!solver.isFinished()) {
                    solver.stop();

                    while (!solver.isFinished()) {
                        Thread.sleep(1);
                    }
                }

                long endTime = System.nanoTime();

                double elapsedTime =
                        (endTime - startTime) / 1_000_000.0;

                totalTime += elapsedTime;

                boolean solved = solver.isSolutionFound();

                if (solved) {
                    successfulRuns++;
                }

                System.out.printf(
                        "Run %d | Solved: %s | Time: %.3f ms%n",
                        run,
                        solved,
                        elapsedTime
                );
            }

            double averageTime = totalTime / NUMBER_OF_RUNS;

            System.out.println("----------------------");
            System.out.println("Wall Density: " + percentage + "%");
            System.out.println("Successful Runs: "
                    + successfulRuns + "/" + NUMBER_OF_RUNS);
            System.out.printf(
                    "Average Execution Time: %.3f ms%n",
                    averageTime
            );
        }

        System.out.println("\nTest Completed.");
    }

    private static Maze generateMaze(
            int size,
            int wallPercentage,
            int seed
    ) {

        Maze maze = new Maze(size);

        List<Point> availableCells = new ArrayList<>();

        for (int row = 0; row < size; row++) {
            for (int col = 0; col < size; col++) {

                if ((row == 0 && col == 0)
                        || (row == size - 1 && col == size - 1)) {
                    continue;
                }

                availableCells.add(new Point(row, col));
            }
        }

        Collections.shuffle(
                availableCells,
                new Random(seed)
        );

        int wallCount = (int) Math.round(
                availableCells.size() * wallPercentage / 100.0
        );

        for (int i = 0; i < wallCount; i++) {

            Point cell = availableCells.get(i);

            maze.setWall(cell.x, cell.y, true);
        }

        return maze;
    }
}

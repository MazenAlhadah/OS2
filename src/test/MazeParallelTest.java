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
import java.util.HashSet;
import java.util.Set;

public class MazeParallelTest {

    public static void main(String[] args) throws InterruptedException {

        int size = 50;

        Maze maze = new Maze(size);
        MazeSolver solver = new MazeSolver(maze);

        Set<String> observedThreads = new HashSet<>();

        System.out.println("Parallel Maze Solver Test");
        System.out.println("=========================");
        System.out.println("Maze Size: " + size + "x" + size);
        System.out.println("Starting solver...\n");

        solver.start();

        while (!solver.isFinished()) {

            int activeWorkers = solver.getActiveWorkers();

            for (Thread thread : Thread.getAllStackTraces().keySet()) {

                String name = thread.getName();

                if (name.startsWith("pool-") &&
                    observedThreads.add(name)) {

                    System.out.println(
                        "Thread Started: " + name +
                        " | ID: " + thread.getId()
                    );
                }
            }

            if (activeWorkers > 1) {
                System.out.println(
                    "Parallel Execution Detected!" +
                    " | Active Workers: " + activeWorkers
                );
            }

            Thread.sleep(1);
        }

        System.out.println("\n========== Final Results ==========");

        System.out.println(
            "Solution Found: " + solver.isSolutionFound()
        );

        System.out.println(
            "Total Different Threads Observed: " +
            observedThreads.size()
        );

        System.out.println(
            "Maximum Concurrent Workers: " +
            solver.getMaxConcurrentWorkers()
        );

        if (solver.getMaxConcurrentWorkers() > 1) {
            System.out.println(
                "Result: Parallel execution confirmed."
            );
        } else {
            System.out.println(
                "Result: No parallel execution was detected."
            );
        }

        System.out.println("Test Completed.");
    }
}

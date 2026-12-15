package test;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author mmazn
 */

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.concurrent.TimeUnit;

public class Tests {

    private static int passed = 0;
    private static int failed = 0;
    private static int skipped = 0;

    private static final long TIMEOUT = 10000;

    interface TestCase {
        void run() throws Exception;
    }

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("       RAT IN A MAZE - TEST RUNNER");
        System.out.println("========================================");

        test("T01 - Generate Maze Size 2", () -> {
            Object maze = createMaze(2);
            check(getMazeSize(maze) == 2, "Maze size should be 2");
        });

        test("T02 - Reject Maze Size 1", () -> {
            expectInvalidMaze(1);
        });

        test("T03 - Generate Maze Size 50", () -> {
            Object maze = createMaze(50);
            check(getMazeSize(maze) == 50, "Maze size should be 50");
        });

        test("T04 - Reject Maze Size 51", () -> {
            expectInvalidMaze(51);
        });

        test("T06 - Protect Starting Cell", () -> {
            Object maze = createMaze(2);
            setWall(maze, 0, 0, true);

            check(!isWall(maze, 0, 0),
                    "Starting cell must remain open");
        });

        test("T07 - Protect Destination Cell", () -> {
            Object maze = createMaze(2);
            setWall(maze, 1, 1, true);

            check(!isWall(maze, 1, 1),
                    "Destination cell must remain open");
        });

        skip("T08 - Clear Walls",
                "Requires GUI Clear Walls action");

        test("T09 - Solve Open Maze", () -> {
            Object maze = createMaze(5);
            Object solver = createSolver(maze);

            startSolver(solver);

            waitForCompletion(solver);

            check(isSolutionFound(solver),
                    "Open maze should have a solution");
        });

        test("T10 - No Available Route", () -> {
            Object maze = createMaze(3);

            setWall(maze, 0, 1, true);
            setWall(maze, 1, 0, true);

            Object solver = createSolver(maze);

            startSolver(solver);

            waitForCompletion(solver);

            check(!isSolutionFound(solver),
                    "Blocked maze should have no solution");
        });

        test("T11 - Create Parallel Branch", () -> {
            Object maze = createMaze(2);
            Object solver = createSolver(maze);

            startSolver(solver);

            waitForCompletion(solver);

            int workers = getWorkerCount(solver);

            check(workers >= 2,
                    "Expected at least two worker tasks, got " + workers);
        });

        test("T12 - Single Available Direction", () -> {
            Object maze = createMaze(2);

            setWall(maze, 0, 1, true);

            Object solver = createSolver(maze);

            startSolver(solver);

            waitForCompletion(solver);

            int workers = getWorkerCount(solver);

            check(workers == 1,
                    "Expected one worker task, got " + workers);
        });

        skip("T13 - Pause Visualization",
                "Requires Swing GUI interaction");

        skip("T14 - Resume Visualization",
                "Requires Swing GUI interaction");

        test("T15 - Stop Solver", () -> {
            Object maze = createMaze(50);
            Object solver = createSolver(maze);

            startSolver(solver);
            invoke(solver, "stop");

            boolean stopped = readBoolean(solver, "isStopped");

            check(stopped,
                    "Solver should report stop requested");
        });

        skip("T16 - Change Animation Speed",
                "Requires Swing slider interaction");

        test("T17 - Search Result and Statistics", () -> {
            Object maze = createMaze(5);
            Object solver = createSolver(maze);

            startSolver(solver);

            waitForCompletion(solver);

            check(isSolutionFound(solver),
                    "Solution should be found");

            int workers = getWorkerCount(solver);

            check(workers > 0,
                    "At least one worker should be created");

            System.out.println("      Total workers: " + workers);

            Integer maxWorkers = tryReadInt(
                    solver, "getMaxConcurrentWorkers");

            if (maxWorkers == null) {
                maxWorkers = tryReadInt(
                        solver, "getMaxConcurrentThreads");
            }

            if (maxWorkers != null) {
                System.out.println(
                        "      Maximum concurrency: " + maxWorkers);
            } else {
                System.out.println(
                        "      Maximum concurrency: Not exposed by API");
            }
        });

        printSummary();
    }

    private static void test(String name, TestCase test) {

        System.out.print("[RUN ] " + name + " ... ");

        try {
            test.run();

            passed++;

            System.out.println("PASS");

        } catch (Throwable ex) {

            failed++;

            System.out.println("FAIL");

            System.out.println("      Reason: " + ex.getMessage());
        }
    }

    private static void skip(String name, String reason) {

        skipped++;

        System.out.println("[SKIP] " + name);

        System.out.println("      Reason: " + reason);
    }

    private static Object createMaze(int size) throws Exception {

        Class<?> mazeClass = Class.forName("model.Maze");

        Constructor<?> constructor =
                mazeClass.getConstructor(int.class);

        return constructor.newInstance(size);
    }

    private static Object createSolver(Object maze)
            throws Exception {

        Class<?> solverClass =
                Class.forName("algorithm.MazeSolver");

        Constructor<?> constructor =
                solverClass.getConstructor(maze.getClass());

        return constructor.newInstance(maze);
    }

    private static int getMazeSize(Object maze) throws Exception {

        return ((Number) invoke(maze, "getSize")).intValue();
    }

    private static void setWall(
            Object maze, int row, int col, boolean wall)
            throws Exception {

        invoke(maze, "setWall",
                new Class<?>[]{
                    int.class, int.class, boolean.class
                },
                row, col, wall);
    }

    private static boolean isWall(
            Object maze, int row, int col)
            throws Exception {

        return (Boolean) invoke(
                maze,
                "isWall",
                new Class<?>[]{
                    int.class, int.class
                },
                row, col);
    }

    private static void expectInvalidMaze(int size)
            throws Exception {

        boolean rejected = false;

        try {
            createMaze(size);
        } catch (Exception ex) {
            Throwable cause = ex.getCause();

            if (cause instanceof IllegalArgumentException
                    || ex instanceof IllegalArgumentException) {
                rejected = true;
            } else {
                throw ex;
            }
        }

        check(rejected,
                "Invalid maze size should throw IllegalArgumentException");
    }

    private static void startSolver(Object solver)
            throws Exception {

        invoke(solver, "start");
    }

    private static void waitForCompletion(Object solver)
            throws Exception {

        long start = System.nanoTime();

        while (!readBoolean(solver, "isFinished")) {

            if (TimeUnit.NANOSECONDS.toMillis(
                    System.nanoTime() - start) > TIMEOUT) {

                invoke(solver, "stop");

                throw new RuntimeException(
                        "Search timed out after " + TIMEOUT + " ms");
            }

            Thread.sleep(10);
        }
    }

    private static boolean isSolutionFound(Object solver)
            throws Exception {

        return readBoolean(solver, "isSolutionFound");
    }

    private static int getWorkerCount(Object solver)
            throws Exception {

        Integer count = tryReadInt(solver, "getTotalThreads");

        if (count == null) {
            count = tryReadInt(solver, "getTotalWorkers");
        }

        if (count == null) {
            throw new NoSuchMethodException(
                    "No worker count getter found");
        }

        return count;
    }

    private static boolean readBoolean(
            Object object, String method)
            throws Exception {

        return (Boolean) invoke(object, method);
    }

    private static Integer tryReadInt(
            Object object, String method) {

        try {
            Object value = invoke(object, method);

            return ((Number) value).intValue();

        } catch (Exception ex) {
            return null;
        }
    }

    private static Object invoke(
            Object object, String method)
            throws Exception {

        Method m = object.getClass().getMethod(method);

        return m.invoke(object);
    }

    private static Object invoke(
            Object object,
            String method,
            Class<?>[] parameterTypes,
            Object... arguments)
            throws Exception {

        Method m = object.getClass().getMethod(
                method, parameterTypes);

        return m.invoke(object, arguments);
    }

    private static void check(
            boolean condition, String message) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void printSummary() {

        System.out.println();
        System.out.println("========================================");
        System.out.println("              TEST SUMMARY");
        System.out.println("========================================");

        System.out.println("Passed : " + passed);
        System.out.println("Failed : " + failed);
        System.out.println("Skipped: " + skipped);

        System.out.println("----------------------------------------");

        System.out.println(
                "Executed: " + (passed + failed));

        System.out.println(
                "Total   : " + (passed + failed + skipped));

        System.out.println("----------------------------------------");

        if (failed == 0) {
            System.out.println("RESULT: NO FAILURES");
        } else {
            System.out.println("RESULT: TESTS FAILED");
        }

        System.out.println("========================================");
    }
}

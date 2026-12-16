package algorithm;

/**
 * Shared by all workers to control how fast the search runs.
 * It adds a delay after each step and lets the GUI pause the workers.
 */
public class SearchPacer {

    private volatile int stepDelayMs = 0;
    private boolean paused = false;

    public void setStepDelay(int stepDelayMs) {
        this.stepDelayMs = stepDelayMs;
    }

    /** Called by a worker after each step. */
    public void step() throws InterruptedException {

        int delay = stepDelayMs;

        if (delay > 0) {
            Thread.sleep(delay);
        }

        synchronized (this) {
            while (paused) {
                wait();
            }
        }
    }

    public synchronized void pause() {
        paused = true;
    }

    public synchronized void resume() {
        paused = false;
        notifyAll();
    }
}

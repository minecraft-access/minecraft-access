package org.mcaccess.minecraftaccess.utils.condition;

import org.mcaccess.minecraftaccess.ClientConfig;

/**
 * An auto-refresh countdown timer for controlling interval execution of features.
 */
public class Interval {
    public long lastRunTime;
    private long delay;

    protected Interval(long lastRunTime, long delayInNanoTime) {
        this.lastRunTime = lastRunTime;
        delay = delayInNanoTime;
    }

    /**
     * Creates an interval with a delay in milliseconds.
     *
     * @param delay cooldown duration in milliseconds
     * @return a new {@link Interval}
     */
    public static Interval ms(long delay) {
        // 1 millisecond = 1*10^6 nanoseconds
        return new Interval(System.nanoTime(), Unit.MILLISECOND.toNano(delay));
    }

    /**
     * Creates an interval using {@link ClientConfig.General#multipleClickSpeedMilliseconds} as delay.
     *
     * @return a new {@link Interval}
     */
    public static Interval defaultDelay() {
        return ms(ClientConfig.getInstance().general.multipleClickSpeedMilliseconds);
    }

    public void reset() {
        lastRunTime = System.nanoTime();
    }

    /**
     * Check if the delay has cooled down. (Will auto-reset the timer if true)
     *
     * @return {@code true} if the delay has elapsed
     */
    public boolean isReady() {
        // There is configuration that set to 0 to disable the timer
        // ref: Read Crosshair - Repeat Narrating Interval (in milliseconds) (0 to disable)
        if (delay == 0) return false;
        if (System.nanoTime() - lastRunTime > delay) {
            reset();
            return true;
        } else {
            return false;
        }
    }

    public void setDelay(long delay, Unit unit) {
        this.delay = unit.toNano(delay);
    }

    public enum Unit {
        MILLISECOND(1_000_000),
        SECOND(1_000_000_000);

        private final long factor;

        Unit(long factor) {
            this.factor = factor;
        }

        public long toNano(long value) {
            return value * factor;
        }
    }
}

/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * A round a turning camera makes on its own. From {@link #startMillis()} it waits at the first point, turns evenly to
 * the next, waits there, and so on round to the first again. Viewers work the aim out from this rule, so nothing is
 * sent while the camera patrols. A sweep is two points.
 *
 * <pre>{@code
 * CameraPatrol sweep = CameraPatrol.builder()
 *         .start(System.currentTimeMillis())
 *         .speed(30)
 *         .point(60f, 15f, 2)
 *         .point(140f, 15f, 2)
 *         .build();
 * }</pre>
 *
 * <p>Angles are absolute, as {@link Camera#yaw()} and {@link Camera#pitch()} count them, and yaw turns from one
 * number to the next as written: 170 to 190 is 20 degrees. A leg takes the larger of the two differences divided by
 * the speed.
 *
 * <p>Immutable and thread-safe.
 *
 * @since API 1.7
 */
public final class CameraPatrol {

    /** Most points of one round. */
    public static final int MAX_POINTS = 16;

    /** One point of the round. */
    public static final class Point {
        private final float yaw;
        private final float pitch;
        private final double waitSeconds;

        private Point(float yaw, float pitch, double waitSeconds) {
            this.yaw = yaw;
            this.pitch = pitch;
            this.waitSeconds = waitSeconds;
        }

        /** @return the yaw in degrees */
        public float yaw() { return yaw; }
        /** @return the pitch in degrees, positive downwards */
        public float pitch() { return pitch; }
        /** @return how long the camera rests here, in seconds */
        public double waitSeconds() { return waitSeconds; }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Point)) return false;
            Point that = (Point) other;
            return Float.compare(yaw, that.yaw) == 0 && Float.compare(pitch, that.pitch) == 0
                    && Double.compare(waitSeconds, that.waitSeconds) == 0;
        }

        @Override
        public int hashCode() {
            return Objects.hash(yaw, pitch, waitSeconds);
        }
    }

    private final long startMillis;
    private final double speed;
    private final List<Point> points;

    private CameraPatrol(Builder builder) {
        this.startMillis = builder.startMillis;
        this.speed = builder.speed;
        this.points = Collections.unmodifiableList(new ArrayList<Point>(builder.points));
    }

    /** @return a new builder */
    public static Builder builder() {
        return new Builder();
    }

    /** @return when the round began, in milliseconds since 1970 */
    public long startMillis() { return startMillis; }
    /** @return how fast the camera turns, in degrees a second */
    public double speed() { return speed; }
    /** @return the points in order; unmodifiable */
    public List<Point> points() { return points; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof CameraPatrol)) return false;
        CameraPatrol that = (CameraPatrol) other;
        return startMillis == that.startMillis && Double.compare(speed, that.speed) == 0 && points.equals(that.points);
    }

    @Override
    public int hashCode() {
        return Objects.hash(startMillis, speed, points);
    }

    /** A fluent builder for {@link CameraPatrol}. */
    public static final class Builder {
        private long startMillis;
        private double speed = 20;
        private final List<Point> points = new ArrayList<Point>();

        private Builder() {
        }

        /** Sets when the round began, in milliseconds since 1970. @return this builder */
        public Builder start(long epochMillis) {
            if (epochMillis < 0) throw new IllegalArgumentException("start must not be negative");
            this.startMillis = epochMillis;
            return this;
        }

        /** Sets how fast the camera turns, above 0 up to 360 degrees a second; 20 by default. @return this builder */
        public Builder speed(double degreesPerSecond) {
            if (!(degreesPerSecond > 0 && degreesPerSecond <= 360)) {
                throw new IllegalArgumentException("speed must be above 0 and at most 360");
            }
            this.speed = degreesPerSecond;
            return this;
        }

        /** Adds a point; at most {@value #MAX_POINTS}. @return this builder */
        public Builder point(float yaw, float pitch, double waitSeconds) {
            if (!(yaw >= -3600f && yaw <= 3600f) || !(pitch >= -90f && pitch <= 90f)) {
                throw new IllegalArgumentException("yaw or pitch out of range");
            }
            if (!(waitSeconds >= 0 && waitSeconds <= 3600)) {
                throw new IllegalArgumentException("wait must be 0 to 3600 seconds");
            }
            if (points.size() == MAX_POINTS) throw new IllegalArgumentException("at most " + MAX_POINTS + " points");
            points.add(new Point(yaw, pitch, waitSeconds));
            return this;
        }

        /** @return the round; it needs at least two points */
        public CameraPatrol build() {
            if (points.size() < 2) throw new IllegalArgumentException("a patrol needs two points");
            return new CameraPatrol(this);
        }
    }
}

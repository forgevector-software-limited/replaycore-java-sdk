/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * A fixed viewpoint in a world. Only what is inside its view ever leaves the cloud.
 *
 * <p>The id is chosen by the caller: putting a camera with the same id again changes it.
 *
 * <pre>{@code
 * Camera gate = Camera.builder(gateId, "Front gate", "world")
 *         .position(120.5, 72, -40.5)
 *         .rotation(180f, 15f)
 *         .range(32)
 *         .group("koth-1")
 *         .build();
 * }</pre>
 *
 * <p>Immutable and thread-safe.
 *
 * @since API 1.6
 */
public final class Camera {

    /** Longest {@link #name()} in characters. */
    public static final int MAX_NAME_LENGTH = 48;
    /** Most tags a camera can carry. */
    public static final int MAX_TAGS = 8;

    private final UUID id;
    private final String name;
    private final String world;
    private final double x;
    private final double y;
    private final double z;
    private final float yaw;
    private final float pitch;
    private final int fov;
    private final int range;
    private final UUID owner;
    private final String group;
    private final List<String> tags;
    private final long footageWindowSeconds;
    private final int clipKeepDays;

    private Camera(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.world = builder.world;
        this.x = builder.x;
        this.y = builder.y;
        this.z = builder.z;
        this.yaw = builder.yaw;
        this.pitch = builder.pitch;
        this.fov = builder.fov;
        this.range = builder.range;
        this.owner = builder.owner;
        this.group = builder.group;
        this.tags = Collections.unmodifiableList(new ArrayList<String>(builder.tags));
        this.footageWindowSeconds = builder.footageWindowSeconds;
        this.clipKeepDays = builder.clipKeepDays;
    }

    /**
     * @param id    the caller's id for this camera
     * @param name  1 to {@value #MAX_NAME_LENGTH} characters
     * @param world the Bukkit world name
     * @return a new builder
     */
    public static Builder builder(UUID id, String name, String world) {
        return new Builder(id, name, world);
    }

    /** @return a builder holding every value of this camera */
    public Builder toBuilder() {
        Builder builder = new Builder(id, name, world).position(x, y, z).rotation(yaw, pitch).fov(fov).range(range)
                .owner(owner).group(group).footageWindowSeconds(footageWindowSeconds).clipKeepDays(clipKeepDays);
        for (String tag : tags) builder.tag(tag);
        return builder;
    }

    /** @return the camera id */
    public UUID id() { return id; }
    /** @return the name shown to viewers */
    public String name() { return name; }
    /** @return the Bukkit world name */
    public String world() { return world; }
    /** @return the eye x coordinate */
    public double x() { return x; }
    /** @return the eye y coordinate */
    public double y() { return y; }
    /** @return the eye z coordinate */
    public double z() { return z; }
    /** @return the yaw in degrees, as Bukkit counts it */
    public float yaw() { return yaw; }
    /** @return the pitch in degrees, positive downwards */
    public float pitch() { return pitch; }
    /** @return the field of view in degrees */
    public int fov() { return fov; }
    /** @return how far the camera sees, in blocks */
    public int range() { return range; }
    /** @return the player who owns the camera, if any */
    public Optional<UUID> owner() { return Optional.ofNullable(owner); }
    /** @return the group, if any */
    public Optional<String> group() { return Optional.ofNullable(group); }
    /** @return the tags; unmodifiable */
    public List<String> tags() { return tags; }
    /** @return how far back past footage can be watched, in seconds; 0 is live only */
    public long footageWindowSeconds() { return footageWindowSeconds; }
    /** @return how many days saved clips are kept; 0 is as long as the plan allows */
    public int clipKeepDays() { return clipKeepDays; }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Camera)) return false;
        Camera that = (Camera) other;
        return id.equals(that.id) && name.equals(that.name) && world.equals(that.world)
                && Double.compare(x, that.x) == 0 && Double.compare(y, that.y) == 0 && Double.compare(z, that.z) == 0
                && Float.compare(yaw, that.yaw) == 0 && Float.compare(pitch, that.pitch) == 0
                && fov == that.fov && range == that.range && Objects.equals(owner, that.owner)
                && Objects.equals(group, that.group) && tags.equals(that.tags)
                && footageWindowSeconds == that.footageWindowSeconds && clipKeepDays == that.clipKeepDays;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, world, x, y, z, yaw, pitch, fov, range);
    }

    /** A fluent builder for {@link Camera}. Out-of-range values are rejected, not clamped. */
    public static final class Builder {
        private final UUID id;
        private final String name;
        private final String world;
        private double x;
        private double y;
        private double z;
        private float yaw;
        private float pitch;
        private int fov = 70;
        private int range = 32;
        private UUID owner;
        private String group;
        private final List<String> tags = new ArrayList<String>();
        private long footageWindowSeconds;
        private int clipKeepDays;

        private Builder(UUID id, String name, String world) {
            this.id = Objects.requireNonNull(id, "id must not be null");
            this.name = text(name, "name", MAX_NAME_LENGTH);
            this.world = text(world, "world", 256);
        }

        /** Sets the eye position. @return this builder */
        public Builder position(double x, double y, double z) {
            if (!finite(x) || !finite(y) || !finite(z)) throw new IllegalArgumentException("position must be finite");
            this.x = x;
            this.y = y;
            this.z = z;
            return this;
        }

        /** Sets where the camera looks, in Bukkit's degrees. @return this builder */
        public Builder rotation(float yaw, float pitch) {
            if (!finite(yaw) || !(pitch >= -90f && pitch <= 90f)) {
                throw new IllegalArgumentException("yaw must be finite and pitch -90 to 90");
            }
            this.yaw = yaw;
            this.pitch = pitch;
            return this;
        }

        /** Sets the field of view, 30 to 110 degrees; 70 by default. @return this builder */
        public Builder fov(int degrees) {
            this.fov = between(degrees, 30, 110, "fov");
            return this;
        }

        /** Sets the range, 8 to 64 blocks; 32 by default. @return this builder */
        public Builder range(int blocks) {
            this.range = between(blocks, 8, 64, "range");
            return this;
        }

        /** Sets the owning player, or none. @return this builder */
        public Builder owner(UUID playerId) {
            this.owner = playerId;
            return this;
        }

        /** Sets the group, or none. @return this builder */
        public Builder group(String group) {
            this.group = group == null ? null : text(group, "group", MAX_NAME_LENGTH);
            return this;
        }

        /** Adds a tag; at most {@value #MAX_TAGS}. @return this builder */
        public Builder tag(String tag) {
            String value = text(tag, "tag", MAX_NAME_LENGTH);
            if (!tags.contains(value)) {
                if (tags.size() == MAX_TAGS) throw new IllegalArgumentException("at most " + MAX_TAGS + " tags");
                tags.add(value);
            }
            return this;
        }

        /** Sets how far back past footage can be watched; 0, the default, is live only. @return this builder */
        public Builder footageWindowSeconds(long seconds) {
            if (seconds < 0) throw new IllegalArgumentException("footageWindowSeconds must not be negative");
            this.footageWindowSeconds = seconds;
            return this;
        }

        /** Sets how long saved clips are kept; 0, the default, is as long as the plan allows. @return this builder */
        public Builder clipKeepDays(int days) {
            if (days < 0) throw new IllegalArgumentException("clipKeepDays must not be negative");
            this.clipKeepDays = days;
            return this;
        }

        /** @return the camera */
        public Camera build() {
            return new Camera(this);
        }

        private static boolean finite(double value) {
            return !Double.isNaN(value) && !Double.isInfinite(value);
        }

        private static int between(int value, int min, int max, String name) {
            if (value < min || value > max) {
                throw new IllegalArgumentException(name + " must be " + min + " to " + max);
            }
            return value;
        }

        private static String text(String value, String name, int max) {
            Objects.requireNonNull(value, name + " must not be null");
            String trimmed = value.trim();
            if (trimmed.isEmpty() || trimmed.length() > max) {
                throw new IllegalArgumentException(name + " must be 1 to " + max + " characters");
            }
            for (int i = 0; i < trimmed.length(); i++) {
                if (Character.isISOControl(trimmed.charAt(i))) {
                    throw new IllegalArgumentException(name + " must not contain control characters");
                }
            }
            return trimmed;
        }
    }
}

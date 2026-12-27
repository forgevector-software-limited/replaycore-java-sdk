/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * The moment an addon wants kept: a label and how much before and after it belongs to the clip.
 *
 * <pre>{@code
 * CameraTrigger raid = CameraTrigger.builder("Raid on the vault")
 *         .preRoll(Duration.ofSeconds(10))
 *         .postRoll(Duration.ofSeconds(60))
 *         .build();
 * }</pre>
 *
 * @since API 1.6
 */
public final class CameraTrigger {

    /** Longest {@link #label()} in characters. */
    public static final int MAX_LABEL_LENGTH = 96;

    private final String label;
    private final Duration preRoll;
    private final Duration postRoll;
    private final UUID player;

    private CameraTrigger(Builder builder) {
        this.label = builder.label;
        this.preRoll = builder.preRoll;
        this.postRoll = builder.postRoll;
        this.player = builder.player;
    }

    /**
     * @param label shown with the event, 1 to {@value #MAX_LABEL_LENGTH} characters
     * @return a new builder
     */
    public static Builder builder(String label) {
        return new Builder(label);
    }

    /** @return the label */
    public String label() { return label; }
    /** @return how long before the trigger the clip starts */
    public Duration preRoll() { return preRoll; }
    /** @return how long after the trigger the clip ends */
    public Duration postRoll() { return postRoll; }
    /** @return who set it off, if a player. @since API 1.7 */
    public Optional<UUID> player() { return Optional.ofNullable(player); }

    /** A fluent builder for {@link CameraTrigger}. */
    public static final class Builder {
        private final String label;
        private Duration preRoll = Duration.ofSeconds(10);
        private Duration postRoll = Duration.ofSeconds(30);
        private UUID player;

        private Builder(String label) {
            Objects.requireNonNull(label, "label must not be null");
            this.label = label.trim();
            if (this.label.isEmpty() || this.label.length() > MAX_LABEL_LENGTH) {
                throw new IllegalArgumentException("label must be 1 to " + MAX_LABEL_LENGTH + " characters");
            }
        }

        /** Sets the lead-in, 0 to 60 seconds; 10 by default. @return this builder */
        public Builder preRoll(Duration value) {
            this.preRoll = between(value, 0, 60, "preRoll");
            return this;
        }

        /** Sets the tail, 5 to 300 seconds; 30 by default. @return this builder */
        public Builder postRoll(Duration value) {
            this.postRoll = between(value, 5, 300, "postRoll");
            return this;
        }

        /** Names who set it off, so that the same player soon again joins this event. @return this builder. @since API 1.7 */
        public Builder player(UUID value) {
            this.player = value;
            return this;
        }

        /** @return the trigger */
        public CameraTrigger build() {
            return new CameraTrigger(this);
        }

        private static Duration between(Duration value, long min, long max, String name) {
            Objects.requireNonNull(value, name + " must not be null");
            if (value.getSeconds() < min || value.getSeconds() > max) {
                throw new IllegalArgumentException(name + " must be " + min + " to " + max + " seconds");
            }
            return value;
        }
    }
}

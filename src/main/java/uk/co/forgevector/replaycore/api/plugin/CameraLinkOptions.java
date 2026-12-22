/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.time.Duration;
import java.util.Objects;

/**
 * What a camera link allows. A link is live only and does not allow saving unless these say otherwise.
 *
 * <pre>{@code
 * CameraLinkOptions day = CameraLinkOptions.builder()
 *         .life(Duration.ofDays(1))
 *         .footage(true)
 *         .build();
 * }</pre>
 *
 * @since API 1.6
 */
public final class CameraLinkOptions {

    private final Duration life;
    private final boolean footage;
    private final boolean saving;

    private CameraLinkOptions(Builder builder) {
        this.life = builder.life;
        this.footage = builder.footage;
        this.saving = builder.saving;
    }

    /** @return a new builder: one hour, live only, no saving */
    public static Builder builder() {
        return new Builder();
    }

    /** @return how long the link works */
    public Duration life() { return life; }
    /** @return whether the camera's footage window can be watched as well as live */
    public boolean footage() { return footage; }
    /** @return whether a viewer may save clips */
    public boolean savingAllowed() { return saving; }

    /** A fluent builder for {@link CameraLinkOptions}. */
    public static final class Builder {
        private Duration life = Duration.ofHours(1);
        private boolean footage;
        private boolean saving;

        private Builder() {
        }

        /** Sets the life, 1 minute to 30 days; one hour by default. @return this builder */
        public Builder life(Duration value) {
            Objects.requireNonNull(value, "life must not be null");
            if (value.getSeconds() < 60 || value.getSeconds() > 30L * 24 * 3600) {
                throw new IllegalArgumentException("life must be 1 minute to 30 days");
            }
            this.life = value;
            return this;
        }

        /** Lets the link show the camera's footage window too. @return this builder */
        public Builder footage(boolean value) {
            this.footage = value;
            return this;
        }

        /** Lets a viewer of the link save clips. @return this builder */
        public Builder allowSaving(boolean value) {
            this.saving = value;
            return this;
        }

        /** @return the options */
        public CameraLinkOptions build() {
            return new CameraLinkOptions(this);
        }
    }
}

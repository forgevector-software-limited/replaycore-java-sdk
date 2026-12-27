/*
 * Copyright (c) ForgeVector Software Limited
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

/**
 * A link to a wall that fills itself with this server's cameras of one group, of one type, or that are worn.
 *
 * @since API 1.7
 */
public final class CameraWall {

    private final String group, type;
    private final boolean worn, chat, staff;
    private final Duration life;

    private CameraWall(Builder builder) {
        this.group = builder.group;
        this.type = builder.type;
        this.worn = builder.worn;
        this.chat = builder.chat;
        this.staff = builder.staff;
        this.life = builder.life;
    }

    /** @return a builder; name exactly one of group, type or worn */
    public static Builder builder() { return new Builder(); }

    public Optional<String> group() { return Optional.ofNullable(group); }
    public Optional<String> type() { return Optional.ofNullable(type); }
    public boolean worn() { return worn; }
    public boolean chat() { return chat; }
    public boolean staff() { return staff; }
    public Duration life() { return life; }

    /** Builds a {@link CameraWall}. */
    public static final class Builder {
        private String group, type;
        private boolean worn, chat, staff;
        private Duration life = Duration.ofHours(1);

        private Builder() {
        }

        /** Fills the wall with the cameras of this group. @return this builder */
        public Builder group(String value) {
            this.group = value;
            return this;
        }

        /** Fills the wall with the cameras of this type. @return this builder */
        public Builder type(String value) {
            this.type = value;
            return this;
        }

        /** Fills the wall with worn cameras. @return this builder */
        public Builder worn(boolean value) {
            this.worn = value;
            return this;
        }

        /** Shows the local chat of cameras that hear it. @return this builder */
        public Builder chat(boolean value) {
            this.chat = value;
            return this;
        }

        /** Marks the link as for staff. @return this builder */
        public Builder staff(boolean value) {
            this.staff = value;
            return this;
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

        public CameraWall build() {
            boolean grouped = group != null && !group.isEmpty(), typed = type != null && !type.isEmpty();
            if ((grouped ? 1 : 0) + (typed ? 1 : 0) + (worn ? 1 : 0) != 1
                    || group != null && !grouped || type != null && !typed) {
                throw new IllegalStateException("a wall names one of group, type or worn");
            }
            return new CameraWall(this);
        }
    }
}

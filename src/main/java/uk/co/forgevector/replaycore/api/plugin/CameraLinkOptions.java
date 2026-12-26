/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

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
    private static final List<String> MODES = Arrays.asList(
            "clean", "cctv", "vhs", "night", "thermal", "bodycam", "haunted", "bright", "boxes");

    private final boolean saving;
    private final boolean control;
    private final boolean chat;
    private final boolean actions;
    private final String clip;
    private final List<String> modes;
    private final boolean undelayed, turn, zoom, staff, code;
    private final UUID alerts;

    private CameraLinkOptions(Builder builder) {
        this.life = builder.life;
        this.footage = builder.footage;
        this.saving = builder.saving;
        this.control = builder.control;
        this.chat = builder.chat;
        this.actions = builder.actions;
        this.clip = builder.clip;
        this.modes = builder.modes;
        this.undelayed = builder.undelayed;
        this.turn = builder.turn;
        this.zoom = builder.zoom;
        this.staff = builder.staff;
        this.code = builder.code;
        this.alerts = builder.alerts;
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
    /** @return whether a viewer may turn the camera. @since API 1.7 */
    public boolean controlAllowed() { return control; }
    /** @return whether the link shows local chat. @since API 1.7 */
    public boolean chatShown() { return chat; }
    /** @return whether a viewer may set off the alarm or speak. @since API 1.7 */
    public boolean actionsAllowed() { return actions; }
    /** @return the event whose saved clip the link is for, if not the camera. @since API 1.7 */
    public Optional<String> clip() { return Optional.ofNullable(clip); }

    /** @return the picture styles a viewer may switch to, empty for none. @since API 1.7 */
    public List<String> modes() { return modes; }

    /** @return whether the link sees a delayed camera at once. @since API 1.7 */
    public boolean undelayed() { return undelayed; }
    /** @return whether a viewer who may control the camera may turn it. @since API 1.7 */
    public boolean turnAllowed() { return turn; }
    /** @return whether a viewer may zoom. @since API 1.7 */
    public boolean zoomAllowed() { return zoom; }
    /** @return whether the link is for staff. @since API 1.7 */
    public boolean staff() { return staff; }
    /** @return whether the link is asked for as a short code for a phone. @since API 1.7 */
    public boolean code() { return code; }
    /** @return the player whose phone alerts the link's page offers. @since API 1.7 */
    public Optional<UUID> alerts() { return Optional.ofNullable(alerts); }

    /** A fluent builder for {@link CameraLinkOptions}. */
    public static final class Builder {
        private Duration life = Duration.ofHours(1);
        private boolean footage;
        private boolean saving;
        private boolean control;
        private boolean chat;
        private boolean actions;
        private String clip;
        private List<String> modes = Collections.emptyList();
        private boolean undelayed, staff, code;
        private boolean turn = true, zoom = true;
        private UUID alerts;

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

        /**
         * Lets a viewer of the link turn a camera that can pan.
         *
         * @return this builder
         * @since API 1.7
         */
        public Builder control(boolean value) {
            this.control = value;
            return this;
        }

        /** Shows the local chat of a camera that hears it. @return this builder. @since API 1.7 */
        public Builder chat(boolean value) {
            this.chat = value;
            return this;
        }

        /** Lets a viewer set off the alarm, give a redstone pulse or speak. @return this builder. @since API 1.7 */
        public Builder actions(boolean value) {
            this.actions = value;
            return this;
        }

        /**
         * Makes a link to one event's saved clip, such as for an evidence tape, named by the event's id
         * ({@link CameraEvent#eventId()}); a replay id is not accepted. It does not expire; end it with
         * {@link ReplayCoreCameraApi#revokeLink}.
         *
         * @return this builder
         * @since API 1.7
         */
        public Builder clip(String eventId) {
            this.clip = eventId;
            return this;
        }

        /**
         * Sets the picture styles a viewer may switch to: clean, cctv, vhs, night, thermal, bodycam, haunted, bright
         * or boxes.
         *
         * @return this builder
         * @since API 1.7
         */
        public Builder modes(String... names) {
            List<String> copy = new ArrayList<String>();
            for (String name : Objects.requireNonNull(names, "modes must not be null")) {
                if (!MODES.contains(Objects.requireNonNull(name, "mode must not be null"))) {
                    throw new IllegalArgumentException("mode must be one of " + MODES);
                }
                copy.add(name);
            }
            this.modes = Collections.unmodifiableList(copy);
            return this;
        }

        /** Shows a delayed camera at once; only for staff, and needs control. @return this builder. @since API 1.7 */
        public Builder undelayed(boolean value) {
            this.undelayed = value;
            return this;
        }

        /** Takes turning away from a link with control. @return this builder. @since API 1.7 */
        public Builder turn(boolean value) {
            this.turn = value;
            return this;
        }

        /** Takes zooming away. @return this builder. @since API 1.7 */
        public Builder zoom(boolean value) {
            this.zoom = value;
            return this;
        }

        /**
         * Marks the link as for staff: it sees what really happens during a loop and is not counted as a viewer.
         *
         * @return this builder
         * @since API 1.7
         */
        public Builder staff(boolean value) {
            this.staff = value;
            return this;
        }

        /**
         * Asks for a short address that works once within a minute and opens the link, to show a phone.
         *
         * @return this builder
         * @since API 1.7
         */
        public Builder code(boolean value) {
            this.code = value;
            return this;
        }

        /** Offers this player, one of {@link Camera#alerts}, alerts on their phone. @return this builder. @since API 1.7 */
        public Builder alerts(UUID player) {
            this.alerts = player;
            return this;
        }

        /** @return the options */
        public CameraLinkOptions build() {
            if (undelayed && !control) throw new IllegalStateException("undelayed needs control");
            return new CameraLinkOptions(this);
        }
    }
}

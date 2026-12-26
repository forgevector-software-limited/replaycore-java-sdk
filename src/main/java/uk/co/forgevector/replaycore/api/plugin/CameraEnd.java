/*
 * Copyright (c) ForgeVector Software Limited
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Why a camera's picture ended and what is shown in its place, see {@link ReplayCoreCameraApi#end}. Everything but
 * the reason may be left out. Text is plain; the caller keeps the names of hidden players out of it. Immutable.
 *
 * @since API 1.7
 */
public final class CameraEnd {
    /** The most lines of text. */
    public static final int MAX_LINES = 3;
    /** The longest line. */
    public static final int MAX_LINE_LENGTH = 80;

    private static final List<String> REASONS = Arrays.asList(
            "broken", "jammed", "hacked", "no-power", "off", "expired", "out-of-range");
    private static final List<String> ANIMATIONS = Arrays.asList(
            "static", "tear", "burn", "glitch", "freeze", "bars", "fade", "tape");
    private static final List<String> AFTER = Arrays.asList("text", "static", "black", "last");
    private static final Pattern COLOUR = Pattern.compile("#[0-9a-fA-F]{6}");
    private static final List<String> SOUNDS = Arrays.asList(
            "burn", "static", "glitch", "power-down", "click", "tape", "tone", "none");

    private final String reason, animation, sound, colour, after;
    private final double seconds;
    private final UUID picture;
    private final List<String> lines;

    private CameraEnd(Builder builder) {
        this.reason = builder.reason;
        this.animation = builder.animation;
        this.sound = builder.sound;
        this.colour = builder.colour;
        this.after = builder.after;
        this.seconds = builder.seconds;
        this.picture = builder.picture;
        this.lines = builder.lines;
    }

    /** @return a builder. Reasons: broken, jammed, hacked, no-power, off, expired, out-of-range */
    public static Builder builder(String reason) {
        return new Builder(reason);
    }

    /** @return why the picture ended */
    public String reason() { return reason; }
    /** @return the lines shown, may be empty */
    public List<String> lines() { return lines; }
    /** @return how the picture goes, if said */
    public Optional<String> animation() { return Optional.ofNullable(animation); }
    /** @return how long that takes in seconds, 0 if not said */
    public double seconds() { return seconds; }
    /** @return the sound's name or {@code none}, if said */
    public Optional<String> sound() { return Optional.ofNullable(sound); }
    /** @return the text's colour as #rrggbb, if said */
    public Optional<String> colour() { return Optional.ofNullable(colour); }
    /** @return the uploaded picture to show, if any */
    public Optional<UUID> picture() { return Optional.ofNullable(picture); }
    /** @return what stays afterwards, if said */
    public Optional<String> after() { return Optional.ofNullable(after); }

    /** A fluent builder for {@link CameraEnd}. */
    public static final class Builder {
        private final String reason;
        private String animation, sound, colour, after;
        private double seconds;
        private UUID picture;
        private List<String> lines = Collections.emptyList();

        private Builder(String reason) {
            this.reason = one(reason, REASONS, "reason");
        }

        /** Sets at most {@value #MAX_LINES} lines of at most {@value #MAX_LINE_LENGTH} characters. @return this builder */
        public Builder lines(String... text) {
            if (text.length > MAX_LINES) throw new IllegalArgumentException("at most " + MAX_LINES + " lines");
            List<String> copy = new ArrayList<String>(text.length);
            for (String line : text) {
                if (Objects.requireNonNull(line, "line must not be null").length() > MAX_LINE_LENGTH) {
                    throw new IllegalArgumentException("a line is at most " + MAX_LINE_LENGTH + " characters");
                }
                copy.add(CameraOverlay.oneLine(line));
            }
            this.lines = Collections.unmodifiableList(copy);
            return this;
        }

        /** Sets static, tear, burn, glitch, freeze, bars, fade or tape. @return this builder */
        public Builder animation(String value) {
            this.animation = value == null ? null : one(value, ANIMATIONS, "animation");
            return this;
        }

        /** Sets how long the animation takes, 0.5 to 10 seconds. @return this builder */
        public Builder seconds(double value) {
            if (!(value >= 0.5 && value <= 10)) throw new IllegalArgumentException("seconds must be 0.5 to 10");
            this.seconds = value;
            return this;
        }

        /** Sets burn, static, glitch, power-down, click, tape, tone or none. @return this builder */
        public Builder sound(String name) {
            this.sound = name == null ? null : one(name, SOUNDS, "sound");
            return this;
        }

        /** Sets the text's colour as #rrggbb. @return this builder */
        public Builder colour(String value) {
            if (value != null && !COLOUR.matcher(value).matches()) {
                throw new IllegalArgumentException("colour must be #rrggbb");
            }
            this.colour = value;
            return this;
        }

        /** Sets an uploaded picture, see {@link ReplayCoreCameraApi#listAssets}. @return this builder */
        public Builder picture(UUID assetId) {
            this.picture = assetId;
            return this;
        }

        /** Sets what stays afterwards: text, static, black or last. @return this builder */
        public Builder after(String value) {
            this.after = value == null ? null : one(value, AFTER, "after");
            return this;
        }

        /** @return the end */
        public CameraEnd build() {
            return new CameraEnd(this);
        }

        private static String one(String value, List<String> allowed, String name) {
            if (!allowed.contains(value)) throw new IllegalArgumentException(name + " must be one of " + allowed);
            return value;
        }
    }
}

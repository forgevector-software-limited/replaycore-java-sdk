/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * How a camera's picture looks to viewers. Drawn in the browser only; a setting that is left out takes the preset's
 * value, and one the viewer's page does not know is ignored.
 *
 * <pre>{@code
 * CameraLook tape = CameraLook.builder()
 *         .preset("vhs")
 *         .set("grain", 40)
 *         .set("locked", true)
 *         .build();
 * }</pre>
 *
 * <p>Presets: clean, cctv, vhs, night, thermal, bodycam, haunted. Whole numbers 0 to 100: grain, lines, wobble,
 * curve, vignette, split, colour, contrast. fps: 0 for full, or 5 to 30. Switches: clock, rec, name, locked
 * (viewers may not turn the style off). Texts: logo and lens, the id of an uploaded picture.
 *
 * <p>Immutable and thread-safe.
 *
 * @since API 1.7
 */
public final class CameraLook {

    /** Most settings one look can hold. */
    public static final int MAX_SETTINGS = 32;

    private final Map<String, Object> settings;

    private CameraLook(Builder builder) {
        this.settings = Collections.unmodifiableMap(new LinkedHashMap<String, Object>(builder.settings));
    }

    /** @return a new builder */
    public static Builder builder() {
        return new Builder();
    }

    /** @return the settings by name; each value is an Integer, a Boolean or a String */
    public Map<String, Object> settings() {
        return settings;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof CameraLook && settings.equals(((CameraLook) other).settings);
    }

    @Override
    public int hashCode() {
        return settings.hashCode();
    }

    @Override
    public String toString() {
        return "CameraLook" + settings;
    }

    /** A fluent builder for {@link CameraLook}. */
    public static final class Builder {
        private final Map<String, Object> settings = new LinkedHashMap<String, Object>();

        private Builder() {
        }

        /** Sets the preset the other settings start from. @return this builder */
        public Builder preset(String preset) {
            return set("preset", preset);
        }

        /** Sets a number, -10000 to 10000. @return this builder */
        public Builder set(String name, int value) {
            if (value < -10_000 || value > 10_000) throw new IllegalArgumentException("value out of range");
            return put(name, value);
        }

        /** Sets a switch. @return this builder */
        public Builder set(String name, boolean value) {
            return put(name, value);
        }

        /** Sets a text of 1 to 64 characters. @return this builder */
        public Builder set(String name, String value) {
            Objects.requireNonNull(value, "value must not be null");
            if (value.isEmpty() || value.length() > 64) throw new IllegalArgumentException("value must be 1 to 64 characters");
            return put(name, value);
        }

        /** @return the look */
        public CameraLook build() {
            return new CameraLook(this);
        }

        private Builder put(String name, Object value) {
            Objects.requireNonNull(name, "name must not be null");
            if (!name.matches("[A-Za-z][A-Za-z0-9]{0,31}")) {
                throw new IllegalArgumentException("name must be 1 to 32 letters and digits");
            }
            if (!settings.containsKey(name) && settings.size() == MAX_SETTINGS) {
                throw new IllegalArgumentException("at most " + MAX_SETTINGS + " settings");
            }
            settings.put(name, value);
            return this;
        }
    }
}

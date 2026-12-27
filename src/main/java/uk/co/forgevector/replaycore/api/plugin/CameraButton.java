/*
 * Copyright (c) ForgeVector Software Limited
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/** A button on the sticks of a camera that is driven by the server's own plugin. Immutable. @since API 1.7 */
public final class CameraButton {
    private static final Pattern NAME = Pattern.compile("[a-z0-9-]{1,24}");
    private static final Pattern COLOUR = Pattern.compile("#[0-9a-fA-F]{6}");

    private final String name, label, colour;

    public CameraButton(String name, String label, String colour) {
        if (!NAME.matcher(name).matches()) throw new IllegalArgumentException("name must be a-z, 0-9 or -, 1 to 24");
        if (Objects.requireNonNull(label, "label must not be null").length() > 16) {
            throw new IllegalArgumentException("label must be at most 16 characters");
        }
        if (label.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("label must not contain line breaks or other control characters");
        }
        if (colour != null && !COLOUR.matcher(colour).matches()) {
            throw new IllegalArgumentException("colour must be #rrggbb");
        }
        this.name = name;
        this.label = label;
        this.colour = colour;
    }

    /** @return the name the input carries */
    public String name() { return name; }
    /** @return the words on the button */
    public String label() { return label; }
    /** @return the button's colour, if said */
    public Optional<String> colour() { return Optional.ofNullable(colour); }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof CameraButton)) return false;
        CameraButton that = (CameraButton) other;
        return name.equals(that.name) && label.equals(that.label) && Objects.equals(colour, that.colour);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, label, colour);
    }
}

/*
 * Copyright (c) ForgeVector Software Limited
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/** The stick a viewer turns a camera with. Immutable. @since API 1.7 */
public final class CameraJoystick {
    private static final List<String> LOOKS = Arrays.asList(
            "classic", "thumbstick", "arcade", "crosshair", "none", "own");
    private static final List<String> SIDES = Arrays.asList("left", "right");
    private static final Pattern COLOUR = Pattern.compile("#[0-9a-fA-F]{6}");

    private final String look, colour, side;
    private final UUID base, knob;

    CameraJoystick(String look, String colour, String side, UUID base, UUID knob) {
        this.look = Objects.requireNonNull(look, "look must not be null");
        this.colour = colour;
        this.side = side;
        this.base = base;
        this.knob = knob;
    }

    static CameraJoystick of(String look, String colour, String side, UUID base, UUID knob) {
        if (!LOOKS.contains(look)) throw new IllegalArgumentException("look must be one of " + LOOKS);
        if (side != null && !SIDES.contains(side)) throw new IllegalArgumentException("side must be one of " + SIDES);
        if (colour != null && !COLOUR.matcher(colour).matches()) {
            throw new IllegalArgumentException("colour must be #rrggbb");
        }
        return new CameraJoystick(look, colour, side, base, knob);
    }

    /** @return classic, thumbstick, arcade, crosshair, none or own */
    public String look() { return look; }
    /** @return the colour as #rrggbb, if said */
    public Optional<String> colour() { return Optional.ofNullable(colour); }
    /** @return left or right, if said */
    public Optional<String> side() { return Optional.ofNullable(side); }
    /** @return the uploaded picture under the stick, for {@code own} */
    public Optional<UUID> base() { return Optional.ofNullable(base); }
    /** @return the uploaded picture of the stick, for {@code own} */
    public Optional<UUID> knob() { return Optional.ofNullable(knob); }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof CameraJoystick)) return false;
        CameraJoystick that = (CameraJoystick) other;
        return look.equals(that.look) && Objects.equals(colour, that.colour) && Objects.equals(side, that.side)
                && Objects.equals(base, that.base) && Objects.equals(knob, that.knob);
    }

    @Override
    public int hashCode() {
        return Objects.hash(look, colour, side, base, knob);
    }
}

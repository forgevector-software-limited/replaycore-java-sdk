/*
 * Copyright (c) ForgeVector Software Limited
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** The sticks and buttons of a camera that is driven by the server's own plugin. Immutable. @since API 1.7 */
public final class CameraRaw {
    /** The most buttons. */
    public static final int MAX_BUTTONS = 6;

    private final boolean secondStick, zoom;
    private final List<CameraButton> buttons;

    CameraRaw(boolean secondStick, boolean zoom, List<CameraButton> buttons) {
        if (buttons.size() > MAX_BUTTONS) throw new IllegalArgumentException("at most " + MAX_BUTTONS + " buttons");
        Set<String> names = new HashSet<String>();
        for (CameraButton button : buttons) {
            if (button == null) throw new NullPointerException("button must not be null");
            if (!names.add(button.name())) {
                throw new IllegalArgumentException("two buttons are both named " + button.name());
            }
        }
        this.secondStick = secondStick;
        this.zoom = zoom;
        this.buttons = Collections.unmodifiableList(new ArrayList<CameraButton>(buttons));
    }

    /** @return whether there is a second stick */
    public boolean secondStick() { return secondStick; }
    /** @return whether there is a zoom control */
    public boolean zoom() { return zoom; }
    /** @return the buttons, may be empty */
    public List<CameraButton> buttons() { return buttons; }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof CameraRaw)) return false;
        CameraRaw that = (CameraRaw) other;
        return secondStick == that.secondStick && zoom == that.zoom && buttons.equals(that.buttons);
    }

    @Override
    public int hashCode() {
        return buttons.hashCode() * 4 + (secondStick ? 2 : 0) + (zoom ? 1 : 0);
    }
}

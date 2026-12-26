/*
 * Copyright (c) ForgeVector Software Limited
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** What a viewer's sticks and buttons say, see {@link CameraListener#inputReceived}. Immutable. @since API 1.7 */
public final class CameraInput {
    private final float x, y, x2, y2, zoom;
    private final Set<String> held;
    private final Map<String, Integer> presses;
    private final long seq;

    public CameraInput(float x, float y, float x2, float y2, float zoom, Set<String> held,
                       Map<String, Integer> presses, long seq) {
        this.x = axis(x);
        this.y = axis(y);
        this.x2 = axis(x2);
        this.y2 = axis(y2);
        this.zoom = axis(zoom);
        this.held = Collections.unmodifiableSet(new HashSet<String>(held));
        this.presses = Collections.unmodifiableMap(new LinkedHashMap<String, Integer>(presses));
        this.seq = seq;
    }

    private static float axis(float value) {
        return value >= -1f && value <= 1f ? value : value > 1f ? 1f : value < -1f ? -1f : 0f;
    }

    /** @return the first stick to the right, -1 to 1 */
    public float x() { return x; }
    /** @return the first stick upwards, -1 to 1 */
    public float y() { return y; }
    /** @return the second stick to the right, -1 to 1 */
    public float x2() { return x2; }
    /** @return the second stick upwards, -1 to 1 */
    public float y2() { return y2; }
    /** @return the zoom control, -1 to 1 */
    public float zoom() { return zoom; }
    /** @return the buttons held down now */
    public Set<String> held() { return held; }
    /** @return how often each button has been pressed, so that a short press is not lost */
    public Map<String, Integer> presses() { return presses; }
    /** @return the number of this input; a higher one is newer */
    public long seq() { return seq; }
}

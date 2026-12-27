/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.Objects;

/**
 * A line on a camera's timeline. Between {@link #off} and {@link #on} the camera gives no picture, live, in footage
 * and in clips.
 *
 * @since API 1.7
 */
public final class CameraNote {

    /** What the note does. */
    public enum Kind {
        OFF, ON, TEXT
    }

    private final Kind kind;
    private final String text;

    private CameraNote(Kind kind, String text) {
        this.kind = kind;
        this.text = Objects.requireNonNull(text, "text must not be null");
        if (text.length() > CameraOverlay.MAX_TEXT_LENGTH) throw new IllegalArgumentException("text is too long");
        CameraOverlay.oneLine(text);
    }

    /** @return the camera was switched off, such as {@code CAMERA DISABLED BY WEARER} */
    public static CameraNote off(String text) { return new CameraNote(Kind.OFF, text); }

    /** @return the camera is on again */
    public static CameraNote on(String text) { return new CameraNote(Kind.ON, text); }

    /** @return a line that changes nothing */
    public static CameraNote text(String text) { return new CameraNote(Kind.TEXT, text); }

    public Kind kind() { return kind; }
    public String text() { return text; }
}

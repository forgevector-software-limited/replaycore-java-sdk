/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Something drawn over a camera's picture: a banner, a label, a clock, a countdown, a border flash or an uploaded
 * image. Set it with {@link ReplayCoreCameraApi#overlay}; past footage and clips show what was on screen then.
 *
 * <pre>{@code
 * cameras.overlay(vault.id(), "alarm", CameraOverlay.banner("VAULT BREACHED").colour("#ff3030").pulse());
 * cameras.overlay(vault.id(), "lock", CameraOverlay.countdown(System.currentTimeMillis() + 60_000)
 *         .at(CameraOverlay.Corner.TOP_RIGHT));
 * }</pre>
 *
 * <p>Text is plain, one line of at most {@value #MAX_TEXT_LENGTH} characters. Immutable.
 *
 * @since API 1.7
 */
public final class CameraOverlay {

    /** Longest text in characters. */
    public static final int MAX_TEXT_LENGTH = 100;
    private static final int MAX_SENT_LENGTH = 200;

    private static final Pattern COLOUR = Pattern.compile("#[0-9a-fA-F]{6}");
    private static final Pattern IMAGE = Pattern.compile("[a-z0-9_-]{1,48}");

    /** Where on the picture. */
    public enum Corner {
        TOP_LEFT, TOP, TOP_RIGHT, LEFT, CENTRE, RIGHT, BOTTOM_LEFT, BOTTOM, BOTTOM_RIGHT
    }

    /** What is drawn. */
    public enum Kind {
        BANNER, LABEL, TITLE, CLOCK, COUNTDOWN, FLASH, IMAGE
    }

    private final Kind kind;
    private final String text;
    private final Corner at;
    private final String colour;
    private final String from;
    private final String image;
    private final long until;
    private final int seconds;
    private final boolean pulse;
    private final CameraText running;

    private CameraOverlay(Kind kind, String text, Corner at, String colour, String from, String image, long until,
                          int seconds, boolean pulse, CameraText running) {
        this.kind = kind;
        this.text = text;
        this.at = at;
        this.colour = colour;
        this.from = from;
        this.image = image;
        this.until = until;
        this.seconds = seconds;
        this.pulse = pulse;
        this.running = running;
    }

    private static CameraOverlay of(Kind kind, CameraText text) {
        Objects.requireNonNull(text, "text must not be null");
        if (!text.runs()) return of(kind, plain(text.at(Instant.EPOCH)));
        if (text.drawnLength() > MAX_TEXT_LENGTH || text.at(Instant.EPOCH).length() > MAX_SENT_LENGTH) {
            throw new IllegalArgumentException("text must be at most " + MAX_TEXT_LENGTH + " characters as drawn");
        }
        return new CameraOverlay(kind, null, null, null, null, null, 0, 0, false, text);
    }

    /** @return a banner with parts that run, such as {@code CameraText.text("Day 3 ").plus(CameraText.clock("HH:mm"))} */
    public static CameraOverlay banner(CameraText text) { return of(Kind.BANNER, text); }

    /** @return a label with parts that run, such as {@code CameraText.countUp(roundStarted)} */
    public static CameraOverlay label(CameraText text) { return of(Kind.LABEL, text); }

    /** @return a title with parts that run, such as {@code CameraText.countdownTicks(200)} */
    public static CameraOverlay title(CameraText text) { return of(Kind.TITLE, text); }

    private static CameraOverlay of(Kind kind, String text) {
        return new CameraOverlay(kind, text, null, null, null, null, 0, 0, false, null);
    }

    private static String plain(String text) {
        Objects.requireNonNull(text, "text must not be null");
        if (text.isEmpty() || text.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException("text must be 1 to " + MAX_TEXT_LENGTH + " characters");
        }
        return oneLine(text);
    }

    static String oneLine(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.isISOControl(text.charAt(i))) {
                throw new IllegalArgumentException("text must have no line breaks or other control characters");
            }
        }
        return text;
    }

    public static CameraOverlay banner(String text) { return of(Kind.BANNER, plain(text)); }
    public static CameraOverlay label(String text) { return of(Kind.LABEL, plain(text)); }
    public static CameraOverlay title(String text) { return of(Kind.TITLE, plain(text)); }

    /** @return a clock that stands still and shows this text, such as {@code DAY 42} */
    public static CameraOverlay clock(String text) { return of(Kind.CLOCK, plain(text)); }

    /** @return a clock that runs on from this date and time */
    public static CameraOverlay clock(LocalDateTime start) {
        String from = start.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        return new CameraOverlay(Kind.CLOCK, null, null, null, from, null, 0, 0, false, null);
    }

    /** @return a count down to this time, in milliseconds since 1970 */
    public static CameraOverlay countdown(long untilEpochMillis) {
        if (untilEpochMillis <= 0) throw new IllegalArgumentException("until must be a time");
        return new CameraOverlay(Kind.COUNTDOWN, null, null, null, null, null, untilEpochMillis, 0, false, null);
    }

    /** @return a flashing border, at most three times a second */
    public static CameraOverlay flash() { return of(Kind.FLASH, (String) null); }

    /** @return an image uploaded on the Dashboard, by its name */
    public static CameraOverlay image(String name) {
        Objects.requireNonNull(name, "name must not be null");
        if (!IMAGE.matcher(name).matches()) throw new IllegalArgumentException("name must be 1 to 48 of a-z 0-9 _ -");
        return new CameraOverlay(Kind.IMAGE, null, null, null, null, name, 0, 0, false, null);
    }

    /** @return this overlay in that place */
    public CameraOverlay at(Corner corner) {
        return new CameraOverlay(kind, text, corner, colour, from, image, until, seconds, pulse, running);
    }

    /** @return this overlay in that colour, {@code #rrggbb} */
    public CameraOverlay colour(String value) {
        if (value != null && !COLOUR.matcher(value).matches()) throw new IllegalArgumentException("colour must be #rrggbb");
        return new CameraOverlay(kind, text, at, value, from, image, until, seconds, pulse, running);
    }

    /** @return this overlay leaving by itself after so many seconds; 0 stays until cleared */
    public CameraOverlay seconds(int value) {
        if (value < 0 || value > 86_400) throw new IllegalArgumentException("seconds must be 0 to 86400");
        return new CameraOverlay(kind, text, at, colour, from, image, until, value, pulse, running);
    }

    /** @return this overlay pulsing; for a banner */
    public CameraOverlay pulse() {
        return new CameraOverlay(kind, text, at, colour, from, image, until, seconds, true, running);
    }

    public Kind kind() { return kind; }
    /** @return the text with parts that run, or null without any */
    public CameraText running() { return running; }
    /** @return the text, or null */
    public String text() { return text; }
    /** @return the place, or null for the kind's usual one */
    public Corner corner() { return at; }
    /** @return the colour, or null */
    public String colour() { return colour; }
    /** @return where a running clock starts, {@code yyyy-MM-dd HH:mm:ss}, or null */
    public String from() { return from; }
    /** @return the image name, or null */
    public String imageName() { return image; }
    /** @return when a countdown ends in milliseconds since 1970, or 0 */
    public long untilMillis() { return until; }
    /** @return how long it stays, or 0 */
    public int stays() { return seconds; }
    public boolean pulses() { return pulse; }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof CameraOverlay)) return false;
        CameraOverlay that = (CameraOverlay) other;
        return kind == that.kind && Objects.equals(text, that.text) && at == that.at
                && Objects.equals(colour, that.colour) && Objects.equals(from, that.from)
                && Objects.equals(image, that.image) && until == that.until && seconds == that.seconds
                && pulse == that.pulse && Objects.equals(running, that.running);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kind, text, at, colour, from, image, until, seconds, pulse, running);
    }
}

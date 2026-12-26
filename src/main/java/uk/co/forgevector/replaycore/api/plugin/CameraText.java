/*
 * Copyright (c) ForgeVector Software Limited
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Text for a banner, label or title with parts that run by themselves: the watcher's page draws them from the
 * footage's own time, so live view, rewind and clips all show what was true then, and nothing has to be sent again
 * every second. Plain parts are drawn exactly as given, braces included, so a player's text is safe in them.
 * Immutable.
 *
 * <pre>{@code
 * CameraText opens = CameraText.text("Vault opens in ").plus(CameraText.countdownTo(Instant.now().plusSeconds(90)));
 * cameras.overlay(vault.id(), "opens", CameraOverlay.banner(opens));
 * }</pre>
 *
 * @since API 1.7
 */
public final class CameraText {

    private static final int TEXT = 0, CLOCK = 1, DOWN = 2, UP = 3;
    /** A count is drawn in no more than this many characters. */
    private static final int COUNT_DRAWN = 10;
    /** A year and a day, the most a count may say. */
    private static final long MOST_SECONDS = 31_622_400L;
    private static final Pattern FIELD = Pattern.compile("yyyy|yy|HH|H|mm|m|ss|s|dd|d|MM|M|[ :./,-]");

    private static final class Part {
        final int kind;
        final String value;
        final Instant at;

        Part(int kind, String value, Instant at) {
            this.kind = kind;
            this.value = value;
            this.at = at;
        }

        @Override
        public boolean equals(Object other) {
            if (!(other instanceof Part)) return false;
            Part that = (Part) other;
            return kind == that.kind && Objects.equals(value, that.value) && Objects.equals(at, that.at);
        }

        @Override
        public int hashCode() {
            return Objects.hash(kind, value, at);
        }
    }

    private final List<Part> parts;

    private CameraText(List<Part> parts) {
        this.parts = parts;
    }

    private static CameraText of(int kind, String value, Instant at) {
        return new CameraText(Collections.singletonList(new Part(kind, value, at)));
    }

    /**
     * Text drawn as it is, one line.
     *
     * <pre>{@code CameraText.text(player.getName() + " is inside")}</pre>
     */
    public static CameraText text(String plain) {
        Objects.requireNonNull(plain, "text must not be null");
        return of(TEXT, CameraOverlay.oneLine(plain), null);
    }

    /**
     * The server's time of day and date: {@code H HH m mm s ss d dd M MM yy yyyy}, with space {@code : . / - ,}
     * between them.
     *
     * <pre>{@code CameraText.clock("HH:mm:ss")}</pre>
     */
    public static CameraText clock(String pattern) {
        Objects.requireNonNull(pattern, "pattern must not be null");
        if (pattern.isEmpty() || drawnClock(pattern) < 0) {
            throw new IllegalArgumentException(
                    "pattern must be made of H HH m mm s ss d dd M MM yy yyyy and space : . / - ,");
        }
        return of(CLOCK, pattern, null);
    }

    /**
     * A count down to a moment, which stays at 0:00.
     *
     * <pre>{@code CameraText.countdownTo(Instant.now().plusSeconds(300))}</pre>
     */
    public static CameraText countdownTo(Instant moment) {
        return of(DOWN, null, Objects.requireNonNull(moment, "moment must not be null"));
    }

    /**
     * A count down of this many server ticks from now.
     *
     * <pre>{@code CameraText.countdownTicks(20 * 90)}</pre>
     */
    public static CameraText countdownTicks(long ticks) {
        if (ticks < 0) throw new IllegalArgumentException("ticks must not be negative");
        return countdownTo(Instant.now().plusMillis(Math.multiplyExact(ticks, 50L)));
    }

    /**
     * The time gone by since a moment, counting up.
     *
     * <pre>{@code CameraText.countUp(roundStarted)}</pre>
     */
    public static CameraText countUp(Instant since) {
        return of(UP, null, Objects.requireNonNull(since, "since must not be null"));
    }

    /** @return this text with that one after it */
    public CameraText plus(CameraText next) {
        List<Part> joined = new ArrayList<Part>(parts);
        joined.addAll(Objects.requireNonNull(next, "next must not be null").parts);
        return new CameraText(Collections.unmodifiableList(joined));
    }

    /** @return this text with plain text after it */
    public CameraText plus(String plain) {
        return plus(text(plain));
    }

    /** @return whether any part runs by itself */
    public boolean runs() {
        for (Part part : parts) if (part.kind != TEXT) return true;
        return false;
    }

    /** @return whether a part is a clock, which counts from the server's local time */
    public boolean hasClock() {
        for (Part part : parts) if (part.kind == CLOCK) return true;
        return false;
    }

    /** @return how many characters the watcher sees */
    public int drawnLength() {
        int length = 0;
        for (Part part : parts) {
            length += part.kind == TEXT ? part.value.length()
                    : part.kind == CLOCK ? drawnClock(part.value) : COUNT_DRAWN;
        }
        return length;
    }

    /** @return what the recorder sends at this moment */
    public String at(Instant now) {
        boolean running = runs();
        StringBuilder out = new StringBuilder();
        for (Part part : parts) {
            if (part.kind == TEXT) {
                out.append(running ? part.value.replace("{", "{{") : part.value);
            } else if (part.kind == CLOCK) {
                out.append("{time:").append(part.value).append('}');
            } else {
                // A second that has begun is still to run, and is not yet gone by.
                long seconds = part.kind == DOWN ? (part.at.toEpochMilli() - now.toEpochMilli() + 999L) / 1000L
                        : (now.toEpochMilli() - part.at.toEpochMilli()) / 1000L;
                out.append(part.kind == DOWN ? "{down:" : "{up:")
                        .append(Math.max(0L, Math.min(MOST_SECONDS, seconds))).append('}');
            }
        }
        return out.toString();
    }

    private static int drawnClock(String pattern) {
        Matcher field = FIELD.matcher(pattern);
        int drawn = 0;
        int end = 0;
        while (field.find() && field.start() == end) {
            end = field.end();
            String found = field.group();
            drawn += found.equals("yyyy") ? 4 : Character.isLetter(found.charAt(0)) ? 2 : 1;
        }
        return end == pattern.length() ? drawn : -1;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof CameraText && parts.equals(((CameraText) other).parts);
    }

    @Override
    public int hashCode() {
        return parts.hashCode();
    }

    /** @return the text with what runs in brackets, the same for the same text whenever asked */
    @Override
    public String toString() {
        StringBuilder out = new StringBuilder();
        for (Part part : parts) {
            if (part.kind == TEXT) out.append(part.value);
            else out.append('[').append(part.kind).append(' ').append(part.value != null ? part.value : part.at).append(']');
        }
        return out.toString();
    }
}

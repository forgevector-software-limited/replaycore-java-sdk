/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.time.Duration;
import java.util.Objects;
import java.util.UUID;

/**
 * A request to clip the moments around an event, handed to {@link ReplayCoreClipApi#saveEventClip}. Unlike
 * {@link ReplayCoreClipApi#saveClip}, which only looks back, an event clip also covers time AFTER the event:
 * the recorder notes the moment now, waits for the {@link #after()} time to be recorded, then cuts the window
 * {@code [event - before, event + after]}. It needs no match scope.
 *
 * <pre>{@code
 * EventClipRequest request = EventClipRequest.builder(staffUuid, suspectUuid)
 *         .before(Duration.ofSeconds(60))
 *         .after(Duration.ofSeconds(30))
 *         .label("Reach flag")
 *         .notifyRequester(true)
 *         .build();
 * api.clips().ifPresent(clips -> {
 *     ReplayCoreClipApi.SaveResult result = clips.saveEventClip(request);
 * });
 * }</pre>
 *
 * <p>The recorder clamps the window, never the other way round: {@link #before()} to the server's clip cap
 * ({@code clip.max-duration-seconds}) and to how long the target has been online this session, then
 * {@link #after()} to whatever is left of the cap, so the whole clip is never longer than the cap. The
 * {@link #label()} is written as a timeline marker at the event moment, so it shows on the clip's scrubber.
 *
 * <p>Immutable and thread-safe once built.
 *
 * @since API 1.4
 */
public final class EventClipRequest {

    /** The longest {@link #label()} kept; a longer label is cut to this many characters. */
    public static final int MAX_LABEL_CHARS = 128;
    /** The {@link #before()} used when the builder is not given one: 30 seconds. */
    public static final Duration DEFAULT_BEFORE = Duration.ofSeconds(30);

    private final UUID requester;
    private final UUID target;
    private final Duration before;
    private final Duration after;
    private final String label;
    private final boolean notifyRequester;

    private EventClipRequest(Builder builder) {
        this.requester = builder.requester;
        this.target = builder.target;
        this.before = builder.before;
        this.after = builder.after;
        this.label = builder.label;
        this.notifyRequester = builder.notifyRequester;
    }

    /**
     * Starts a request.
     *
     * @param requester the clip's attribution; the watch link is delivered to this player when
     *                  {@link Builder#notifyRequester(boolean)} is on. Must not be {@code null}.
     * @param target    the player the clip follows; must be online when the request is made. Must not be
     *                  {@code null}.
     * @return a builder with {@link #DEFAULT_BEFORE} before, nothing after, no label and notification on
     */
    public static Builder builder(UUID requester, UUID target) {
        return new Builder(requester, target);
    }

    /** @return the clip's attribution; never {@code null} */
    public UUID requester() {
        return requester;
    }

    /** @return the player the clip follows; never {@code null} */
    public UUID target() {
        return target;
    }

    /** @return the requested time before the event; never {@code null} or negative */
    public Duration before() {
        return before;
    }

    /** @return the requested time after the event; never {@code null} or negative */
    public Duration after() {
        return after;
    }

    /** @return the label written as a timeline marker at the event, or {@code null} for none */
    public String label() {
        return label;
    }

    /** @return whether the watch link is sent to the requester when it is ready */
    public boolean notifyRequester() {
        return notifyRequester;
    }

    @Override
    public String toString() {
        return "EventClipRequest{requester=" + requester + ", target=" + target + ", before=" + before
                + ", after=" + after + ", label=" + label + ", notifyRequester=" + notifyRequester + '}';
    }

    /** Builds an {@link EventClipRequest}. Not thread-safe; build on one thread. */
    public static final class Builder {
        private final UUID requester;
        private final UUID target;
        private Duration before = DEFAULT_BEFORE;
        private Duration after = Duration.ZERO;
        private String label;
        private boolean notifyRequester = true;

        private Builder(UUID requester, UUID target) {
            this.requester = Objects.requireNonNull(requester, "requester must not be null");
            this.target = Objects.requireNonNull(target, "target must not be null");
        }

        /**
         * How much gameplay before the event to include. {@code null} or negative means none.
         *
         * @param value the time before the event
         * @return this builder
         */
        public Builder before(Duration value) {
            this.before = nonNegative(value);
            return this;
        }

        /**
         * How much gameplay after the event to include. The recorder waits this long before cutting the
         * clip. {@code null} or negative means none.
         *
         * @param value the time after the event
         * @return this builder
         */
        public Builder after(Duration value) {
            this.after = nonNegative(value);
            return this;
        }

        /**
         * A short label for the event, written as a timeline marker at the event moment. Control characters
         * are removed and it is cut to {@link #MAX_LABEL_CHARS}; {@code null} or blank means no marker.
         *
         * @param value the label
         * @return this builder
         */
        public Builder label(String value) {
            this.label = sanitise(value);
            return this;
        }

        /**
         * Whether to send the watch link to the requester when the clip is ready (default {@code true}).
         * When off, the link is written to the server log instead.
         *
         * @param value whether to notify the requester
         * @return this builder
         */
        public Builder notifyRequester(boolean value) {
            this.notifyRequester = value;
            return this;
        }

        /** @return the request */
        public EventClipRequest build() {
            return new EventClipRequest(this);
        }

        private static Duration nonNegative(Duration value) {
            return value == null || value.isNegative() ? Duration.ZERO : value;
        }

        private static String sanitise(String value) {
            if (value == null) return null;
            StringBuilder out = new StringBuilder(Math.min(value.length(), MAX_LABEL_CHARS));
            for (int i = 0; i < value.length() && out.length() < MAX_LABEL_CHARS; i++) {
                char c = value.charAt(i);
                if (Character.isISOControl(c)) continue;
                if (Character.isHighSurrogate(c) && out.length() == MAX_LABEL_CHARS - 1) break;
                out.append(c);
            }
            String trimmed = out.toString().trim();
            return trimmed.isEmpty() ? null : trimmed;
        }
    }
}

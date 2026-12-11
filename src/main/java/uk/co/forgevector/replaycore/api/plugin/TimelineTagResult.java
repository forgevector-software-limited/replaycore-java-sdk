/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.Optional;
import java.util.OptionalLong;

/**
 * The confirmed outcome of {@link ReplayCoreTimelineApi#tagTimelineEventWithResult(IntegrationBookmark)}: whether
 * the event was written onto the recording and, when it was, where.
 *
 * <pre>{@code
 * TimelineTagResult result = api.timeline().tagTimelineEventWithResult(
 *         IntegrationBookmark.builder("MyAntiCheat", "flag").player(uuid, name).build());
 * if (result.accepted()) {
 *     // Store these with your own case record so staff can jump straight to the moment.
 *     String replay = result.replayId().get();
 *     long position = result.replayTick().getAsLong(); // ticks from the start of that replay

 * } else if (result.status() == TimelineTagResult.Status.NOT_RECORDING) {
 *     // Capture is stopped (for example /replaycore forcestop); nothing was written.
 * }
 * }</pre>
 *
 * <p>{@link #replayId()} is the replay (archive) that was being written at that moment, the id the REST API
 * returns for it, and {@link #replayTick()} is where in that replay the event sits: the tick the marker is stamped
 * on, counted from the replay's first tick (twenty ticks a second of recorded time). Together they locate the
 * moment. {@link #tick()} is the value {@link RecordingControlApi#currentTick()} reported at the same moment: a
 * server-wide clock for ordering and correlating with your own earlier {@code currentTick()} readings, not a
 * position inside a replay (it keeps counting while capture is paused and across replays). A recorder build older
 * than API 1.4 cannot report any of them, so the default implementation returns {@link Status#ACCEPTED} or
 * {@link Status#REJECTED} with all three empty.
 *
 * <p>Immutable and thread-safe.
 *
 * @since API 1.4
 */
public final class TimelineTagResult {

    /** Why an event was or was not written. New constants may be added at the end in later versions. */
    public enum Status {
        /** The event was buffered onto the live recording. */
        ACCEPTED,
        /**
         * Nothing was written because capture is stopped on this server: the operator emergency stop
         * ({@code /replaycore forcestop}), the cloud kill-switch, a full storage quota or the plan's player limit.
         */
        NOT_RECORDING,
        /** The per-tick bookmark buffer was momentarily full; the event was dropped. Retry on a later tick. */
        BUFFER_FULL,
        /** The event was not written and the recorder could not say why (a recorder older than API 1.4). */
        REJECTED
    }

    private static final TimelineTagResult NOT_RECORDING_RESULT =
            new TimelineTagResult(Status.NOT_RECORDING, -1L, -1L, null, null);
    private static final TimelineTagResult BUFFER_FULL_RESULT =
            new TimelineTagResult(Status.BUFFER_FULL, -1L, -1L, null, null);
    private static final TimelineTagResult REJECTED_RESULT =
            new TimelineTagResult(Status.REJECTED, -1L, -1L, null, null);
    private static final TimelineTagResult ACCEPTED_UNKNOWN_RESULT =
            new TimelineTagResult(Status.ACCEPTED, -1L, -1L, null, null);

    private final Status status;
    private final long tick;
    private final long replayTick;
    private final String replayId;
    private final String sessionId;

    private TimelineTagResult(Status status, long tick, long replayTick, String replayId, String sessionId) {
        this.status = status;
        this.tick = tick;
        this.replayTick = replayTick;
        this.replayId = replayId;
        this.sessionId = sessionId;
    }

    /**
     * An accepted event and where it was written.
     *
     * @param tick      the {@link RecordingControlApi#currentTick()} value when the event was accepted; negative when
     *                  unknown
     * @param replayId  the replay that was being written ({@link RecordingSession#replayId()}), or {@code null}
     *                  when unknown
     * @param sessionId the recording's {@link RecordingSession#sessionId()}, or {@code null} when unknown
     * @return the result, with no {@link #replayTick()}; never {@code null}
     */
    public static TimelineTagResult accepted(long tick, String replayId, String sessionId) {
        return accepted(tick, -1L, replayId, sessionId);
    }

    /**
     * An accepted event and where it was written, including its position in the replay.
     *
     * @param tick       the {@link RecordingControlApi#currentTick()} value when the event was accepted; negative
     *                   when unknown
     * @param replayTick the tick of {@code replayId} the event is stamped on, counted from that replay's first tick;
     *                   negative when unknown
     * @param replayId   the replay that was being written ({@link RecordingSession#replayId()}), or {@code null}
     *                   when unknown
     * @param sessionId  the recording's {@link RecordingSession#sessionId()}, or {@code null} when unknown
     * @return the result; never {@code null}
     */
    public static TimelineTagResult accepted(long tick, long replayTick, String replayId, String sessionId) {
        if (tick < 0L && replayTick < 0L && replayId == null && sessionId == null) {
            return ACCEPTED_UNKNOWN_RESULT;
        }
        return new TimelineTagResult(Status.ACCEPTED, tick, replayTick, replayId, sessionId);
    }

    /**
     * A rejected event.
     *
     * @param status why it was rejected; must not be {@code null} or {@link Status#ACCEPTED}
     * @return the result; never {@code null}
     */
    public static TimelineTagResult rejected(Status status) {
        if (status == null || status == Status.ACCEPTED) {
            throw new IllegalArgumentException("a rejection needs a rejection status");
        }
        switch (status) {
            case NOT_RECORDING: return NOT_RECORDING_RESULT;
            case BUFFER_FULL: return BUFFER_FULL_RESULT;
            default: return REJECTED_RESULT;
        }
    }

    /** @return why the event was or was not written; never {@code null} */
    public Status status() {
        return status;
    }

    /** @return {@code true} when the event was written onto the recording */
    public boolean accepted() {
        return status == Status.ACCEPTED;
    }

    /**
     * @return the {@link RecordingControlApi#currentTick()} value when the event was accepted (a server-wide clock,
     *         not a position in the replay; see {@link #replayTick()}), or empty when rejected or unknown
     */
    public OptionalLong tick() {
        return tick < 0L ? OptionalLong.empty() : OptionalLong.of(tick);
    }

    /**
     * @return the tick of {@link #replayId()} the event is stamped on, counted from that replay's first tick, or
     *         empty when rejected or unknown
     */
    public OptionalLong replayTick() {
        return replayTick < 0L ? OptionalLong.empty() : OptionalLong.of(replayTick);
    }

    /** @return the replay the event was written to, or empty when rejected or unknown */
    public Optional<String> replayId() {
        return Optional.ofNullable(replayId);
    }

    /** @return the recording's {@link RecordingSession#sessionId()} at that moment, or empty when unknown */
    public Optional<String> sessionId() {
        return Optional.ofNullable(sessionId);
    }

    @Override
    public String toString() {
        return "TimelineTagResult{status=" + status + ", tick=" + tick + ", replayTick=" + replayTick
                + ", replayId=" + replayId
                + ", sessionId=" + sessionId + '}';
    }
}

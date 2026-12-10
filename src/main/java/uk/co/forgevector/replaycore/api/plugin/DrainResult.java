/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.time.Duration;
import java.util.Objects;
import java.util.Optional;

/**
 * The outcome of {@link ReplayCoreApi#drain(Duration)}: whether everything recorded so far reached ReplayCore
 * before the server stops.
 *
 * <pre>{@code
 * api.drain(Duration.ofSeconds(30)).thenAccept(result -> {
 *     if (result.isDrained()) {
 *         getLogger().info("All replays uploaded; safe to stop.");
 *     } else {
 *         getLogger().warning(result.pendingArchives() + " replay(s) still on disk: "
 *                 + result.lastError().orElse("still uploading"));
 *     }
 * });
 * }</pre>
 *
 * <p>Anything still pending is kept on the server's disk and uploads on the next start that uses the same
 * folder. Immutable and thread-safe.
 *
 * @since API 1.5
 */
public final class DrainResult {

    /** How a drain ended. New constants may be added at the end in later versions. */
    public enum Status {
        /** Capture stopped, the current recording was closed and every archive reached ReplayCore. */
        DRAINED,
        /** The timeout passed first. {@link #pendingArchives()} says what is still on disk. */
        TIMED_OUT,
        /**
         * Everything already finished reached ReplayCore, but the current recording could not be closed early
         * (recording rotation is turned off). It is still saved and uploaded while the server stops.
         */
        INCOMPLETE,
        /** This recorder cannot drain (a recorder older than API 1.5, or cloud upload is not configured). */
        UNAVAILABLE
    }

    private final Status status;
    private final int pendingArchives;
    private final long pendingBytes;
    private final String lastError;
    private final Duration elapsed;

    private DrainResult(Status status, int pendingArchives, long pendingBytes, String lastError, Duration elapsed) {
        this.status = Objects.requireNonNull(status, "status");
        this.pendingArchives = Math.max(0, pendingArchives);
        this.pendingBytes = Math.max(0L, pendingBytes);
        this.lastError = lastError == null || lastError.trim().isEmpty() ? null : lastError.trim();
        this.elapsed = elapsed == null || elapsed.isNegative() ? Duration.ZERO : elapsed;
    }

    /**
     * Creates a result. Recorders build these; addons normally only read them.
     *
     * @param status          how the drain ended; must not be {@code null}
     * @param pendingArchives archives not yet confirmed by ReplayCore (negative values become 0)
     * @param pendingBytes    their total size on disk in bytes (negative values become 0)
     * @param lastError       the last upload problem, or {@code null} when there was none
     * @param elapsed         how long the drain took; {@code null} becomes zero
     * @return the result
     */
    public static DrainResult of(Status status, int pendingArchives, long pendingBytes, String lastError,
                                 Duration elapsed) {
        return new DrainResult(status, pendingArchives, pendingBytes, lastError, elapsed);
    }

    /**
     * The result an implementation without drain support returns.
     *
     * @return an {@link Status#UNAVAILABLE} result with nothing pending
     */
    public static DrainResult unavailable() {
        return new DrainResult(Status.UNAVAILABLE, 0, 0L, "drain is not supported by this recorder", Duration.ZERO);
    }

    /** @return how the drain ended; never {@code null} */
    public Status status() {
        return status;
    }

    /** @return {@code true} only for {@link Status#DRAINED} */
    public boolean isDrained() {
        return status == Status.DRAINED;
    }

    /** @return archives not yet confirmed by ReplayCore when the drain ended */
    public int pendingArchives() {
        return pendingArchives;
    }

    /** @return the size of those archives on disk, in bytes */
    public long pendingBytes() {
        return pendingBytes;
    }

    /** @return the last upload problem seen, or empty when there was none */
    public Optional<String> lastError() {
        return Optional.ofNullable(lastError);
    }

    /** @return how long the drain took; never {@code null} */
    public Duration elapsed() {
        return elapsed;
    }

    @Override
    public String toString() {
        return "DrainResult{" + status + ", pendingArchives=" + pendingArchives + ", pendingBytes=" + pendingBytes
                + (lastError == null ? "" : ", lastError=" + lastError) + ", elapsed=" + elapsed.toMillis() + "ms}";
    }
}

/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.time.Instant;
import java.util.Optional;

/**
 * A read-only handle to a recording the host recorder is currently capturing, or
 * has just finished capturing.
 *
 * <p>An addon receives these from {@link RecordingListener} callbacks and from
 * {@link RecordingService#currentSession()}. A session is a snapshot of immutable
 * facts about the recording; it is not a control handle and exposes no way to
 * start, stop, download or delete a recording. Live, mutable state (such as the
 * current tick) is read through {@link RecordingService}, not here.
 *
 * <p>Forward-looking contract: see the package documentation for status.
 */
public interface RecordingSession {

    /**
     * Returns the identifier that joins this recording to its replay in the REST API.
     *
     * <ul>
     *   <li>Until the recording first rotates into a second segment, this is the replay id of the single
     *       archive being written, which is the {@code id} that {@code GET /v1/api/replays} returns for it
     *       (that archive carries no {@code session_id}).</li>
     *   <li>From the first rotation on, this is the RFC-0006 {@code session_id} shared by every segment,
     *       which REST exposes as {@code session_id} on each segment's replay row. The value therefore
     *       changes once, at the first rotation; it never changes again for that recording.</li>
     * </ul>
     *
     * <p>It is not a REST lookup key: the REST API has no filter by session id.
     *
     * @return the session id or replay id as described above; never {@code null}
     */
    String sessionId();

    /**
     * Returns the replay id of the archive segment being written when this snapshot was taken. It is the
     * {@code id} that {@code GET /v1/api/replays/{id}} resolves, and that response carries the segment's
     * {@code session_id} and {@code segment_seq}. The id from {@link RecordingListener#onRecordingStarted}
     * is the first segment's, which is also the {@code id} of the entry the recording is listed under.
     *
     * <p>One recording can produce several replays: when the recorder rotates a long recording (or cuts at a
     * match boundary), each segment is its own replay with its own id, while {@link #sessionId()} stays the
     * same. To learn each final replay id as it is sealed, override
     * {@link RecordingListener#onReplayFinalised(RecordingSession)}:
     * <pre>{@code
     * public void onReplayFinalised(RecordingSession closed) {
     *     myDatabase.linkReplay(currentMatchId, closed.replayId());
     * }
     * }</pre>
     *
     * <p>The default returns {@link #sessionId()}, which is the same value for a recording that has not
     * rotated, so existing implementations stay source and binary compatible. The recorder overrides it
     * from in-process API version {@code 1.3}.
     *
     * @return the current segment's replay id; never {@code null}
     */
    default String replayId() {
        return sessionId();
    }

    /**
     * Returns the id of the server instance that owns the recording, as the
     * recorder registered it with the cloud.
     *
     * @return the server id; never {@code null}
     */
    String serverId();

    /**
     * Returns the integration or game mode the recording was started under (for
     * example a BedWars or Duels mode), when the host attributed one.
     *
     * @return the integration label, or an empty optional
     */
    Optional<String> integration();

    /**
     * Returns when the recording started.
     *
     * @return the start instant; never {@code null}
     */
    Instant startedAt();
}

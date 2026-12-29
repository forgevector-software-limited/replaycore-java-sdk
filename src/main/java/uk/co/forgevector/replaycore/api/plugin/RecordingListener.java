/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

/**
 * A callback an addon registers to observe recording lifecycle boundaries.
 *
 * <p>Register an implementation with
 * {@link ReplayCoreApi#registerListener(RecordingListener)} and remove it with
 * {@link ReplayCoreApi#unregisterListener(RecordingListener)}. The recorder
 * invokes start and stop callbacks on the recorder lifecycle thread. Asset
 * callbacks run on a finalisation worker. No callback establishes ownership of
 * a Bukkit world or entity. On Folia, use the scheduler that owns the target
 * region or entity before reading its live state; on Bukkit, schedule live
 * platform access on the server thread. Use the supplied immutable snapshots
 * for correlation. Callbacks must return quickly and must not block.
 *
 * <p>Keep the listener instance and unregister it when the addon disables.
 * Set an addon-owned active flag to false before unregistering so a callback
 * already present in a dispatch snapshot does not run addon work after unload.
 * Cancel addon-owned scheduled work as part of the same teardown.
 *
 * <p>Callbacks are observational. They report what the recorder did; they cannot
 * veto or alter the recording. All methods are {@code default} no-ops so an addon
 * overrides only the boundaries it cares about.
 *
 * <p>Forward-looking contract: see the package documentation for status.
 */
public interface RecordingListener {

    /**
     * Invoked just after capture starts: when the recorder enables and, from in-process API version
     * {@code 1.4}, again whenever capture resumes after a stop ({@code /replaycore forcestart}, the cloud
     * kill-switch being cleared, storage freed, or the plan's player limit lifted). Start and stop always
     * alternate, never firing twice in a row. A rotation into a new segment fires neither (see
     * {@link #onReplayFinalised(RecordingSession)}).
     *
     * @param session the session that started; never {@code null}
     */
    default void onRecordingStarted(RecordingSession session) {
    }

    /**
     * Invoked just after capture stops: from in-process API version {@code 1.4}, whenever capture stops on
     * this server ({@code /replaycore forcestop}, the cloud kill-switch, a full storage quota or the plan's
     * player limit), and when the recorder disables. A forcestop followed by a shutdown fires this once, not
     * twice. {@link RecordingControlApi#isRecording()} already reports {@code false} when this runs.
     *
     * <p>When the recorder disables, the
     * session's replay enters cloud finalisation; its metadata becomes available
     * through the REST API once {@link uk.co.forgevector.replaycore.api.model.ReplayMetadata#isReady()}
     * reports ready.
     *
     * @param session the session that ended; never {@code null}
     */
    default void onRecordingStopped(RecordingSession session) {
    }

    /**
     * Invoked when the recorder seals one replay (archive segment) and its id becomes final: when a long
     * recording rotates into its next segment, at a match-boundary cut, and for the last segment when the
     * recorder disables. {@code closed.replayId()} is the sealed replay's id, the {@code id} the REST API
     * returns for it; {@code closed.sessionId()} is the recording's session id, shared by every segment.
     *
     * <pre>{@code
     * api.registerListener(new RecordingListener() {
     *     public void onReplayFinalised(RecordingSession closed) {
     *         // Every replay the recording produced, in order, as each one is sealed.
     *         reports.attachReplay(openCaseId, closed.replayId());
     *     }
     * });
     * }</pre>
     *
     * <p>The replay then uploads and processes in the cloud; it is listed through the REST API once
     * {@link uk.co.forgevector.replaycore.api.model.ReplayMetadata#isReady()} reports ready. An emergency
     * stop does not seal the replay (capture resumes into the same one), so it fires
     * {@link #onRecordingStopped} but not this. Runs on the recorder lifecycle thread, like start and stop.
     *
     * <p>Default no-op so an existing {@link RecordingListener} implementation remains source and binary
     * compatible without overriding it. Recorders implementing in-process API version {@code 1.4} or later
     * call it.
     *
     * @param closed a snapshot of the recording taken as the replay was sealed; never {@code null}
     */
    default void onReplayFinalised(RecordingSession closed) {
    }

    /**
     * Invoked when a collection or asset opened through {@link ReplayCoreMatchApi} reaches
     * {@link ProcessingState#READY}. This is how a network integration observes the eventual outcome of a
     * {@link ReplayCoreMatchApi#endScope} call in-process, since the {@link java.util.concurrent.CompletionStage}
     * that call returned may already have completed with an in-progress state (or the process that issued
     * it may have restarted) by the time the true outcome is known.
     *
     * <p>Default no-op so an existing {@link RecordingListener} implementation remains source and binary
     * compatible without overriding it.
     *
     * @param result the operation result describing what became ready; never {@code null}
     */
    default void onAssetReady(ReplayOperationResult result) {
    }

    /**
     * Invoked when a collection or asset opened through {@link ReplayCoreMatchApi} reaches
     * {@link ProcessingState#FAILED}. See {@link #onAssetReady} for why this in-process callback exists
     * alongside the {@link java.util.concurrent.CompletionStage} returned by the originating call.
     *
     * <p>Default no-op so an existing {@link RecordingListener} implementation remains source and binary
     * compatible without overriding it.
     *
     * @param result the operation result describing what failed; never {@code null}
     */
    default void onAssetFailed(ReplayOperationResult result) {
    }

    /**
     * Invoked when a clip's watch link exists, whether a plugin made the clip through {@link ReplayCoreClipApi}
     * or a player used the clip command. The link opens at once; it says the replay is being prepared until the
     * recording has uploaded. No call arrives when the link could not be made; the server console says why.
     *
     * <pre>{@code
     * public void onClipReady(ClipReady clip) {
     *     Bukkit.getScheduler().runTask(plugin, () -> {
     *         Player player = Bukkit.getPlayer(clip.requester());
     *         if (player != null) player.sendMessage("Your clip: " + clip.watchUrl());
     *     });
     * }
     * }</pre>
     *
     * <p>Runs on the clip worker thread, never on the server thread.
     *
     * <p>Default no-op so an existing {@link RecordingListener} implementation remains source and binary
     * compatible without overriding it. Recorders implementing in-process API version {@code 1.8} or later
     * (ReplayCore 1.6.7) call it; an older recorder never does.
     *
     * @param clip the finished clip; never {@code null}
     * @since API 1.8
     */
    default void onClipReady(ClipReady clip) {
    }
}

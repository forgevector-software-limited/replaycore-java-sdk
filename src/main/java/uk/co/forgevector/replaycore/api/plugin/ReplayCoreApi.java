/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/**
 * The umbrella entry point an addon obtains from a running ReplayCore recorder.
 *
 * <p>Resolve it through {@link ReplayCoreProvider#get()} (or Bukkit's services manager) after the recorder
 * plugin has enabled, for example from your own plugin's enable step, ordered after ReplayCore. From here
 * an addon reaches the timeline, recording-state, clip, kill-replay and network-integration match surfaces,
 * and registers lifecycle listeners.
 *
 * <p>Each sub-API is handed back so capability negotiation is built in: the always-present surfaces return
 * directly, while the optional ones return an {@link Optional} that is empty when this recorder build or
 * server config does not offer that capability. An addon guards its features cleanly rather than catching
 * an exception or parsing a version string.
 *
 * <pre>{@code
 * ReplayCoreApi api = ReplayCoreProvider.get()
 *         .orElseThrow(() -> new IllegalStateException("ReplayCore not present"));
 *
 * api.registerListener(new RecordingListener() {
 *     public void onRecordingStarted(RecordingSession s) {
 *         getLogger().info("recording started: " + s.sessionId());
 *     }
 * });
 *
 * // Mark a moment on the live recording (the timeline surface is always present):
 * api.timeline().tagTimelineEvent(IntegrationBookmark.builder("MyGameMode", "objective")
 *         .message("Captured the flag")
 *         .build());
 *
 * // Save a clip, if the server has clips enabled:
 * api.clips().ifPresent(clips -> clips.saveClip(staffUuid, reportedUuid, Duration.ofSeconds(30)));
 * }</pre>
 *
 * <p>The API version string ({@link #apiVersion()}) lets an addon assert it is talking to a compatible
 * recorder before using newer capabilities.
 *
 * <p>Forward-looking contract: see the package documentation for status.
 */
public interface ReplayCoreApi {

    /**
     * Returns the version of this in-process contract the running recorder implements, as a
     * {@code major.minor} string (for example {@code "1.0"}). The major component changes only on an
     * incompatible change, and it tracks the contract, not the product release train (nor the SDK artifact
     * version). The minor rises when a method is added:
     * <ul>
     *   <li>{@code 1.3}: {@link RecordingSession#replayId()} and {@link ReplayCatalogApi#createWatchLink}.</li>
     *   <li>{@code 1.4}: recording state that matches capture ({@link RecordingControlApi#isRecording()} is
     *       {@code false} during a stop, and start/stop listeners fire on every transition),
     *       {@link RecordingListener#onReplayFinalised}, {@link ReplayCoreTimelineApi#tagTimelineEventWithResult},
     *       {@link ReplayCoreClipApi#saveEventClip}, {@link RecordingControlApi#setFakePlayer},
     *       {@link RecordingControlApi#excludeChatMessage} and {@link RecordingControlApi#setChatCaptured}.</li>
     *   <li>{@code 1.5}: {@link #drain(Duration)} for servers that stop after every game.</li>
     *   <li>{@code 1.6}: {@link #cameras()}.</li>
     *   <li>{@code 1.7}: the rest of {@link ReplayCoreCameraApi}: aim, overlays, notes, links and accounts.</li>
     *   <li>{@code 1.8}: {@link RecordingListener#onClipReady} and {@link ReplayCoreCameraApi#records}
     *       (ReplayCore 1.6.7).</li>
     * </ul>
     * <pre>{@code
     * String[] v = api.apiVersion().split("\\.");
     * int major = Integer.parseInt(v[0]), minor = Integer.parseInt(v[1]);
     * if (major == 1 && minor >= 4) {
     *     api.recordingControl().setFakePlayer(bot.getUniqueId(), true);
     * }
     * }</pre>
     *
     * @return the API version; never {@code null}
     */
    String apiVersion();

    /**
     * Returns the timeline-annotation surface for tagging custom events onto the live recording. Always
     * present while the recorder is enabled.
     *
     * @return the timeline API; never {@code null}
     */
    ReplayCoreTimelineApi timeline();

    /**
     * Returns the recording-state surface (whether recording is active, the current tick, and the active
     * session). Always present while the recorder is enabled.
     *
     * @return the recording-control API; never {@code null}
     */
    RecordingControlApi recordingControl();

    /**
     * Returns the on-demand clip surface, present only when this server has clips enabled and cloud upload
     * configured.
     *
     * @return the clip API, or an empty optional when clips are unavailable on this server
     */
    Optional<ReplayCoreClipApi> clips();

    /**
     * Returns the kill-replay surface for resolving a player's most recent death replay, present only when
     * the death-cam feature is enabled.
     *
     * @return the kill-replay API, or an empty optional when the feature is disabled
     */
    Optional<KillReplayApi> killReplay();

    /**
     * Returns the network-integration match surface for opening, updating and ending logical match scopes
     * over the shared recording, present only when this server has network-integration scopes enabled and
     * cloud upload configured.
     *
     * <p>This is a {@code default} method rather than an abstract one on purpose. This interface is a
     * published contract that addons and their test doubles already implement, so declaring a new
     * abstract method here would break every existing implementor at compile time and at link time.
     * Defaulting to an empty optional keeps that compatibility and reads correctly besides: a recorder
     * that predates this surface genuinely does not offer it, which is exactly what an empty optional
     * already means for the other negotiated capabilities.
     *
     * @return the match API, or an empty optional when network-integration scopes are unavailable on this
     *         server
     */
    default Optional<ReplayCoreMatchApi> matches() {
        return Optional.empty();
    }

    /**
     * Returns the generic external player-shaped subject surface when configured.
     *
     * <p>This is a default capability method so existing addons and test doubles retain binary
     * compatibility. External subjects are caller-registered and authoritative; they are never discovered
     * from online Bukkit/NMS players and are not generic non-player entities.
     *
     * <p>The contract is present for integration development, but the modern and legacy recorder lanes do
     * not attach it in this release. Production recorders therefore return an empty optional until the full
     * archive and cloud-correlation path has been enabled and verified.
     *
     * @return the external-subject API, or an empty optional when it is not production-attached
     */
    default Optional<ReplayCoreExternalSubjectApi> externalSubjects() {
        return Optional.empty();
    }

    /**
     * Returns the security camera surface. Always present: a recorder or cloud without cameras hands out one whose
     * {@link ReplayCoreCameraApi#isAvailable()} is {@code false} and which refuses every request.
     *
     * <p>A {@code default} method so existing implementations keep compiling. A server whose ReplayCore Loader is
     * older than this method does not have it at all, and calling it there throws {@link NoSuchMethodError}: compare
     * {@link #apiVersion()} with {@code 1.6} first and ask the owner to update the Loader.
     *
     * <pre>{@code
     * String[] version = api.apiVersion().split("\\.");
     * if (Integer.parseInt(version[0]) == 1 && Integer.parseInt(version[1]) < 6) {
     *     getLogger().warning("Cameras are not available: update the ReplayCore Loader and plugin.");
     *     return;
     * }
     * }</pre>
     *
     * @return the camera API; never {@code null}
     * @since API 1.6
     */
    default ReplayCoreCameraApi cameras() {
        return ReplayCoreCameraApi.unavailable();
    }

    /**
     * Prepares this server to stop without losing a replay: stops capture, closes the current recording and
     * waits until everything recorded so far has uploaded, or until {@code timeout} passes. It is meant for
     * servers that start fresh for every game (CloudNet, Agones or Kubernetes, Pterodactyl) and is the same
     * action as the {@code /replaycore drain [seconds]} command.
     *
     * <p>Capture stays stopped afterwards, because the server is expected to stop next. Run
     * {@code /replaycore forcestart} to record again on a server that keeps running. Calling it while a drain is
     * already running returns that drain. The returned stage completes on a ReplayCore thread, never the main
     * thread, so do not touch the Bukkit API inside its callbacks without scheduling back.
     *
     * <pre>{@code
     * api.drain(Duration.ofSeconds(30)).thenAccept(result -> {
     *     if (result.isDrained()) Bukkit.getScheduler().runTask(plugin, Bukkit::shutdown);
     * });
     * }</pre>
     *
     * <p>This is a {@code default} method so existing implementations keep compiling: a recorder older than API
     * 1.5 returns a completed stage with {@link DrainResult.Status#UNAVAILABLE}.
     *
     * @param timeout how long to wait for uploads; must not be {@code null} or negative
     * @return a stage that completes with the result; never {@code null}
     * @since API 1.5
     */
    default CompletionStage<DrainResult> drain(Duration timeout) {
        return CompletableFuture.completedFuture(DrainResult.unavailable());
    }

    /**
     * Registers a lifecycle listener. Registering the same instance twice has no additional effect.
     *
     * @param listener the listener to add; must not be {@code null}
     */
    void registerListener(RecordingListener listener);

    /**
     * Removes a previously registered lifecycle listener. Removing a listener that was never registered is
     * a no-op.
     *
     * @param listener the listener to remove; must not be {@code null}
     */
    void unregisterListener(RecordingListener listener);
}

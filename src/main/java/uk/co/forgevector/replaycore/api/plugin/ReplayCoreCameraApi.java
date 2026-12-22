/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.Collection;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/**
 * Security cameras: fixed viewpoints whose view can be watched live on the web and saved as clips.
 *
 * <p>Every method returns at once and never calls Bukkit. Stages complete on a ReplayCore thread. Resolve it
 * with {@link ReplayCoreApi#cameras()}.
 *
 * <p>The recorder and the cloud remember cameras across restarts. Put them again when your plugin enables:
 * an unchanged camera costs nothing.
 *
 * <pre>{@code
 * ReplayCoreCameraApi cameras = api.cameras();
 * cameras.put(gate).thenAccept(result -> {
 *     if (result.processingState() == ProcessingState.FAILED) {
 *         getLogger().warning("Camera not ready: " + result.failureCode().orElse("unknown"));
 *     }
 * });
 * cameras.trigger(gate.id(), CameraTrigger.builder("Gate opened").build())
 *         .thenAccept(event -> event.url().ifPresent(url -> discord.post(url)));
 * }</pre>
 *
 * @since API 1.6
 */
public interface ReplayCoreCameraApi {

    /** @return whether this recorder and its cloud offer cameras now; it can change while the server runs */
    boolean isAvailable();

    /**
     * Creates the camera, or changes the one with the same id. The camera is remembered whatever the result, and
     * one refused for the plan's limit or an unreachable cloud is sent again later.
     *
     * @param camera the camera
     * @return a result whose collection id is the camera id; {@link ProcessingState#READY} when the cloud holds
     *         it, else {@link ProcessingState#FAILED} with a {@link CameraStatus} name as failure code
     */
    CompletionStage<ReplayOperationResult> put(Camera camera);

    /** Removes a camera and its links. @return the result, as for {@link #put} */
    CompletionStage<ReplayOperationResult> remove(UUID cameraId);

    /** @return the cameras this server holds, from memory; a copy */
    Collection<Camera> list();

    /**
     * @return whether the camera is active or paused, from memory; {@link CameraState#PENDING} until the cloud
     *         has answered, and for an unknown id
     */
    default CameraState state(UUID cameraId) {
        return CameraState.PENDING;
    }

    /**
     * Keeps a moment on one camera. The link is returned at once: it plays live while the moment happens and
     * becomes the clip by itself. Triggers on one camera within 10 seconds join the running event, and a camera
     * starts at most one new event every 5 seconds.
     */
    CompletionStage<CameraEvent> trigger(UUID cameraId, CameraTrigger trigger);

    /** Makes a new link to watch one camera. */
    CompletionStage<CameraLink> link(UUID cameraId, CameraLinkOptions options);

    /** Stops every link of the camera working. */
    CompletionStage<ReplayOperationResult> revokeLinks(UUID cameraId);

    /**
     * The Dashboard address of the running replay, for staff. It opens only for a signed-in member who may watch
     * replays, carries no token and shows the whole server. Off by default in the workspace settings.
     */
    CompletionStage<CameraLink> liveReplayLink();

    /** Adds a listener. Adding the same one twice has no effect. */
    void addListener(CameraListener listener);

    /** Removes a listener. */
    void removeListener(CameraListener listener);

    /** @return the implementation a recorder without cameras hands out: it refuses everything */
    static ReplayCoreCameraApi unavailable() {
        return new ReplayCoreCameraApi() {
            private CompletionStage<ReplayOperationResult> refused(String operation, UUID id) {
                return CompletableFuture.completedFuture(
                        ReplayOperationResult.builder(operation + ":" + id, id.toString())
                                .processingState(ProcessingState.FAILED)
                                .failureCode(CameraStatus.UNAVAILABLE.name())
                                .build());
            }

            @Override public boolean isAvailable() { return false; }

            @Override public CompletionStage<ReplayOperationResult> put(Camera camera) {
                return refused("camera-put", camera.id());
            }

            @Override public CompletionStage<ReplayOperationResult> remove(UUID cameraId) {
                return refused("camera-remove", cameraId);
            }

            @Override public Collection<Camera> list() { return Collections.<Camera>emptyList(); }

            @Override public CompletionStage<CameraEvent> trigger(UUID cameraId, CameraTrigger trigger) {
                return CompletableFuture.completedFuture(
                        new CameraEvent(CameraStatus.UNAVAILABLE, cameraId, null, null, false));
            }

            @Override public CompletionStage<CameraLink> link(UUID cameraId, CameraLinkOptions options) {
                return CompletableFuture.completedFuture(new CameraLink(CameraStatus.UNAVAILABLE, null, null, options));
            }

            @Override public CompletionStage<ReplayOperationResult> revokeLinks(UUID cameraId) {
                return refused("camera-revoke", cameraId);
            }

            @Override public CompletionStage<CameraLink> liveReplayLink() {
                return CompletableFuture.completedFuture(new CameraLink(CameraStatus.UNAVAILABLE, null, null, null));
            }

            @Override public void addListener(CameraListener listener) { }

            @Override public void removeListener(CameraListener listener) { }
        };
    }
}

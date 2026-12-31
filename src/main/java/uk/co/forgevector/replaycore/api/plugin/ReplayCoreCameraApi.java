/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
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
 * an unchanged camera costs nothing. For more than a few, use {@link #putAll}.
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

    /**
     * Puts many cameras at once, such as every camera when your plugin enables or reloads, an import or a
     * template. The collection is copied before this returns and everything else happens on a ReplayCore thread,
     * so this is the call to use from the server thread. The cameras are in {@link #list()} once ReplayCore has
     * taken them, which may be just after this returns. A later {@link #put} or {@link #remove} for one of
     * these cameras wins.
     *
     * <pre>{@code
     * cameras.putAll(store.cameras()).thenAccept(results -> {
     *     long failed = results.stream()
     *             .filter(result -> result.processingState() == ProcessingState.FAILED)
     *             .count();
     *     if (failed > 0) getLogger().warning(failed + " cameras are not ready.");
     * });
     * }</pre>
     *
     * @param cameras the cameras, none null
     * @return one result for each camera, in the order given, each as for {@link #put}
     */
    default CompletionStage<List<ReplayOperationResult>> putAll(Collection<Camera> cameras) {
        List<CompletableFuture<ReplayOperationResult>> each = new ArrayList<CompletableFuture<ReplayOperationResult>>();
        for (Camera camera : cameras) each.add(put(camera).toCompletableFuture());
        return CompletableFuture.allOf(each.toArray(new CompletableFuture<?>[0])).thenApply(done -> {
            List<ReplayOperationResult> results = new ArrayList<ReplayOperationResult>(each.size());
            for (CompletableFuture<ReplayOperationResult> result : each) results.add(result.join());
            return results;
        });
    }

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
     * Why one camera is or is not active, from memory; it never asks the cloud. {@link CameraStatus#OK} when it is
     * active; {@link CameraStatus#CAMERA_LIMIT}, {@link CameraStatus#CAMERA_PAUSED} or
     * {@link CameraStatus#CAMERA_INVALID} when the cloud refused or paused it; {@link CameraStatus#OFFLINE} while
     * the cloud has not answered for it yet; {@link CameraStatus#CAMERA_UNKNOWN} for an id this server does not
     * have; {@link CameraStatus#UNAVAILABLE} where cameras are switched off or the recorder does not say.
     */
    default CameraStatus status(UUID cameraId) {
        return CameraStatus.UNAVAILABLE;
    }

    /**
     * The most cameras the plan allows, from memory; it never asks the cloud. Empty when the plan has no limit, and
     * also until the cloud has said. The two are told apart this way: once {@link #isAvailable()} is true and a
     * {@link #put} has completed with anything but {@link CameraStatus#OFFLINE} or
     * {@link CameraStatus#UNAVAILABLE}, the cloud has said, so empty then means no limit.
     */
    default OptionalInt cameraLimit() {
        return OptionalInt.empty();
    }

    /**
     * Keeps a moment on one camera. The link is returned at once: it plays live while the moment happens and
     * becomes the clip by itself. Triggers on one camera within 10 seconds join the running event, and a camera
     * starts at most one new event every 5 seconds.
     */
    CompletionStage<CameraEvent> trigger(UUID cameraId, CameraTrigger trigger);

    /**
     * Says where a camera that can pan now looks, so that viewers, past footage and clips turn with it. Call it while
     * a viewer steers it or it follows someone, not for its patrol, which viewers work out themselves. Call it when
     * the aim changes; it is cheap, safe from any thread, and sends at most four changes a second.
     *
     * @since API 1.7
     */
    default void aim(UUID cameraId, float yaw, float pitch) {
    }

    /**
     * Says that nobody steers the camera and it follows nobody any more, so viewers go back to its patrol, or to its
     * yaw and pitch without one.
     *
     * @since API 1.7
     */
    default void aimEnded(UUID cameraId) {
    }

    /**
     * Says what state a camera is in, so that its picture shows it: health 0 to 100 (0 is broken), jam 0 to 100,
     * and whether it is hacked. Call it on a change; it is cheap and safe from any thread.
     *
     * @since API 1.7
     */
    default void condition(UUID cameraId, int health, int jam, boolean hacked) {
    }

    /**
     * Draws something over the camera's picture, or changes what is drawn under this key, 1 to 32 of
     * {@code A-Z a-z 0-9 _ -}. At most eight keys a camera; a ninth is dropped. Call it on a change; it is safe from
     * any thread.
     *
     * @since API 1.7
     */
    default void overlay(UUID cameraId, String key, CameraOverlay overlay) {
    }

    /** Takes an overlay away. @since API 1.7 */
    default void clearOverlay(UUID cameraId, String key) {
    }

    /** Writes a line on the camera's timeline, or switches its picture off and on. @since API 1.7 */
    default void note(UUID cameraId, CameraNote note) {
    }

    /**
     * Gives cameras that hear local chat a line the recording does not hold, such as a {@code /me}. It leaves the
     * server only while such a camera is within its radius of the speaker. Do not report vanished players.
     *
     * @since API 1.7
     */
    default void caption(UUID speaker, String text) {
    }

    /**
     * Hides a player's name and skin in every camera picture from now until unmasked, such as while they wear a mask.
     * Say it on a change, and again when your plugin enables. Admins still see the player in the normal replay.
     *
     * @since API 1.7
     */
    default void mask(UUID player, boolean masked) {
    }

    /**
     * As {@link #mask(UUID, boolean)}, with the name to take out of chat, name tags, captions and event labels.
     *
     * @since API 1.7
     */
    default void mask(UUID player, boolean masked, String name) {
        mask(player, masked);
    }

    /**
     * Ends a camera's picture: viewers see how it ended until {@link #resume}, live, in footage and in clips.
     * Say it again after a restart of the server.
     *
     * @since API 1.7
     */
    default void end(UUID cameraId, CameraEnd end) {
    }

    /** Gives an ended camera its picture back. @since API 1.7 */
    default void resume(UUID cameraId) {
    }

    /**
     * How many have the camera's picture open, from what the cloud last said; 0 when unknown. Staff are counted
     * only with {@code includingStaff}; never show that number to other players.
     *
     * @since API 1.7
     */
    default int viewers(UUID cameraId, boolean includingStaff) {
        return 0;
    }

    /**
     * Makes a link to a wall of cameras that fills itself. Refused unless {@link CameraAccount#wallFills}.
     * {@link #revokeLink} ends it.
     *
     * @since API 1.7
     */
    default CompletionStage<CameraLink> wallLink(CameraWall wall) {
        return CompletableFuture.completedFuture(new CameraLink(CameraStatus.UNAVAILABLE, null, null, null));
    }

    /**
     * Sends a text of 1 to 120 characters to the phones that have this camera's alerts, at most one a minute
     * together with its event alerts.
     *
     * @since API 1.7
     */
    default CompletionStage<ReplayOperationResult> phone(UUID cameraId, String text) {
        return CompletableFuture.completedFuture(ReplayOperationResult.builder("camera-phone:" + cameraId,
                        cameraId.toString())
                .processingState(ProcessingState.FAILED).failureCode(CameraStatus.UNAVAILABLE.name()).build());
    }

    /** @return the plan as the cloud last said it, from memory. @since API 1.7 */
    default CameraAccount account() {
        return new CameraAccount(false, null, 0, false, null, false);
    }

    /** Ends one link, by {@link CameraLink#id()}. @since API 1.7 */
    default CompletionStage<ReplayOperationResult> revokeLink(UUID linkId) {
        return CompletableFuture.completedFuture(ReplayOperationResult.builder("camera-revoke:" + linkId,
                        linkId.toString())
                .processingState(ProcessingState.FAILED).failureCode(CameraStatus.UNAVAILABLE.name()).build());
    }

    /**
     * The models, textures and pictures uploaded to the workspace. Empty when they could not be listed, which is not
     * the same as a workspace with none.
     *
     * @since API 1.7
     */
    default CompletionStage<Optional<List<CameraAsset>>> listAssets() {
        return CompletableFuture.completedFuture(Optional.<List<CameraAsset>>empty());
    }

    /**
     * One upload's bytes, checked against its size and digest and kept on disk for next time. Empty when it cannot
     * be had.
     *
     * @since API 1.7
     */
    default CompletionStage<Optional<byte[]>> asset(UUID assetId) {
        return CompletableFuture.completedFuture(Optional.<byte[]>empty());
    }

    /**
     * Whether ReplayCore records this world. A camera in a world it does not record has no live picture, footage or
     * clips, so say so before a player places one there. False only for a world the server owner left out with
     * {@code recording.excluded-worlds}, and true for any other name, null included. It answers from memory, on any
     * thread, and the answer for a name stays the same until the server restarts.
     *
     * <p>ReplayCore supplies this interface at runtime, so check that {@link ReplayCoreApi#apiVersion()} is at
     * least {@code 1.8} (ReplayCore 1.6.7) before calling: an older recorder does not have the method and the call
     * throws {@link NoSuchMethodError}.
     *
     * <pre>{@code
     * String[] version = replayCore.apiVersion().split("\\.");
     * boolean knows = Integer.parseInt(version[0]) == 1 && Integer.parseInt(version[1]) >= 8;
     * if (knows && !cameras.records(player.getWorld().getName())) {
     *     player.sendMessage("ReplayCore does not record this world, so a camera here would see nothing.");
     * }
     * }</pre>
     *
     * @param world the name of the world
     * @return false when the world is left out of the recording
     * @since API 1.8
     */
    default boolean records(String world) {
        return true;
    }

    /** Makes a new link to watch one camera. */
    CompletionStage<CameraLink> link(UUID cameraId, CameraLinkOptions options);

    /** Stops every link of the camera working. */
    CompletionStage<ReplayOperationResult> revokeLinks(UUID cameraId);

    /**
     * The Dashboard address of the running replay, for staff. It opens only for a signed-in member who may watch
     * replays, carries no token and shows the whole server. Off by default in the workspace settings.
     */
    CompletionStage<CameraLink> liveReplayLink();

    /**
     * Adds a listener. Adding the same one twice has no effect. A new listener is told {@code watched}, on a
     * ReplayCore thread, for each camera that is already watched (from ReplayCore 1.6.7).
     */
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

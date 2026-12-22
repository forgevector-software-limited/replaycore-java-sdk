/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.UUID;

/**
 * Told when a camera is watched or changes state, and when an event's clip is ready. Called on a ReplayCore thread, never the
 * main thread: schedule back before touching the Bukkit API.
 *
 * @since API 1.6
 */
public interface CameraListener {

    /** Someone started watching the camera. */
    default void watched(UUID cameraId) {
    }

    /** Nobody watches the camera any more. */
    default void unwatched(UUID cameraId) {
    }

    /** The camera became active, paused or refused, for example after a change of plan. */
    default void stateChanged(UUID cameraId, CameraState state) {
    }

    /** The event's clip is now permanent. The link is the one the trigger returned. */
    default void eventReady(CameraEvent event) {
    }
}

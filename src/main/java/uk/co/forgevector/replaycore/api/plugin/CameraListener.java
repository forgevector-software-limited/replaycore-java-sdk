/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.UUID;

/**
 * Told when a camera is watched and when an event's clip is ready. Called on a ReplayCore thread, never the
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

    /** The event's clip is now permanent. The link is the one the trigger returned. */
    default void eventReady(CameraEvent event) {
    }
}

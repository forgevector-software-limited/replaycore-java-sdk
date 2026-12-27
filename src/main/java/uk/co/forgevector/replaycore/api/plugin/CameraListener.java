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

    /**
     * A viewer asks to turn the camera. Check it against what the camera may do, turn it, and report where it now
     * looks with {@link ReplayCoreCameraApi#aim}. At most four a second for one camera; only the newest is passed on.
     * Angles are absolute, as {@link Camera#yaw()} and {@link Camera#pitch()} count them.
     *
     * @since API 1.7
     */
    default void aimRequested(UUID cameraId, float yaw, float pitch) {
    }

    /**
     * A viewer of a link made with actions asks for the alarm, a pulse or to speak. {@code text} is plain, at most
     * 120 characters, and empty but for the intercom. Check the camera's own settings and pass the server's chat
     * event before showing it.
     *
     * @since API 1.7
     */
    default void actionRequested(UUID cameraId, CameraAction action, String text, String viewer) {
    }

    /** What {@link ReplayCoreCameraApi#account} says changed. @since API 1.7 */
    default void accountChanged() {
    }

    /** The event's clip is now permanent. The link is the one the trigger returned. */
    default void eventReady(CameraEvent event) {
    }

    /**
     * A viewer moved the sticks or pressed a button of a camera with {@link Camera#raw}.
     *
     * @since API 1.7
     */
    default void inputReceived(UUID camera, CameraInput input) {
    }
}

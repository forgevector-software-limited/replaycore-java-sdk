/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

/**
 * How a camera request ended. Every refusal has its own value, so an addon can say what to do about it.
 *
 * <p>{@link ReplayOperationResult#failureCode()} of {@link ReplayCoreCameraApi#put} and
 * {@link ReplayCoreCameraApi#remove} holds the name of one of these.
 *
 * @since API 1.6
 */
public enum CameraStatus {

    /** The request was accepted. */
    OK,
    /** The plan's camera limit is reached. The camera stays placed and works once there is room. */
    CAMERA_LIMIT,
    /** The cloud did not accept a value of the camera. */
    CAMERA_INVALID,
    /** The camera is off since a change of plan. It stays placed and comes back with an upgrade. */
    CAMERA_PAUSED,
    /** The camera is off: it starts no event until it is on again. @since API 1.7 */
    CAMERA_OFF,
    /**
     * The camera has a delay the cloud cannot keep yet, so it is not shown live to anybody who would have to wait.
     * @since API 1.7
     */
    DELAY_UNAVAILABLE,
    /** No camera has this id. */
    CAMERA_UNKNOWN,
    /** The camera started an event less than five seconds ago. */
    CAMERA_COOLDOWN,
    /** Storage is full: live viewing carries on, but no new clip is saved. */
    STORAGE_FULL,
    /** The workspace switched live links to the whole server off. */
    LINK_DISABLED,
    /** Too many links at once. Try again in a few seconds. @since API 1.7 */
    BUSY,
    /** The server is not recording at the moment. */
    NOT_RECORDING,
    /** The cloud could not be reached. Cameras are remembered and sent later. */
    OFFLINE,
    /** This server has no cameras: an older cloud, an older recorder, or cameras are switched off. */
    UNAVAILABLE,
    /** The request failed for another reason. */
    FAILED;

    /** @return whether asking again later may succeed without any change */
    public boolean retryable() {
        return this == CAMERA_COOLDOWN || this == BUSY || this == NOT_RECORDING || this == OFFLINE;
    }
}

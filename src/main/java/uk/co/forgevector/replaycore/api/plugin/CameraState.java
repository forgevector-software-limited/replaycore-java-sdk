/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

/**
 * Where a camera stands with the plan.
 *
 * @since API 1.6
 */
public enum CameraState {
    /** Not yet answered by the cloud. */
    PENDING,
    /** The camera works. */
    ACTIVE,
    /** Off since the plan changed to a smaller one. Nothing is deleted; it comes back with an upgrade. */
    PAUSED,
    /** The cloud did not take the camera: over the plan's number, or an invalid value. */
    REFUSED
}

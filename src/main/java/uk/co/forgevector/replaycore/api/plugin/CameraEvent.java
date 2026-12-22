/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * An event on one camera. Its link plays live while the moment happens and becomes the clip by itself.
 *
 * <p>Immutable and thread-safe.
 *
 * @since API 1.6
 */
public final class CameraEvent {

    private final CameraStatus status;
    private final UUID cameraId;
    private final String eventId;
    private final String url;
    private final boolean joined;

    /**
     * @param status   how the trigger ended
     * @param cameraId the camera
     * @param eventId  the event, or {@code null} when refused
     * @param url      the link to the event, or {@code null} when refused
     * @param joined   whether the trigger joined an event already running
     */
    public CameraEvent(CameraStatus status, UUID cameraId, String eventId, String url, boolean joined) {
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.cameraId = Objects.requireNonNull(cameraId, "cameraId must not be null");
        this.eventId = eventId;
        this.url = url;
        this.joined = joined;
    }

    /** @return how the trigger ended; {@link CameraStatus#OK} when there is an event */
    public CameraStatus status() { return status; }
    /** @return the camera */
    public UUID cameraId() { return cameraId; }
    /** @return the event id; empty when refused */
    public Optional<String> eventId() { return Optional.ofNullable(eventId); }
    /** @return the link; empty when refused */
    public Optional<String> url() { return Optional.ofNullable(url); }
    /** @return whether the trigger joined an event that was already running */
    public boolean joined() { return joined; }
}

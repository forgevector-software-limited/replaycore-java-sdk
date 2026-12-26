/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * A link to watch a camera, or the address of the running replay in the Dashboard.
 *
 * <p>A camera link is a secret: anyone who has it can watch until it expires or is revoked. The address of the
 * running replay is not: it opens only for a signed-in member of the workspace and never expires.
 *
 * @since API 1.6
 */
public final class CameraLink {

    private final CameraStatus status;
    private final String url;
    private final Instant expiresAt;
    private final CameraLinkOptions options;
    private final UUID id;

    /**
     * @param status    how the request ended
     * @param url       the link, or {@code null} when refused
     * @param expiresAt when it stops working, or {@code null} when it does not expire or was refused
     * @param options   what a camera link allows, or {@code null} for the running replay or a wall
     */
    public CameraLink(CameraStatus status, String url, Instant expiresAt, CameraLinkOptions options) {
        this(status, url, expiresAt, options, null);
    }

    /** As the other constructor, with the id that ends this one link. @since API 1.7 */
    public CameraLink(CameraStatus status, String url, Instant expiresAt, CameraLinkOptions options, UUID id) {
        this.id = id;
        this.status = Objects.requireNonNull(status, "status must not be null");
        this.url = url;
        this.expiresAt = expiresAt;
        this.options = options;
    }

    /** @return how the request ended; {@link CameraStatus#OK} when there is a link */
    public CameraStatus status() { return status; }
    /** @return the id for {@link ReplayCoreCameraApi#revokeLink}, when the cloud gave one. @since API 1.7 */
    public Optional<UUID> id() { return Optional.ofNullable(id); }
    /** @return the link; empty when refused */
    public Optional<String> url() { return Optional.ofNullable(url); }
    /** @return when the link stops working, when it does */
    public Optional<Instant> expiresAt() { return Optional.ofNullable(expiresAt); }
    /** @return what the camera link was asked to allow; empty for the running replay */
    public Optional<CameraLinkOptions> options() { return Optional.ofNullable(options); }
}

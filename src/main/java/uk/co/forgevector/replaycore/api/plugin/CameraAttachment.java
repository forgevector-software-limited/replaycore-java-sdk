/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.UUID;

/**
 * What a camera is worn by or mounted on: a player (bodycam) or an entity (dashcam). The view follows the wearer in
 * the footage, on live and past pictures alike. A player's camera starts at their eyes, and its yaw and pitch count
 * from their look; an entity's starts at its position, and its yaw counts from the entity's yaw. There is no
 * picture while the wearer is not in the recording: absent, hidden, vanished or exempt from being recorded. A plugin
 * that takes its camera off when the wearer quits should do the same when they vanish.
 *
 * <pre>{@code
 * Camera bodycam = Camera.builder(id, "Officer 7", world)
 *         .attach(CameraAttachment.player(officer.getUniqueId()).offset(0.2, 0, 1.5))
 *         .build();
 * }</pre>
 *
 * <p>Recordings know entities by {@code Entity#getEntityId()}; put the camera again when a respawn changes it.
 *
 * @since API 1.7
 */
public final class CameraAttachment {

    private final UUID player;
    private final int entity;
    private final double forward, up, right;

    private CameraAttachment(UUID player, int entity, double forward, double up, double right) {
        this.player = player;
        this.entity = entity;
        this.forward = forward;
        this.up = up;
        this.right = right;
    }

    /** @return worn by this player, at their eyes */
    public static CameraAttachment player(UUID player) {
        return new CameraAttachment(Objects.requireNonNull(player, "player must not be null"), 0, 0, 0, 0);
    }

    /** @return mounted on the entity with this {@code getEntityId()} */
    public static CameraAttachment entity(int entityId) {
        return new CameraAttachment(null, entityId, 0, 0, 0);
    }

    /**
     * @return this attachment moved by blocks, each at most 16, turned with the wearer's yaw only, so that looking
     *         down does not swing the camera under them
     */
    public CameraAttachment offset(double forward, double up, double right) {
        if (!(Math.abs(forward) <= 16 && Math.abs(up) <= 16 && Math.abs(right) <= 16)) {
            throw new IllegalArgumentException("offset must be within 16 blocks");
        }
        return new CameraAttachment(player, entity, forward, up, right);
    }

    /** @return the wearer, for a bodycam */
    public Optional<UUID> player() { return Optional.ofNullable(player); }
    /** @return the entity id, for a camera mounted on an entity */
    public OptionalInt entityId() { return player == null ? OptionalInt.of(entity) : OptionalInt.empty(); }
    public double forward() { return forward; }
    public double up() { return up; }
    public double right() { return right; }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof CameraAttachment)) return false;
        CameraAttachment that = (CameraAttachment) other;
        return Objects.equals(player, that.player) && entity == that.entity && Double.compare(forward, that.forward) == 0
                && Double.compare(up, that.up) == 0 && Double.compare(right, that.right) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(player, entity, forward, up, right);
    }
}

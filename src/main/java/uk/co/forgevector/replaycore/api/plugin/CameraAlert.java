/*
 * Copyright (c) ForgeVector Software Limited
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.Objects;
import java.util.UUID;

/** A player who may have a camera's alerts on their phone. Immutable. @since API 1.7 */
public final class CameraAlert {
    private final UUID player;
    private final boolean undelayed, staff;

    CameraAlert(UUID player, boolean undelayed, boolean staff) {
        this.player = Objects.requireNonNull(player, "player must not be null");
        this.undelayed = undelayed;
        this.staff = staff;
    }

    /** @return the player */
    public UUID player() { return player; }
    /** @return whether the player hears at once, whatever the camera's delay */
    public boolean undelayed() { return undelayed; }
    /** @return whether the player is staff, who see what really happened during a loop */
    public boolean staff() { return staff; }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof CameraAlert)) return false;
        CameraAlert that = (CameraAlert) other;
        return player.equals(that.player) && undelayed == that.undelayed && staff == that.staff;
    }

    @Override
    public int hashCode() {
        return Objects.hash(player, undelayed, staff);
    }
}

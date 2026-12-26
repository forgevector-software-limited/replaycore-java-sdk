/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.Objects;

/**
 * A box of whole blocks a camera does not show, both ends included.
 *
 * @since API 1.7
 */
public final class CameraArea {

    private final int minX, minY, minZ, maxX, maxY, maxZ;

    private CameraArea(int x1, int y1, int z1, int x2, int y2, int z2) {
        this.minX = Math.min(x1, x2);
        this.minY = Math.min(y1, y2);
        this.minZ = Math.min(z1, z2);
        this.maxX = Math.max(x1, x2);
        this.maxY = Math.max(y1, y2);
        this.maxZ = Math.max(z1, z2);
    }

    /** @return the box between two corner blocks, in either order */
    public static CameraArea of(int x1, int y1, int z1, int x2, int y2, int z2) {
        return new CameraArea(x1, y1, z1, x2, y2, z2);
    }

    public int minX() { return minX; }
    public int minY() { return minY; }
    public int minZ() { return minZ; }
    public int maxX() { return maxX; }
    public int maxY() { return maxY; }
    public int maxZ() { return maxZ; }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof CameraArea)) return false;
        CameraArea that = (CameraArea) other;
        return minX == that.minX && minY == that.minY && minZ == that.minZ
                && maxX == that.maxX && maxY == that.maxY && maxZ == that.maxZ;
    }

    @Override
    public int hashCode() {
        return Objects.hash(minX, minY, minZ, maxX, maxY, maxZ);
    }
}

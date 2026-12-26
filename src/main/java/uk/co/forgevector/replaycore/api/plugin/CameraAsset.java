/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.Objects;
import java.util.UUID;

/**
 * One file uploaded to the workspace for cameras to use.
 *
 * @since API 1.7
 */
public final class CameraAsset {

    private final UUID id;
    private final String kind, name, sha256;
    private final int size;

    public CameraAsset(UUID id, String kind, String name, int size, String sha256) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.kind = Objects.requireNonNull(kind, "kind must not be null");
        this.name = Objects.requireNonNull(name, "name must not be null");
        this.size = size;
        this.sha256 = Objects.requireNonNull(sha256, "sha256 must not be null");
    }

    /** @return the id of exactly these bytes: a replaced file has a new one */
    public UUID id() { return id; }
    /** @return {@code model}, {@code texture} or {@code picture} */
    public String kind() { return kind; }
    /** @return 1 to 48 of {@code a-z 0-9 _ -}; a model and its texture share it */
    public String name() { return name; }
    /** @return the size in bytes, at most 1 MiB */
    public int size() { return size; }
    /** @return the digest in lower case hexadecimal */
    public String sha256() { return sha256; }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof CameraAsset)) return false;
        CameraAsset that = (CameraAsset) other;
        return size == that.size && id.equals(that.id) && kind.equals(that.kind) && name.equals(that.name)
                && sha256.equals(that.sha256);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, kind, name, size, sha256);
    }
}

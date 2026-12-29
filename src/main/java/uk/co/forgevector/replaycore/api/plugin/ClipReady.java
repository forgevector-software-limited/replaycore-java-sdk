/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.net.URI;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * A finished clip and the link that opens it. See {@link RecordingListener#onClipReady(ClipReady)}.
 *
 * @since API 1.8
 */
public final class ClipReady {
    private final UUID requester;
    private final UUID target;
    private final String targetName;
    private final String replayId;
    private final Instant from;
    private final Instant to;
    private final URI watchUrl;

    /**
     * Creates the value a recorder passes to {@link RecordingListener#onClipReady(ClipReady)}.
     *
     * @param requester  the player the clip was made for
     * @param target     the player the clip follows
     * @param targetName the name of the followed player
     * @param replayId   the replay the clip is part of
     * @param from       the first moment of the clip
     * @param to         the last moment of the clip
     * @param watchUrl   the page that plays the clip
     * @throws NullPointerException if an argument is {@code null}
     */
    public ClipReady(UUID requester, UUID target, String targetName, String replayId, Instant from, Instant to,
                     URI watchUrl) {
        this.requester = Objects.requireNonNull(requester, "requester must not be null");
        this.target = Objects.requireNonNull(target, "target must not be null");
        this.targetName = Objects.requireNonNull(targetName, "targetName must not be null");
        this.replayId = Objects.requireNonNull(replayId, "replayId must not be null");
        this.from = Objects.requireNonNull(from, "from must not be null");
        this.to = Objects.requireNonNull(to, "to must not be null");
        this.watchUrl = Objects.requireNonNull(watchUrl, "watchUrl must not be null");
    }

    /**
     * The player the clip was made for: the first argument of {@code saveClip}.
     *
     * @return the player's UUID
     */
    public UUID requester() { return requester; }

    /**
     * The player the clip follows.
     *
     * @return the player's UUID
     */
    public UUID target() { return target; }

    /**
     * The name of the player the clip follows.
     *
     * @return the name
     */
    public String targetName() { return targetName; }

    /**
     * The replay the clip is part of.
     *
     * @return the replay id
     */
    public String replayId() { return replayId; }

    /**
     * The first moment of the clip.
     *
     * @return the start of the clip
     */
    public Instant from() { return from; }

    /**
     * The last moment of the clip.
     *
     * @return the end of the clip
     */
    public Instant to() { return to; }

    /**
     * The page to send a viewer to. Anyone holding it can watch, so keep it out of public logs.
     *
     * @return the watch link
     */
    public URI watchUrl() { return watchUrl; }
}

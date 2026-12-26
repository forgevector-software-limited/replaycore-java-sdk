/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

/**
 * What a viewer asks the game to do, from a link made with actions.
 *
 * @since API 1.7
 */
public enum CameraAction {
    ALARM,
    PULSE,
    INTERCOM,
    /**
     * A change to one of {@link Camera#settings} from the Dashboard or the REST API. The text is the name, the value
     * and, last, how long it holds, such as {@code 30s}; {@code 0s} is for good.
     *
     * @since API 1.7
     */
    SET
}

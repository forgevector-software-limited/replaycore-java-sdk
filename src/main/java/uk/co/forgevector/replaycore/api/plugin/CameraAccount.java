/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.Objects;
import java.util.Optional;

/**
 * The workspace's plan as far as cameras care, as the cloud last said it.
 *
 * @since API 1.7
 */
public final class CameraAccount {

    private final boolean connected, overLimit, publicAttribution;
    private final Set<String> applies;
    private final String planName, upgradeUrl;
    private final int playerLimit;

    public CameraAccount(boolean connected, String planName, int playerLimit, boolean overLimit, String upgradeUrl,
                         boolean publicAttribution) {
        this(connected, planName, playerLimit, overLimit, upgradeUrl, publicAttribution, false);
    }

    public CameraAccount(boolean connected, String planName, int playerLimit, boolean overLimit, String upgradeUrl,
                         boolean publicAttribution, boolean appliesExclude) {
        this(connected, planName, playerLimit, overLimit, upgradeUrl, publicAttribution, appliesExclude, false);
    }

    public CameraAccount(boolean connected, String planName, int playerLimit, boolean overLimit, String upgradeUrl,
                         boolean publicAttribution, boolean appliesExclude, boolean appliesOff) {
        this(connected, planName, playerLimit, overLimit, upgradeUrl, publicAttribution,
                said(appliesExclude, appliesOff));
    }

    /**
     * @param applies what the cloud heeds, by its names: appliesExclude, appliesOff, appliesDelay, appliesLoop,
     *                linkPeople, wallFills and phoneAlerts
     * @since API 1.7
     */
    public CameraAccount(boolean connected, String planName, int playerLimit, boolean overLimit, String upgradeUrl,
                         boolean publicAttribution, Set<String> applies) {
        this.connected = connected;
        this.planName = planName == null ? "" : planName;
        this.playerLimit = playerLimit;
        this.overLimit = overLimit;
        this.upgradeUrl = upgradeUrl;
        this.publicAttribution = publicAttribution;
        this.applies = Collections.unmodifiableSet(new HashSet<String>(applies));
    }

    private static Set<String> said(boolean exclude, boolean off) {
        Set<String> said = new HashSet<String>();
        if (exclude) said.add("appliesExclude");
        if (off) said.add("appliesOff");
        return said;
    }

    /** @return whether the cloud has answered for this server */
    public boolean connected() { return connected; }
    /** @return the plan's name, empty until said */
    public String planName() { return planName; }
    /** @return the most players the plan covers, 0 for no limit */
    public int playerLimit() { return playerLimit; }
    /** @return whether more players have been online than the plan covers */
    public boolean overLimit() { return overLimit; }
    /** @return where to start a trial or see the plans; empty when there is no higher plan */
    public Optional<String> upgradeUrl() { return Optional.ofNullable(upgradeUrl); }
    /** @return whether public links and alerts carry "Powered by ReplayCore" */
    public boolean publicAttribution() { return publicAttribution; }
    /** @return whether the cloud leaves excluded areas out of everything it shows */
    public boolean appliesExclude() { return applies.contains("appliesExclude"); }
    /** @return whether the cloud keeps a camera that is off and shows nothing of it */
    public boolean appliesOff() { return applies.contains("appliesOff"); }
    /** @return whether the cloud holds a delayed camera back. @since API 1.7 */
    public boolean appliesDelay() { return applies.contains("appliesDelay"); }
    /** @return whether the cloud keeps a loop from viewers; start none without it. @since API 1.7 */
    public boolean appliesLoop() { return applies.contains("appliesLoop"); }
    /** @return whether the cloud heeds staff, turn, zoom and code on a link. @since API 1.7 */
    public boolean appliesLinkPeople() { return applies.contains("linkPeople"); }
    /** @return whether walls that fill themselves are on for this server. @since API 1.7 */
    public boolean wallFills() { return applies.contains("wallFills"); }
    /** @return whether phones can have alerts of cameras. @since API 1.7 */
    public boolean phoneAlerts() { return applies.contains("phoneAlerts"); }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof CameraAccount)) return false;
        CameraAccount that = (CameraAccount) other;
        return connected == that.connected && overLimit == that.overLimit && playerLimit == that.playerLimit
                && publicAttribution == that.publicAttribution && applies.equals(that.applies)
                && planName.equals(that.planName)
                && Objects.equals(upgradeUrl, that.upgradeUrl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(connected, planName, playerLimit, overLimit, upgradeUrl, publicAttribution, applies);
    }
}

/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * A fixed viewpoint in a world. Only what is inside its view ever leaves the cloud.
 *
 * <p>The id is chosen by the caller: putting a camera with the same id again changes it.
 *
 * <pre>{@code
 * Camera gate = Camera.builder(gateId, "Front gate", "world")
 *         .position(120.5, 72, -40.5)
 *         .rotation(180f, 15f)
 *         .range(32)
 *         .group("koth-1")
 *         .build();
 * }</pre>
 *
 * <p>Immutable and thread-safe.
 *
 * @since API 1.6
 */
public final class Camera {

    /** Longest {@link #name()} in characters. */
    public static final int MAX_NAME_LENGTH = 48;
    /** Most tags a camera can carry. */
    public static final int MAX_TAGS = 8;
    /** Longest {@link #model()} in characters. */
    public static final int MAX_MODEL_LENGTH = 100;
    /** Most boxes of {@link Builder#exclude}. */
    public static final int MAX_EXCLUDED = 64;
    /** The longest delay. @since API 1.7 */
    public static final int MAX_DELAY_SECONDS = 3600;
    /** The most players who can have a camera's alerts. @since API 1.7 */
    public static final int MAX_ALERTS = 64;

    private final UUID id;
    private final String name;
    private final String world;
    private final double x;
    private final double y;
    private final double z;
    private final float yaw;
    private final float pitch;
    private final int fov;
    private final int range;
    private final UUID owner;
    private final String group;
    private final List<String> tags;
    private final long footageWindowSeconds;
    private final int clipKeepDays;
    private final int panYaw;
    private final int panPitch;
    private final CameraLook look;
    private final String model;
    private final CameraPatrol patrol;
    private final CameraAttachment attachment;
    private final int chatRadius;
    private final List<CameraArea> excluded;
    private final long excludedSince;
    private final boolean showInvisible;
    private final boolean open;
    private final boolean off;
    private final long offSince;
    private final int delaySeconds;
    private final boolean delayLabel;
    private final CameraJoystick joystick;
    private final List<CameraAlert> alerts;
    private final Map<String, String> settings;
    private final long loopSince;
    private final int loopSeconds;
    private final String type;
    private final CameraRaw raw;

    private Camera(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.world = builder.world;
        this.x = builder.x;
        this.y = builder.y;
        this.z = builder.z;
        this.yaw = builder.yaw;
        this.pitch = builder.pitch;
        this.fov = builder.fov;
        this.range = builder.range;
        this.owner = builder.owner;
        this.group = builder.group;
        this.tags = Collections.unmodifiableList(new ArrayList<String>(builder.tags));
        this.footageWindowSeconds = builder.footageWindowSeconds;
        this.clipKeepDays = builder.clipKeepDays;
        this.panYaw = builder.panYaw;
        this.panPitch = builder.panPitch;
        this.look = builder.look;
        this.model = builder.model;
        this.patrol = builder.patrol;
        this.attachment = builder.attachment;
        this.chatRadius = builder.chatRadius;
        this.excluded = Collections.unmodifiableList(new ArrayList<CameraArea>(builder.excluded));
        this.excludedSince = builder.excludedSince;
        this.showInvisible = builder.showInvisible;
        this.open = builder.open;
        this.off = builder.off;
        this.offSince = builder.offSince;
        this.delaySeconds = builder.delaySeconds;
        this.delayLabel = builder.delayLabel;
        this.joystick = builder.joystick;
        this.alerts = Collections.unmodifiableList(new ArrayList<CameraAlert>(builder.alerts.values()));
        this.settings = Collections.unmodifiableMap(new LinkedHashMap<String, String>(builder.settings));
        this.loopSince = builder.loopSince;
        this.loopSeconds = builder.loopSeconds;
        this.type = builder.type;
        this.raw = builder.raw;
    }

    /**
     * @param id    the caller's id for this camera
     * @param name  1 to {@value #MAX_NAME_LENGTH} characters
     * @param world the Bukkit world name
     * @return a new builder
     */
    public static Builder builder(UUID id, String name, String world) {
        return new Builder(id, name, world);
    }

    /** @return a builder holding every value of this camera */
    public Builder toBuilder() {
        Builder builder = new Builder(id, name, world).position(x, y, z).rotation(yaw, pitch).fov(fov).range(range)
                .owner(owner).group(group).footageWindowSeconds(footageWindowSeconds).clipKeepDays(clipKeepDays)
                .pan(panYaw, panPitch).look(look).model(model).patrol(patrol)
                .attach(attachment).chatRadius(chatRadius).exclude(excluded).excludeSince(excludedSince)
                .showInvisible(showInvisible).open(open).off(off, offSince)
                .delaySeconds(delaySeconds).delayLabel(delayLabel).settings(settings).type(type);
        builder.joystick = joystick;
        builder.raw = raw;
        builder.loopSince = loopSince;
        builder.loopSeconds = loopSeconds;
        for (CameraAlert alert : alerts) builder.alerts.put(alert.player(), alert);
        for (String tag : tags) builder.tag(tag);
        return builder;
    }

    /** @return the camera id */
    public UUID id() { return id; }
    /** @return the name shown to viewers */
    public String name() { return name; }
    /** @return the Bukkit world name */
    public String world() { return world; }
    /** @return the eye x coordinate */
    public double x() { return x; }
    /** @return the eye y coordinate */
    public double y() { return y; }
    /** @return the eye z coordinate */
    public double z() { return z; }
    /** @return the yaw in degrees, as Bukkit counts it */
    public float yaw() { return yaw; }
    /** @return the pitch in degrees, positive downwards */
    public float pitch() { return pitch; }
    /** @return the field of view in degrees */
    public int fov() { return fov; }
    /** @return how far the camera sees, in blocks */
    public int range() { return range; }
    /** @return the player who owns the camera, if any */
    public Optional<UUID> owner() { return Optional.ofNullable(owner); }
    /** @return the group, if any */
    public Optional<String> group() { return Optional.ofNullable(group); }
    /** @return the tags; unmodifiable */
    public List<String> tags() { return tags; }
    /** @return how far back past footage can be watched, in seconds; 0 is live only */
    public long footageWindowSeconds() { return footageWindowSeconds; }
    /** @return how many days saved clips are kept; 0 is as long as the plan allows */
    public int clipKeepDays() { return clipKeepDays; }
    /** @return how far the camera turns each way from its yaw, in degrees; 0 is fixed. @since API 1.7 */
    public int panYaw() { return panYaw; }
    /** @return how far the camera tilts each way from its pitch, in degrees; 0 is fixed. @since API 1.7 */
    public int panPitch() { return panPitch; }
    /** @return the picture style, if any. @since API 1.7 */
    public Optional<CameraLook> look() { return Optional.ofNullable(look); }
    /** @return the model the camera is drawn with, if any. @since API 1.7 */
    public Optional<String> model() { return Optional.ofNullable(model); }
    /** @return the round the camera makes, if any. @since API 1.7 */
    public Optional<CameraPatrol> patrol() { return Optional.ofNullable(patrol); }
    /** @return what wears or carries the camera, if anything. @since API 1.7 */
    public Optional<CameraAttachment> attachment() { return Optional.ofNullable(attachment); }
    /** @return how far the camera hears local chat in blocks, 0 for not at all. @since API 1.7 */
    public int chatRadius() { return chatRadius; }
    /** @return the boxes the camera does not show. @since API 1.7 */
    public List<CameraArea> excluded() { return excluded; }
    /** @return since when those boxes hold, in milliseconds since 1970; 0 for from now. @since API 1.7 */
    public long excludedSince() { return excludedSince; }
    /** @return whether players with the invisibility effect are shown. @since API 1.7 */
    public boolean showsInvisible() { return showInvisible; }
    /** @return whether an admin made the camera public. @since API 1.7 */
    public boolean open() { return open; }
    /**
     * @return whether the camera is off: no picture, no footage of that time and no new clips, while its events,
     *         links and older footage stay. @since API 1.7
     */
    public boolean off() { return off; }
    /** @return when it last went off or on, in milliseconds since 1970; 0 if never said. @since API 1.7 */
    public long offSince() { return offSince; }

    /** @return how far behind everybody but staff sees the camera, in seconds. @since API 1.7 */
    public int delaySeconds() { return delaySeconds; }
    /** @return whether the picture says how far behind it is. @since API 1.7 */
    public boolean delayLabel() { return delayLabel; }
    /** @return the stick viewers turn the camera with, if not the default. @since API 1.7 */
    public Optional<CameraJoystick> joystick() { return Optional.ofNullable(joystick); }
    /** @return who may have the camera's alerts on a phone. @since API 1.7 */
    public List<CameraAlert> alerts() { return alerts; }
    /** @return the settings the Dashboard and the REST API may change. @since API 1.7 */
    public Map<String, String> settings() { return settings; }
    /** @return since when viewers are shown the seconds before, in milliseconds since 1970. @since API 1.7 */
    public long loopSince() { return loopSince; }
    /** @return how many seconds are repeated, 0 for no loop. @since API 1.7 */
    public int loopSeconds() { return loopSeconds; }
    /** @return what kind of camera it is, for walls that fill themselves. @since API 1.7 */
    public Optional<String> type() { return Optional.ofNullable(type); }
    /** @return the sticks and buttons the server's own plugin reads, if any. @since API 1.7 */
    public Optional<CameraRaw> raw() { return Optional.ofNullable(raw); }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Camera)) return false;
        Camera that = (Camera) other;
        return id.equals(that.id) && name.equals(that.name) && world.equals(that.world)
                && Double.compare(x, that.x) == 0 && Double.compare(y, that.y) == 0 && Double.compare(z, that.z) == 0
                && Float.compare(yaw, that.yaw) == 0 && Float.compare(pitch, that.pitch) == 0
                && fov == that.fov && range == that.range && Objects.equals(owner, that.owner)
                && Objects.equals(group, that.group) && tags.equals(that.tags)
                && footageWindowSeconds == that.footageWindowSeconds && clipKeepDays == that.clipKeepDays
                && panYaw == that.panYaw && panPitch == that.panPitch && Objects.equals(look, that.look)
                && Objects.equals(model, that.model) && Objects.equals(patrol, that.patrol) && Objects.equals(attachment, that.attachment)
                && chatRadius == that.chatRadius && excluded.equals(that.excluded) && excludedSince == that.excludedSince
                && showInvisible == that.showInvisible && open == that.open
                && off == that.off && offSince == that.offSince
                && delaySeconds == that.delaySeconds && delayLabel == that.delayLabel
                && Objects.equals(joystick, that.joystick) && alerts.equals(that.alerts)
                && settings.equals(that.settings) && loopSince == that.loopSince && loopSeconds == that.loopSeconds
                && Objects.equals(type, that.type) && Objects.equals(raw, that.raw);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, world, x, y, z, yaw, pitch, fov, range);
    }

    /** A fluent builder for {@link Camera}. Out-of-range values are rejected, not clamped. */
    public static final class Builder {
        private final UUID id;
        private final String name;
        private final String world;
        private double x;
        private double y;
        private double z;
        private float yaw;
        private float pitch;
        private int fov = 70;
        private int range = 32;
        private UUID owner;
        private String group;
        private final List<String> tags = new ArrayList<String>();
        private long footageWindowSeconds;
        private int clipKeepDays;
        private int panYaw;
        private int panPitch;
        private CameraLook look;
        private String model;
        private CameraPatrol patrol;
        private CameraAttachment attachment;
        private int chatRadius;
        private List<CameraArea> excluded = Collections.emptyList();
        private long excludedSince;
        private boolean showInvisible;
        private boolean open;
        private boolean off;
        private long offSince;
        private int delaySeconds;
        private boolean delayLabel;
        private CameraJoystick joystick;
        private final Map<UUID, CameraAlert> alerts = new LinkedHashMap<UUID, CameraAlert>();
        private Map<String, String> settings = Collections.emptyMap();
        private long loopSince;
        private int loopSeconds;
        private String type;
        private CameraRaw raw;

        private Builder(UUID id, String name, String world) {
            this.id = Objects.requireNonNull(id, "id must not be null");
            this.name = text(name, "name", MAX_NAME_LENGTH);
            this.world = text(world, "world", 256);
        }

        /** Sets the eye position. @return this builder */
        public Builder position(double x, double y, double z) {
            if (!finite(x) || !finite(y) || !finite(z)) throw new IllegalArgumentException("position must be finite");
            this.x = x;
            this.y = y;
            this.z = z;
            return this;
        }

        /** Sets where the camera looks, in Bukkit's degrees. @return this builder */
        public Builder rotation(float yaw, float pitch) {
            if (!finite(yaw) || !(pitch >= -90f && pitch <= 90f)) {
                throw new IllegalArgumentException("yaw must be finite and pitch -90 to 90");
            }
            this.yaw = yaw;
            this.pitch = pitch;
            return this;
        }

        /** Sets the field of view, 30 to 110 degrees; 70 by default. @return this builder */
        public Builder fov(int degrees) {
            this.fov = between(degrees, 30, 110, "fov");
            return this;
        }

        /** Sets the range, 8 to 64 blocks; 32 by default. @return this builder */
        public Builder range(int blocks) {
            this.range = between(blocks, 8, 64, "range");
            return this;
        }

        /** Sets the owning player, or none. @return this builder */
        public Builder owner(UUID playerId) {
            this.owner = playerId;
            return this;
        }

        /** Sets the group, or none. @return this builder */
        public Builder group(String group) {
            this.group = group == null ? null : text(group, "group", MAX_NAME_LENGTH);
            return this;
        }

        /** Adds a tag; at most {@value #MAX_TAGS}. @return this builder */
        public Builder tag(String tag) {
            String value = text(tag, "tag", MAX_NAME_LENGTH);
            if (!tags.contains(value)) {
                if (tags.size() == MAX_TAGS) throw new IllegalArgumentException("at most " + MAX_TAGS + " tags");
                tags.add(value);
            }
            return this;
        }

        /** Sets how far back past footage can be watched; 0, the default, is live only. @return this builder */
        public Builder footageWindowSeconds(long seconds) {
            if (seconds < 0) throw new IllegalArgumentException("footageWindowSeconds must not be negative");
            this.footageWindowSeconds = seconds;
            return this;
        }

        /** Sets how long saved clips are kept; 0, the default, is as long as the plan allows. @return this builder */
        public Builder clipKeepDays(int days) {
            if (days < 0) throw new IllegalArgumentException("clipKeepDays must not be negative");
            this.clipKeepDays = days;
            return this;
        }

        /**
         * Lets the camera turn: up to {@code yaw} degrees (0 to 180) each way and {@code pitch} (0 to 80) up and
         * down from {@link #rotation}. Viewers see what is inside everything the camera can turn to. 0, 0 is fixed.
         *
         * @return this builder
         * @since API 1.7
         */
        public Builder pan(int yaw, int pitch) {
            this.panYaw = between(yaw, 0, 180, "pan yaw");
            this.panPitch = between(pitch, 0, 80, "pan pitch");
            return this;
        }

        /** Sets the picture style, or none. @return this builder. @since API 1.7 */
        public Builder look(CameraLook look) {
            this.look = look;
            return this;
        }

        /** Sets the model the camera is drawn with, or none. @return this builder. @since API 1.7 */
        public Builder model(String model) {
            this.model = model == null ? null : text(model, "model", MAX_MODEL_LENGTH);
            return this;
        }

        /** Sets the round the camera makes on its own, or none. @return this builder. @since API 1.7 */
        public Builder patrol(CameraPatrol patrol) {
            this.patrol = patrol;
            return this;
        }

        /** Puts the camera on a player or entity, or takes it off with null. @return this builder. @since API 1.7 */
        public Builder attach(CameraAttachment attachment) {
            this.attachment = attachment;
            return this;
        }

        /**
         * Lets the camera hear local chat within so many blocks, 0 to 64; 0, the default, hears nothing. A link
         * shows it only when made with {@link CameraLinkOptions.Builder#chat}.
         *
         * @return this builder
         * @since API 1.7
         */
        public Builder chatRadius(int blocks) {
            if (blocks < 0 || blocks > 64) throw new IllegalArgumentException("chatRadius must be 0 to 64");
            this.chatRadius = blocks;
            return this;
        }

        /** Leaves these boxes out of the picture, at most 64. @return this builder. @since API 1.7 */
        public Builder exclude(List<CameraArea> areas) {
            if (areas.size() > MAX_EXCLUDED) throw new IllegalArgumentException("at most " + MAX_EXCLUDED + " boxes");
            for (CameraArea area : areas) Objects.requireNonNull(area, "area must not be null");
            this.excluded = new ArrayList<CameraArea>(areas);
            return this;
        }

        /**
         * Says since when the boxes hold, when a claim was noticed late, so that footage from then on leaves them out.
         *
         * @return this builder
         * @since API 1.7
         */
        public Builder excludeSince(long epochMillis) {
            this.excludedSince = Math.max(0L, epochMillis);
            return this;
        }

        /** Shows players with the invisibility effect; off by default. @return this builder. @since API 1.7 */
        public Builder showInvisible(boolean value) {
            this.showInvisible = value;
            return this;
        }

        /**
         * Makes the camera public: broadcast, website embed and web map need it. Only for an admin to set.
         *
         * @return this builder
         * @since API 1.7
         */
        public Builder open(boolean value) {
            this.open = value;
            return this;
        }

        /**
         * Turns the camera off (disabled, broken, jammed, unpowered) or on again. Use this rather than removing
         * the camera: removing it deletes its events and links.
         *
         * @param since when it changed, in milliseconds since 1970; 0 for now
         * @return this builder
         * @since API 1.7
         */
        public Builder off(boolean off, long since) {
            this.off = off;
            this.offSince = Math.max(0L, since);
            return this;
        }

        /** @return the camera */
        /**
         * Shows everybody but staff the camera this far behind, 0 to 3600 seconds. The cloud enforces it; with a
         * cloud that does not ({@link CameraAccount#appliesDelay}) a delayed camera gives no link and no picture.
         *
         * @return this builder
         * @since API 1.7
         */
        public Builder delaySeconds(int seconds) {
            this.delaySeconds = between(seconds, 0, MAX_DELAY_SECONDS, "delaySeconds");
            return this;
        }

        /** Says in the picture how far behind it is. @return this builder. @since API 1.7 */
        public Builder delayLabel(boolean value) {
            this.delayLabel = value;
            return this;
        }

        /**
         * Sets the stick viewers turn the camera with: look classic, thumbstick, arcade, crosshair, none or own,
         * colour as #rrggbb, side left or right, and for {@code own} two uploaded pictures. A null look takes it away.
         *
         * @return this builder
         * @since API 1.7
         */
        public Builder joystick(String look, String colour, String side, UUID base, UUID knob) {
            this.joystick = look == null ? null : CameraJoystick.of(look, colour, side, base, knob);
            return this;
        }

        /**
         * Lets this player have the camera's alerts on a phone, at most 64 players. Who is left out loses them.
         *
         * @return this builder
         * @since API 1.7
         */
        public Builder alertFor(UUID player, boolean undelayed, boolean staff) {
            CameraAlert alert = new CameraAlert(player, undelayed, staff);
            if (!alerts.containsKey(player) && alerts.size() == MAX_ALERTS) {
                throw new IllegalArgumentException("at most " + MAX_ALERTS + " players");
            }
            alerts.put(player, alert);
            return this;
        }

        /**
         * Sets the settings the Dashboard and the REST API may change, name to value. A change arrives as
         * {@link CameraAction#SET}. Names are a-z, 0-9, dot and dash, at most 64 characters. Never put addresses
         * of webhooks or other secrets here.
         *
         * @return this builder
         * @since API 1.7
         */
        public Builder settings(Map<String, String> values) {
            Map<String, String> copy = new LinkedHashMap<String, String>();
            for (Map.Entry<String, String> value : values.entrySet()) {
                if (!value.getKey().matches("[a-z0-9.-]{1,64}")) {
                    throw new IllegalArgumentException("not a setting name: " + value.getKey());
                }
                copy.put(value.getKey(), Objects.requireNonNull(value.getValue(), "value must not be null"));
            }
            this.settings = copy;
            return this;
        }

        /**
         * Shows everybody but staff the seconds before {@code sinceMillis} over and over, 5 to 120 of them; the
         * recording itself is unchanged. Without a call there is no loop. Only for a cloud that
         * {@link CameraAccount#appliesLoop}.
         *
         * @return this builder
         * @since API 1.7
         */
        public Builder loop(long sinceMillis, int seconds) {
            this.loopSeconds = between(seconds, 5, 120, "loop seconds");
            this.loopSince = Math.max(0L, sinceMillis);
            return this;
        }

        /** Says what kind of camera it is, for walls that fill themselves. @return this builder. @since API 1.7 */
        public Builder type(String type) {
            this.type = type == null ? null : text(type, "type", MAX_NAME_LENGTH);
            return this;
        }

        /**
         * Gives viewers who may control the camera sticks and at most 6 buttons; what they do arrives in
         * {@link CameraListener#inputReceived}. A null list takes them away.
         *
         * @return this builder
         * @since API 1.7
         */
        public Builder raw(boolean secondStick, boolean zoom, List<CameraButton> buttons) {
            this.raw = buttons == null ? null : new CameraRaw(secondStick, zoom, buttons);
            return this;
        }

        public Camera build() {
            return new Camera(this);
        }

        private static boolean finite(double value) {
            return !Double.isNaN(value) && !Double.isInfinite(value);
        }

        private static int between(int value, int min, int max, String name) {
            if (value < min || value > max) {
                throw new IllegalArgumentException(name + " must be " + min + " to " + max);
            }
            return value;
        }

        private static String text(String value, String name, int max) {
            Objects.requireNonNull(value, name + " must not be null");
            String trimmed = value.trim();
            if (trimmed.isEmpty() || trimmed.length() > max) {
                throw new IllegalArgumentException(name + " must be 1 to " + max + " characters");
            }
            for (int i = 0; i < trimmed.length(); i++) {
                if (Character.isISOControl(trimmed.charAt(i))) {
                    throw new IllegalArgumentException(name + " must not contain control characters");
                }
            }
            return trimmed;
        }
    }
}

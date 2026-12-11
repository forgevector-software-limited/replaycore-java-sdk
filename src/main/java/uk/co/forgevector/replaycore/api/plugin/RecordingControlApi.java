/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

package uk.co.forgevector.replaycore.api.plugin;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.UUID;

/**
 * The recorder's recording-state surface: whether a recording is live, which tick it is on, and a handle
 * to the active session. Obtain it from {@link ReplayCoreApi#recordingControl()}.
 *
 * <p>The read methods below are live now, and so are the per-subject control verbs that narrow what is
 * captured: {@link #updateSubject} (a capture-visibility override for vanish/disguise redaction),
 * {@link #setFakePlayer} (keep a bot or NPC out of capture and player counts), and the chat privacy verbs
 * {@link #excludeChatMessage} and {@link #setChatCaptured}. Every control verb that would WIDEN capture or
 * change it server-wide (for example pausing capture, forcing a segment rotation, or triggering a death-cam)
 * remains on the roadmap, each to be gated behind server config or permission so a third-party plugin cannot
 * silently change capture or billing behaviour. Until then, use the read methods to correlate your plugin's state with the
 * live recording, and {@link ReplayCoreTimelineApi} to annotate it.
 *
 * <p>Implementations are provided by the recorder and are safe to call from the server's main thread:
 * calls are non-blocking and return promptly.
 *
 * <p>Forward-looking contract: see the package documentation for status.
 */
public interface RecordingControlApi {

    /**
     * Returns whether a recording is currently active on this server instance, meaning capture is running
     * and gameplay is being written.
     *
     * <p>It is {@code false} while capture is stopped, even though the recorder keeps its session open so
     * capture can resume into it: during the operator emergency stop ({@code /replaycore forcestop}), while
     * the cloud kill-switch is off, and while capture is paused for a full storage quota or the plan's player
     * limit. {@link #currentTick()} and {@link #currentSession()} are empty in exactly the same cases, and
     * {@link RecordingListener#onRecordingStopped} fires on the transition. (Recorders before in-process API
     * version {@code 1.4} reported {@code true} during a stop; that contradicted this contract and is fixed.)
     *
     * @return {@code true} if recording is live
     */
    boolean isRecording();

    /**
     * Returns the tick the active recording is currently on, if recording.
     *
     * <p>This is the value to remember at the moment of an in-game event so a later action can correlate
     * with the same point on the recording timeline. It is a server-wide clock that keeps rising across
     * replays and while capture is paused, so it orders events but is not a position inside one replay: to
     * locate a moment in a replay, tag it and keep {@link TimelineTagResult#replayId()} with
     * {@link TimelineTagResult#replayTick()}.
     *
     * @return the current tick, or an empty optional if not recording (see {@link #isRecording()})
     */
    OptionalLong currentTick();

    /**
     * Returns a handle to the active recording session, if any.
     *
     * @return the active session, or an empty optional if not recording (see {@link #isRecording()})
     */
    Optional<RecordingSession> currentSession();

    /**
     * Sets or clears a capture-time privacy override for one subject, keyed by their UUID, effective from
     * the moment this call returns for as long as the recorder keeps sampling that UUID.
     *
     * <p>This is the "excluding a player" / "changing capture policy" control verb the interface
     * documentation above forecasts, scoped to one subject rather than a server-wide config toggle:
     * passing {@link CaptureVisibility#HIDDEN} or {@link CaptureVisibility#REDACTED} gates what the
     * recorder captures and discloses for that UUID from this call onward, independently of every other
     * player's capture. Passing {@link CaptureVisibility#VISIBLE} (or never calling this for a UUID) leaves
     * capture unaffected. The override does not retroactively touch ticks already written before the call.
     *
     * <p>{@code canonicalName} and {@code displayName} let the caller record who the subject really is
     * alongside what should be disclosed while the override is active (for example a disguise plugin
     * passing the disguised name as {@code displayName} so it, not the real name, appears in the captured
     * record); either may be {@code null} when not applicable. {@code metadata} carries caller-defined
     * context (for example a case or ticket id) and may be {@code null} or empty.
     *
     * <p>Implemented as a {@code default} method for the same reason as {@link ReplayCoreApi#matches()}:
     * this interface is a published contract addons and test doubles already implement, so adding an
     * abstract method here would break them at compile and link time. The default is a no-op that reports
     * rejection, which is exactly correct for a recorder build that predates this capability.
     *
     * @param uuid          the subject's id; must not be {@code null}
     * @param canonicalName the subject's real/canonical name, or {@code null} when not supplied
     * @param displayName   the name to disclose while the override is active, or {@code null} to disclose
     *                      no override (the live name is captured unchanged)
     * @param visibility    how this subject should be captured and disclosed from now on; must not be
     *                      {@code null}
     * @param metadata      caller-defined context for this override, or {@code null}/empty for none
     * @return {@code true} if the override was accepted; {@code false} when this recorder build offers no
     *         capture-visibility control (the default implementation), or {@code uuid} / {@code visibility}
     *         was {@code null}
     */
    default boolean updateSubject(UUID uuid, String canonicalName, String displayName,
                                  CaptureVisibility visibility, Map<String, String> metadata) {
        return false;
    }

    /**
     * Marks {@code uuid} as a fake player (a bot, an NPC roster entry, a load-test client) or clears the
     * mark. A marked UUID is excluded from capture entirely, exactly like a {@code replaycore.exempt} holder
     * but without needing the exempt feature enabled: nothing about it is written (movement, combat, chat,
     * sounds, scoreboard lines naming it), so it uses no capture CPU beyond one set lookup, no storage, and
     * it never counts toward the plan's recorded-player limit. It also does not hold capture open on an
     * otherwise empty server.
     *
     * <pre>{@code
     * // When your plugin spawns a bot, before or just after it joins:
     * api.recordingControl().setFakePlayer(bot.getUniqueId(), true);
     * // When the bot is removed for good:
     * api.recordingControl().setFakePlayer(bot.getUniqueId(), false);
     * }</pre>
     *
     * <p>The mark lasts until you clear it or the recorder restarts; it is not cleared when the player quits,
     * so a bot can be marked before it joins and keeps its mark across reconnects. Clear the mark when the bot
     * is gone for good: the recorder holds at most 16384 marks and refuses new ones
     * beyond that. Server-side NPCs that ReplayCore records today (for example Citizens NPC players) keep
     * being recorded unless you mark them. Marking takes effect from the next tick; it does not remove what
     * was already written. Thread-safe, non-blocking.
     *
     * <p>Default no-op returning {@code false} for binary compatibility; recorders implementing in-process API
     * version {@code 1.4} or later honour it.
     *
     * @param uuid the player's id; must not be {@code null}
     * @param fake {@code true} to exclude it from capture, {@code false} to record it normally again
     * @return {@code true} if the mark was applied (or cleared); {@code false} when {@code uuid} is
     *         {@code null}, the recorder already holds 16384 marks, or this recorder
     *         build does not support fake players
     */
    default boolean setFakePlayer(UUID uuid, boolean fake) {
        return false;
    }

    /**
     * Returns whether {@code uuid} is currently marked with {@link #setFakePlayer}.
     *
     * @param uuid the player's id
     * @return {@code true} when marked; {@code false} otherwise, for {@code null}, or on a recorder build that
     *         does not support fake players
     */
    default boolean isFakePlayer(UUID uuid) {
        return false;
    }

    /**
     * Keeps one chat message out of the recording. Call it from your own chat listener at a priority that
     * runs before ReplayCore's {@code MONITOR} handler (for example {@code EventPriority.HIGHEST}), on the
     * same chat event, with the sender and the message text. ReplayCore's handler then drops exactly that
     * one message and consumes the exclusion. It works for Bukkit's {@code AsyncPlayerChatEvent} (1.8.8 and
     * Spigot) and Paper's {@code AsyncChatEvent} on modern servers.
     *
     * <pre>
     * &#64;EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
     * public void onChat(AsyncPlayerChatEvent event) {
     *     if (event.getMessage().startsWith("#")) {   // e.g. a staff-chat prefix
     *         api.recordingControl().excludeChatMessage(event.getPlayer().getUniqueId(), event.getMessage());
     *     }
     * }
     * </pre>
     *
     * <p>The text is compared after removing colour codes and surrounding spaces, so the plain message from
     * either chat event matches. Pass {@code null} as the message to drop the sender's next chat message
     * whatever its text (useful when another plugin rewrites the text after your listener). An exclusion
     * that no message consumes expires after 5 seconds; at most 1024 are pending at once. Thread-safe,
     * non-blocking, and safe to call from the async chat thread.
     *
     * <p>Default no-op returning {@code false} for binary compatibility; recorders implementing in-process API
     * version {@code 1.4} or later honour it.
     *
     * @param sender  the player sending the message; must not be {@code null}
     * @param message the message text, or {@code null} for the sender's next message
     * @return {@code true} if the exclusion was registered; {@code false} when {@code sender} is {@code null},
     *         too many exclusions are pending, or this recorder build does not support it
     */
    default boolean excludeChatMessage(UUID sender, String message) {
        return false;
    }

    /**
     * Turns chat capture off ({@code false}) or back on ({@code true}) for one player, for example while
     * they are in a staff-chat channel. While off, none of that player's chat messages are recorded; the
     * rest of their gameplay is recorded as normal. The setting is cleared when the player quits.
     *
     * <pre>{@code
     * // Staff chat toggled on: keep it out of replays.
     * api.recordingControl().setChatCaptured(staff.getUniqueId(), false);
     * // Toggled off again:
     * api.recordingControl().setChatCaptured(staff.getUniqueId(), true);
     * }</pre>
     *
     * <p>Thread-safe and non-blocking. The workspace-wide {@code privacy.capture-chat} and
     * {@code privacy.redact-chat-content} settings still apply on top of this.
     *
     * <p>Default no-op returning {@code false} for binary compatibility; recorders implementing in-process API
     * version {@code 1.4} or later honour it.
     *
     * @param player   the player; must not be {@code null}
     * @param captured {@code false} to stop recording their chat, {@code true} to record it again
     * @return {@code true} if the setting was applied; {@code false} when {@code player} is {@code null} or
     *         this recorder build does not support it
     */
    default boolean setChatCaptured(UUID player, boolean captured) {
        return false;
    }
}

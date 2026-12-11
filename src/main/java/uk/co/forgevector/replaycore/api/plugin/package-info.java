/*
 * Copyright (c) ForgeVector Software Limited. All rights reserved.
 * Author: William Bowyer / ForgeVector Software Limited.
 */

/**
 * The in-process developer API for addons that run alongside the ReplayCore recorder on a
 * Bukkit/Spigot/Paper/Folia server.
 *
 * <p>A companion plugin obtains the umbrella
 * {@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreApi} from
 * {@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreProvider} (or the platform's
 * {@code ServicesManager}) once the recorder has enabled, and from there reaches each capability surface:
 * <ul>
 *   <li>{@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreTimelineApi}: tag a custom timeline
 *       event onto the live recording (a kill, a round start, an objective taken). Build the event with
 *       {@link uk.co.forgevector.replaycore.api.plugin.IntegrationBookmark}, the canonical type the
 *       recorder writes, so a plugin's marker renders on the viewer's scrubber exactly like a built-in
 *       event.</li>
 *   <li>{@link uk.co.forgevector.replaycore.api.plugin.RecordingControlApi}: read whether recording is
 *       live, the current tick, and the active session, and call
 *       {@link uk.co.forgevector.replaycore.api.plugin.RecordingControlApi#updateSubject} to set a
 *       per-subject {@link uk.co.forgevector.replaycore.api.plugin.CaptureVisibility} override for
 *       vanish/disguise redaction. Every OTHER control verb remains on the roadmap, each gated behind
 *       server config or permission.</li>
 *   <li>{@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreClipApi}: save an on-demand clip from
 *       code, the in-process twin of {@code /replaycore save}. Present only when clips are enabled.</li>
 *   <li>{@link uk.co.forgevector.replaycore.api.plugin.KillReplayApi}: resolve a player's most recent
 *       death replay to surface in a custom death message.</li>
 *   <li>{@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreMatchApi}: open, update and close a
 *       logical match scope over the continuous recording, so several matches running at once each get
 *       their own replay without cutting the recording. Present only when cloud upload is configured and
 *       {@code network-integration.enabled} is not set to false.</li>
 *   <li>{@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreExternalSubjectApi}: the additive,
 *       Bukkit-free contract for authoritative player-shaped subjects that are not online players. The
 *       contract and recorder-neutral capture seam are present for integration development, but the modern
 *       and legacy recorder lanes do not attach this capability in this release. Consequently
 *       {@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreApi#externalSubjects()} returns an empty
 *       optional on production recorders until end-to-end archive and cloud-correlation wiring is enabled
 *       and verified.</li>
 *   <li>{@link uk.co.forgevector.replaycore.api.plugin.ReplayCatalogApi}: read the RFC-0009 replay
 *       catalogue for one player, mint a short-lived watch ticket and mint a durable browser watch link
 *       ({@code createWatchLink}), the in-process twin of the developer
 *       API's {@code GET /v1/players/{uuid}/replays} and {@code POST /v1/replay-assets/{id}/watch-ticket}
 *       routes. The call itself goes out over the recorder's own HMAC-signed recording-key credential
 *       against {@code /v1/recorder/players/{uuid}/replays} and
 *       {@code /v1/recorder/replay-assets/{id}/watch-ticket}, never the Bearer {@code rc_live_} lane, so an
 *       addon calling this interface never needs a separate developer key on the server. Registered under
 *       the same condition as {@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreMatchApi}, but unlike
 *       the surfaces above it is obtained from the platform's {@code ServicesManager} with
 *       {@code getRegistration(ReplayCatalogApi.class)}, not from the umbrella
 *       {@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreApi}, which has no catalogue accessor.</li>
 *   <li>{@link uk.co.forgevector.replaycore.api.plugin.RecordingListener} and
 *       {@link uk.co.forgevector.replaycore.api.plugin.RecordingSession}: observe the lifecycle and
 *       join a recording to its REST replay through {@code replayId()} and {@code sessionId()}. Five
 *       callbacks fire: start, stop, replay finalised, asset ready and asset failed. Start, stop and
 *       replay-finalised callbacks run on the recorder lifecycle thread. Asset callbacks run on a
 *       finalisation worker after the cloud confirms the outcome. Callbacks do not grant world or entity
 *       ownership. Schedule live platform access on the appropriate Bukkit, Folia region or
 *       Folia entity scheduler. Unregister listeners and cancel addon-owned tasks when the addon
 *       disables; guard callbacks already present in a dispatch snapshot with an active flag.</li>
 * </ul>
 *
 * <p>Capability negotiation is built in: the umbrella hands back the always-present surfaces directly and
 * the optional ones as a {@link java.util.Optional}, so an addon detects what a given recorder build and
 * server config offer and degrades gracefully when ReplayCore is absent or a feature is off.
 *
 * <h2>Status of each surface</h2>
 *
 * <p>Several types in this package carry the line "Forward-looking contract: see the package documentation
 * for status". This is that status, current for this release.
 *
 * <p><strong>Implemented and callable today, on both the modern and legacy recorder lanes:</strong>
 * {@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreProvider},
 * {@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreApi},
 * {@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreTimelineApi},
 * {@link uk.co.forgevector.replaycore.api.plugin.IntegrationBookmark},
 * {@link uk.co.forgevector.replaycore.api.plugin.RecordingControlApi},
 * {@link uk.co.forgevector.replaycore.api.plugin.CaptureVisibility},
 * {@link uk.co.forgevector.replaycore.api.plugin.RecordingSession},
 * {@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreClipApi},
 * {@link uk.co.forgevector.replaycore.api.plugin.KillReplayApi},
 * {@link uk.co.forgevector.replaycore.api.plugin.KillReplay},
 * {@link uk.co.forgevector.replaycore.api.plugin.RecordingListener},
 * {@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreMatchApi} and the request, update and result
 * types it names, including {@link uk.co.forgevector.replaycore.api.plugin.ScopeClipRequest};
 * {@link uk.co.forgevector.replaycore.api.plugin.ReplayCatalogApi} and the query, page, entry and
 * watch-ticket types it names ({@link uk.co.forgevector.replaycore.api.plugin.ReplayCatalogQuery},
 * {@link uk.co.forgevector.replaycore.api.plugin.ReplayCatalogPage},
 * {@link uk.co.forgevector.replaycore.api.plugin.ReplayCatalogEntry},
 * {@link uk.co.forgevector.replaycore.api.plugin.WatchTicketRequest} and
 * {@link uk.co.forgevector.replaycore.api.plugin.WatchTicketResult}).
 *
 * <p><strong>Contract present but not production-attached:</strong>
 * {@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreExternalSubjectApi} and the external-subject
 * request, state and result types it names. No modern or legacy recorder lane attaches the capability in
 * this release, so {@link uk.co.forgevector.replaycore.api.plugin.ReplayCoreApi#externalSubjects()} remains
 * empty in production. Do not advertise external-subject recording as available until the end-to-end
 * archive and cloud-correlation path has been enabled and verified.
 *
 * <p><strong>Reached through {@link uk.co.forgevector.replaycore.api.plugin.ScopeClipRequest}:</strong>
 * {@link uk.co.forgevector.replaycore.api.plugin.EventKind} and
 * {@link uk.co.forgevector.replaycore.api.plugin.AssetRelationship}. A clip is built with
 * {@code ScopeClipRequest.builder(EventKind)}, and each participant's part in it is declared with
 * {@code relationship(UUID, AssetRelationship)}, so both are ordinary in-process arguments. Write code
 * against them.
 *
 * <p><strong>Reached through {@link uk.co.forgevector.replaycore.api.plugin.ReplayCatalogApi}:</strong>
 * {@link uk.co.forgevector.replaycore.api.plugin.AssetKind} ({@code artifactKind}),
 * {@link uk.co.forgevector.replaycore.api.plugin.AssetRelationship} ({@code viewerRelation}, resolved PER
 * ROW for the queried player - see {@link uk.co.forgevector.replaycore.api.plugin.ReplayCatalogEntry}'s own
 * doc comment), {@link uk.co.forgevector.replaycore.api.plugin.ProcessingState},
 * {@link uk.co.forgevector.replaycore.api.plugin.ReleaseState} and
 * {@link uk.co.forgevector.replaycore.api.plugin.ReplayVisibility}. Every one of these previously named
 * only the fields of the REST network integration API, with no in-process method accepting or returning
 * one; {@code ReplayCatalogApi} is what makes them ordinary in-process arguments and return values.
 *
 * <p><strong>Not available in-process:</strong> holding, releasing or revoking embargoed footage, and
 * redeeming a minted watch ticket into playable bytes (that half of the exchange stays a viewer-side REST
 * call - see {@link uk.co.forgevector.replaycore.api.plugin.WatchTicketResult}'s own doc comment). Those
 * remain REST endpoints. Forcing or locking server-wide capture settings from code remains on the roadmap.
 * Those settings still come from configuration only. The one exception is per-subject capture visibility
 * ({@link uk.co.forgevector.replaycore.api.plugin.RecordingControlApi#updateSubject}), which IS settable
 * from code today.
 *
 * <p><strong>Deprecated:</strong> {@link uk.co.forgevector.replaycore.api.plugin.RecordingService} and
 * {@link uk.co.forgevector.replaycore.api.plugin.Bookmark}, superseded by
 * {@link uk.co.forgevector.replaycore.api.plugin.RecordingControlApi} and
 * {@link uk.co.forgevector.replaycore.api.plugin.IntegrationBookmark}. Neither is reachable from the
 * umbrella; new code should not use them.
 *
 * <p>The contract is read, annotate and (for one narrow, per-subject case) redact: an addon may observe
 * sessions, annotate the timeline, ask for a clip of a recording the host already chose to capture, and set
 * a subject's own {@link uk.co.forgevector.replaycore.api.plugin.CaptureVisibility}. It cannot start, stop,
 * download, delete, or read the bytes of a recording, cannot change capture policy for any subject other
 * than the UUID it names, and cannot reach another tenant. Those broader operations stay with the
 * authenticated REST surface ({@link uk.co.forgevector.replaycore.api.client.ReplayCoreClient}) and the
 * server-side capture policy, which keeps the addon surface free of any privilege-escalation path.
 */
package uk.co.forgevector.replaycore.api.plugin;

package it.bitrule.chorpi.playtime.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerQuitEvent;
import it.bitrule.chorpi.playtime.profile.PrizeProfile;
import it.bitrule.chorpi.playtime.registry.ProfileRegistry;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;

import java.time.Instant;
import java.util.concurrent.TimeUnit;

public final class PlayerQuitListener implements Listener {

    /**
     * Called when a player quits the server
     * @param ev The event
     */
    @EventHandler
    public void onPlayerQuitEvent(@NonNull PlayerQuitEvent ev) {
        Player source = ev.getPlayer();

        PrizeProfile profile = ProfileRegistry.getInstance()
                .getUnsafeProfile(source.getLoginChainData().getXUID())
                .orElse(null);
        if (profile == null) return;

        ProfileRegistry.getInstance()
                .getUnsafeTimestampJoined(profile.getIdentifier())
                .ifPresent(timestampJoined -> profile.setSecondsPlayed(
                        profile.getSecondsPlayed() + timestampJoined.until(Instant.now(), TimeUnit.SECONDS.toChronoUnit())
                ));

        ProfileRegistry.getInstance().unloadProfile(profile.getIdentifier());

        Promise.runAsync(() -> Miwiklark.getRepository(PrizeProfile.class).save(profile));
    }
}
package it.bitrule.chorpi.playtime.listener;

import cn.nukkit.Player;
import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import cn.nukkit.event.player.PlayerJoinEvent;
import it.bitrule.chorpi.playtime.profile.PrizeProfile;
import it.bitrule.chorpi.playtime.registry.ProfileRegistry;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.stray.common.utils.concurrency.Promise;
import lombok.NonNull;

public final class PlayerJoinListener implements Listener {

    @EventHandler
    public void onPlayerJoinEvent(@NonNull PlayerJoinEvent ev) {
        Player source = ev.getPlayer();

        Promise.runAsync(() -> ProfileRegistry.getInstance()
                .registerNewProfile(Miwiklark.getRepository(PrizeProfile.class)
                        .findOne(source.getLoginChainData().getXUID())
                        .orElse(new PrizeProfile(source.getLoginChainData().getXUID()))
                )
        );
    }
}
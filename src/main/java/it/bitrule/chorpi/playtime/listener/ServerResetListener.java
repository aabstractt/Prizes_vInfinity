package it.bitrule.chorpi.playtime.listener;

import cn.nukkit.event.EventHandler;
import cn.nukkit.event.Listener;
import it.bitrule.chorpi.event.ServerResetEvent;
import it.bitrule.chorpi.playtime.profile.PrizeProfile;
import it.bitrule.chorpi.playtime.registry.ProfileRegistry;
import it.bitrule.miwiklark.common.Miwiklark;
import lombok.NonNull;

public final class ServerResetListener implements Listener {

    @EventHandler
    public void onServerResetEvent(@NonNull ServerResetEvent ev) {
        Miwiklark.getRepository(PrizeProfile.class).drop();

        ProfileRegistry.getInstance().unloadAll();
    }
}
package it.bitrule.chorpi.playtime.prize.editor.button;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemClock;
import cn.nukkit.item.ItemRedstone;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.playtime.profile.PrizeProfile;
import it.bitrule.chorpi.playtime.registry.ProfileRegistry;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.stray.common.utils.date.DateUtils;
import lombok.NonNull;

public final class EmptyPlayTimeButton implements Button, ButtonClickable {

    @Override
    public int getSlot() {
        return 13;
    }

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        if (!player.isOnline()) {
            throw new NullPointerException("Player is not online.");
        }

        PrizeProfile profile = ProfileRegistry.getInstance()
                .getUnsafeProfile(player.getLoginChainData().getXUID())
                .orElse(null);
        if (profile == null)
            return new ItemRedstone().setCustomName(TextFormat.RED + "An error occurred while loading your profile.");

        long secondsPlayed = ProfileRegistry.getInstance()
                .getUnsafeTimestampJoined(profile.getIdentifier())
                .map(profile::getSecondsPlayed)
                .orElse(0L);

        String parsedMillis = DateUtils.parseMillis(secondsPlayed * 1000L).trim();
        if (parsedMillis.isEmpty()) parsedMillis = "0s";

        return new ItemClock().setCustomName(TextFormat.colorize("&r&e&lYour playtime:"))
                .setLore(TextFormat.colorize("&r&d" + parsedMillis));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        return true;
    }
}
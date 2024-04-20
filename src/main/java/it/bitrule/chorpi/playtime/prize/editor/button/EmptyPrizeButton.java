package it.bitrule.chorpi.playtime.prize.editor.button;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.buttons.ButtonViewable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NonNull;

import java.util.Objects;

@AllArgsConstructor @Data
public final class EmptyPrizeButton implements Button, ButtonClickable, ButtonViewable {

    private int slot;
    private boolean showing;

    private final @NonNull Prize prize;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        if (!player.isOnline()) {
            throw new NullPointerException("Player is not online.");
        }

        return this.prize.getRepresentativeUnlockedItem().clone()
                .setCustomName(TextFormat.colorize("&r" + Objects.requireNonNullElse(this.prize.getDisplayName(), this.prize.getIdentifier().toString())));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        return false;
    }
}
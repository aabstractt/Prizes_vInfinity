package it.bitrule.chorpi.playtime.prize.editor.button;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data
public final class MainPrizeButton implements Button, ButtonClickable {

    private final int slot;
    private final @NonNull Prize prize;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {

        return null;
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        return false;
    }
}
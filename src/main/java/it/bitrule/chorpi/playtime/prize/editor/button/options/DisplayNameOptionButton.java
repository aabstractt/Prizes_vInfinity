package it.bitrule.chorpi.playtime.prize.editor.button.options;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemNameTag;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.playtime.TranslationKeys;
import it.bitrule.chorpi.playtime.registry.EditorRegistry;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor @Data
public final class DisplayNameOptionButton implements Button, ButtonClickable {

    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        Item item = new ItemNameTag();
        item.setCustomName(TranslationKeys.EDITOR_OPTION_DISPLAY_NAME_ITEM_NAME.build());

        EditorRegistry.getInstance()
                .getUnsafeEditingPrize(player.getLoginChainData().getXUID())
                .ifPresentOrElse(
                        prize -> item.setLore(TranslationKeys.EDITOR_OPTION_DISPLAY_NAME_ITEM_LORE.build(Objects.requireNonNullElse(prize.getDisplayName(), "None"))),
                        () -> item.setLore(TextFormat.colorize("&r&cNo prize selected"))
                );

        return item;
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        return true;
    }
}
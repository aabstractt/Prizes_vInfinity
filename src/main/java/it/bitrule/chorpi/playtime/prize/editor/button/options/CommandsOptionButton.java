package it.bitrule.chorpi.playtime.prize.editor.button.options;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemPaper;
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

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RequiredArgsConstructor @Data
public final class CommandsOptionButton implements Button, ButtonClickable {

    public final static @NonNull Map<String, Integer> PLAYERS_EDITING_COMMANDS_LINE = new ConcurrentHashMap<>();

    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        Item item = new ItemPaper();

        item.setCustomName(TranslationKeys.EDITOR_OPTION_COMMANDS_ITEM_NAME.build());

        EditorRegistry.getInstance()
                .getUnsafeEditingPrize(player.getLoginChainData().getXUID())
                .ifPresentOrElse(
                        prize -> item.setLore(TranslationKeys.EDITOR_OPTION_COMMANDS_ITEM_LORE.build(
                                TranslationKeys.wrapCorrectLore(
                                        prize.getCommands(),
                                        PLAYERS_EDITING_COMMANDS_LINE.getOrDefault(player.getName(), -1)
                                )
                        )),
                        () -> item.setLore(TextFormat.colorize("&r&cNo prize selected"))
                );

        return item;
    }

    @Override
    public boolean onClick(@NonNull MenuViewer viewer, @NonNull InventoryClickEvent ev) {
        return true;
    }
}
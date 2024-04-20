package it.bitrule.chorpi.playtime.prize.editor.button.options;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemPaper;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.TranslationKey;
import it.bitrule.chorpi.faction.editor.MainOptionsEditorMenu;
import it.bitrule.chorpi.playtime.PrizesPlugin;
import it.bitrule.chorpi.playtime.TranslationKeys;
import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.chorpi.playtime.prize.editor.MainPrizesEditorMenu;
import it.bitrule.chorpi.playtime.registry.EditorRegistry;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.input.InputWrapper;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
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
    public boolean onClick(@NonNull MenuViewer menuViewer, @NonNull InventoryClickEvent ev) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) {
            throw new RuntimeException("Player is not online");
        }

        SessionMenu currentSessionMenu = menuViewer.getCurrentSessionMenu();
        if (currentSessionMenu == null) return true;

        Prize prize = EditorRegistry.getInstance()
                .getUnsafeEditingPrize(source.getLoginChainData().getXUID())
                .orElse(null);
        if (prize == null) {
            source.sendMessage(TextFormat.RED + "You must select a prize first");

            MenuViewer.closeInventory(menuViewer);

            return true;
        }

        if (ev.getClick().isShiftClick()) {
            PLAYERS_EDITING_COMMANDS_LINE.compute(
                    source.getName(),
                    (key, value) -> value != null
                            ? value >= prize.getCommands().size() - 1 ? -1 : value + 1
                            : 0
            );

            return true;
        }

        InputWrapper.listenInput(
                source,
                TranslationKey.EDITOR_MODE_PROMPT.build("Please provide a command"),
                wrapper -> {
                    String textRaw = wrapper.getTextRaw().trim();
                    if (textRaw.isEmpty()) {
                        source.sendMessage(TextFormat.RED + "You must provide a command.");

                        return false;
                    }

                    if (textRaw.equalsIgnoreCase("cancel")) {
                        source.sendMessage(TextFormat.RED + "Command editing cancelled.");

                        return true;
                    }

                    boolean removed = false;
                    int lineIndex = PLAYERS_EDITING_COMMANDS_LINE.getOrDefault(source.getName(), -1);
                    if (textRaw.equalsIgnoreCase("clear")) {
                        if (lineIndex == -1) {
                            source.sendMessage(TextFormat.RED + "You must select a command to clear.");

                            return true;
                        }

                        source.sendMessage(TextFormat.BLUE + "The command has been removed.");

                        removed = true;
                    }

                    if (removed) {
                        prize.getCommands().remove(lineIndex);
                        PLAYERS_EDITING_COMMANDS_LINE.remove(source.getName());
                    } else if (lineIndex == -1) {
                        prize.getCommands().add(textRaw);
                    } else {
                        prize.getCommands().add(lineIndex, textRaw);
                    }

                    MainOptionsEditorMenu.updateSlot(
                            currentSessionMenu.getInventoryMenu(),
                            slot,
                            this::toNukkitItem
                    );

                    return true;
                }
        );

        return true;
    }

    @Override
    public void onUpdateAfterClick(
            @NonNull MenuViewer menuViewer,
            @NonNull InventoryMenu inventoryMenu,
            boolean clickCancelled,
            int sot,
            @NonNull InventoryClickEvent.ClickType clickType
    ) {
        if (!clickType.isShiftClick()) return;

        Server.getInstance().getScheduler().scheduleDelayedTask(
                PrizesPlugin.getInstance(),
                () -> MainPrizesEditorMenu.updateSlot(
                        inventoryMenu,
                        this::toNukkitItem,
                        slot
                ),
                3
        );
    }
}
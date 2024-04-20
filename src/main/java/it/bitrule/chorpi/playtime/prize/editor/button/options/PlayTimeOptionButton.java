package it.bitrule.chorpi.playtime.prize.editor.button.options;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemClock;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.playtime.TranslationKeys;
import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.chorpi.playtime.prize.editor.MainPrizesEditorMenu;
import it.bitrule.chorpi.playtime.registry.EditorRegistry;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.input.InputWrapper;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
import it.bitrule.stray.common.utils.date.DateUtils;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data
public final class PlayTimeOptionButton implements Button, ButtonClickable {

    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        Item item = new ItemClock();
        item.setCustomName(TranslationKeys.EDITOR_OPTION_PLAY_TIME_ITEM_NAME.build());

        EditorRegistry.getInstance()
                .getUnsafeEditingPrize(player.getLoginChainData().getXUID())
                .ifPresentOrElse(
                        prize -> item.setLore(TranslationKeys.EDITOR_OPTION_PLAY_TIME_ITEM_LORE.build(
                                prize.getSecondsNeeded() > 0 ? DateUtils.parseMillis(prize.getSecondsNeeded() * 1000L) : "None"
                        )),
                        () -> item.setLore(TextFormat.colorize("&r&cNo prize selected"))
                );

        return item;
    }

    @Override
    public boolean onClick(@NonNull MenuViewer menuViewer, @NonNull InventoryClickEvent ev) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return true;

        Prize prize = EditorRegistry.getInstance()
                .getUnsafeEditingPrize(source.getLoginChainData().getXUID())
                .orElse(null);
        if (prize == null) {
            source.sendMessage(TextFormat.RED + "You must select a prize first");

            MenuViewer.closeInventory(menuViewer);

            return true;
        }

        SessionMenu currentSessionMenu = menuViewer.getCurrentSessionMenu();
        if (currentSessionMenu == null) return true;

        InputWrapper.listenInput(
                ev.getPlayer(),
                TranslationKeys.EDITOR_PROMPT_INPUT.build("Insert the seconds needed"),
                inputHandler -> {
                    String textRaw = inputHandler.getTextRaw().trim();
                    if (textRaw.isEmpty()) {
                        source.sendMessage(TextFormat.RED + "This format is not valid");

                        return false;
                    }

                    if (textRaw.equals("cancel")) {
                        source.sendMessage(TextFormat.RED + "Operation canceled");

                        return true;
                    }

                    long millis = DateUtils.parseFromInput(textRaw);
                    long secondsNeeded = millis > 1000L ? millis / 1000L : 0L;
                    if (secondsNeeded == 0L) {
                        source.sendMessage(TextFormat.RED + "The seconds needed must be greater than 0");

                        return false;
                    }

                    prize.setSecondsNeeded(secondsNeeded);

                    MainPrizesEditorMenu.updateSlot(
                            currentSessionMenu.getInventoryMenu(),
                            this::toNukkitItem,
                            slot
                    );

                    source.sendMessage(TextFormat.GREEN + "The seconds needed has been set to " + DateUtils.parseMillis(millis));

                    return true;
                }
        );

        return true;
    }
}
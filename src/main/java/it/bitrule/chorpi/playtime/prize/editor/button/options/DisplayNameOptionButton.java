package it.bitrule.chorpi.playtime.prize.editor.button.options;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemNameTag;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.playtime.TranslationKeys;
import it.bitrule.chorpi.playtime.prize.editor.MainPrizesEditorMenu;
import it.bitrule.chorpi.playtime.registry.EditorRegistry;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.input.InputWrapper;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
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
    public boolean onClick(@NonNull MenuViewer menuViewer, @NonNull InventoryClickEvent ev) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return true;

        SessionMenu currentSessionMenu = menuViewer.getCurrentSessionMenu();
        if (currentSessionMenu == null) return true;

        EditorRegistry.getInstance()
                .getUnsafeEditingPrize(source.getLoginChainData().getXUID())
                .ifPresent(prize -> InputWrapper.listenInput(
                        source,
                        TranslationKeys.EDITOR_PROMPT_INPUT.build("Enter the Display Name"),
                        inputHandler -> {
                            String textRaw = inputHandler.getTextRaw().trim();
                            if (textRaw.isEmpty()) {
                                source.sendMessage(TextFormat.RED + "Display name cannot be empty.");

                                return false;
                            }

                            if (textRaw.equalsIgnoreCase("cancel")) {
                                source.sendMessage(TextFormat.RED + "Operation cancelled.");

                                return true;
                            }

                            prize.setDisplayName(inputHandler.getText());

                            source.sendMessage(TextFormat.GREEN + "Display name set to " + inputHandler.getText() + ".");

                            MainPrizesEditorMenu.updateSlot(
                                    currentSessionMenu.getInventoryMenu(),
                                    this::toNukkitItem,
                                    slot
                            );

                            return true;
                        }
                ));

        return true;
    }
}
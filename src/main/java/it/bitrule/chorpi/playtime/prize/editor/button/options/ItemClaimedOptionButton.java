package it.bitrule.chorpi.playtime.prize.editor.button.options;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.*;
import cn.nukkit.utils.DyeColor;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.playtime.PrizesPlugin;
import it.bitrule.chorpi.playtime.TranslationKeys;
import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.chorpi.playtime.prize.editor.MainPrizesEditorMenu;
import it.bitrule.chorpi.playtime.prize.editor.OptionsPrizeEditorMenu;
import it.bitrule.chorpi.playtime.registry.EditorRegistry;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonDraggable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor @Data
public final class ItemClaimedOptionButton implements Button, ButtonDraggable {

    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        Prize prize = EditorRegistry.getInstance()
                .getUnsafeEditingPrize(player.getLoginChainData().getXUID())
                .orElse(null);
        if (prize == null) {
            return new ItemEmerald().setCustomName(TextFormat.RESET.toString() + TextFormat.RED + "You must select a prize first");
        }

        return Objects.requireNonNullElseGet(prize.getClaimedRepresentativeItem(), () -> new ItemDye(DyeColor.RED.getWoolData()))
                .setCustomName(TranslationKeys.EDITOR_OPTION_CLAIMED_ITEM_NAME.build())
                .setLore(TranslationKeys.EDITOR_OPTION_CLAIMED_ITEM_LORE.build());
    }

    @Override
    public boolean onDrag(Player source, @NonNull Item sourceItem) {
        if (!source.isOnline()) return true;

        MenuViewer menuViewer = MenuViewer.byPlayer(source);
        if (menuViewer == null) return true;

        SessionMenu currentSessionMenu = menuViewer.getCurrentSessionMenu();
        if (currentSessionMenu == null || !(currentSessionMenu.getInventoryMenu() instanceof OptionsPrizeEditorMenu)) return true;

        EditorRegistry.getInstance()
                .getUnsafeEditingPrize(source.getLoginChainData().getXUID())
                .ifPresent(prize -> prize.setClaimedRepresentativeItem(sourceItem));

        Server.getInstance().getScheduler().scheduleDelayedTask(
                PrizesPlugin.getInstance(),
                () -> MainPrizesEditorMenu.updateSlot(
                        currentSessionMenu.getInventoryMenu(),
                        this::toNukkitItem,
                        slot
                ),
                3
        );

        return true;
    }
}
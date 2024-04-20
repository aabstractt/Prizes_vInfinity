package it.bitrule.chorpi.playtime.prize.editor.button;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import it.bitrule.chorpi.playtime.TranslationKeys;
import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.chorpi.playtime.registry.EditorRegistry;
import it.bitrule.chorpi.playtime.registry.PrizesRegistry;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.buttons.ButtonDroppable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import lombok.Getter;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Getter
public final class EditorPrizesButton implements Button, ButtonClickable, ButtonDroppable {

    private final int slot;
    private final @NonNull Prize prize;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        Item representativeItem = this.prize.getRepresentativeUnlockedItem().clone();

        representativeItem.setCustomName(TranslationKeys.EDITOR_PRIZE_ITEM_NAME.build(this.prize.getIdentifier().toString()));
        representativeItem.setLore(TranslationKeys.EDITOR_PRIZE_ITEM_LORE.build());

        return representativeItem;
    }

    @Override
    public boolean onClick(@NonNull MenuViewer menuViewer, @NonNull InventoryClickEvent ev) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return true;

        EditorRegistry.getInstance().registerEditingPrize(
                source.getLoginChainData().getXUID(),
                this.prize.getIdentifier()
        );

        EditorRegistry.getInstance()
                .getOptionsPrizeEditorMenu()
                .open(source, 1);

        return true;
    }

    @Override
    public boolean onDrop(@NonNull MenuViewer menuViewer) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return true;

        PrizesRegistry.getInstance().unregisterPrize(this.prize.getIdentifier());

        return true;
    }

    @Override
    public void onUpdateAfterDrop(@NonNull MenuViewer viewer, @NonNull InventoryMenu inventoryMenu, int slot) {
        EditorRegistry.getInstance().adjustIntern(false);
    }
}
package it.bitrule.chorpi.playtime.prize.editor.button;

import cn.nukkit.Player;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemRedstone;
import it.bitrule.chorpi.playtime.TranslationKeys;
import it.bitrule.chorpi.playtime.registry.EditorRegistry;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor @Data
public final class EditPreviewButton implements Button, ButtonClickable {

    private final int slot;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        return new ItemRedstone()
                .setCustomName(TranslationKeys.wrapMessage("editor.edit-preview-button.name"))
                .setLore(TranslationKeys.wrapMessage("editor.edit-preview-button.lore"));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer menuViewer, @NonNull InventoryClickEvent ev) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return true;

        EditorRegistry.getInstance()
                .getPreviewPrizeEditorMenu()
                .open(source, 1);

        return true;
    }
}
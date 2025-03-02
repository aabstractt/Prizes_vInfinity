package it.bitrule.chorpi.playtime.prize.editor;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.inventory.fake.FakeInventoryType;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemBed;
import it.bitrule.chorpi.playtime.PrizesPlugin;
import it.bitrule.chorpi.playtime.prize.editor.button.EmptyPrizeButton;
import it.bitrule.chorpi.playtime.registry.EditorRegistry;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.impl.BackButton;
import it.bitrule.menuapi.object.inventory.InventoryClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
import lombok.NonNull;

public final class PreviewPrizeEditorMenu extends InventoryMenu implements InventoryClickable {

    public PreviewPrizeEditorMenu() {
        super(FakeInventoryType.DOUBLE_CHEST, "Prizes Editor");
    }

    /**
     * Refreshes the preview inventory of the prize editor.
     */
    public void adjustIntern() {
        this.refresh(() -> {
            PreviewPrizeMenu.adjustIntern(this, (prize, slot) -> new EmptyPrizeButton(slot, true, prize));

            this.addButton(new BackButton(
                    49,
                    new ItemBed(14),
                    player -> EditorRegistry.getInstance().getMainPrizesEditorMenu().open(player, 1)
            ));
        });
    }

    @Override
    public void onInventoryClickEvent(@NonNull InventoryClickEvent ev) {
        Player source = ev.getPlayer();
        if (!source.isOnline()) return;

        MenuViewer menuViewer = MenuViewer.byPlayer(source);
        if (menuViewer == null) return;

        SessionMenu currentSessionMenu = menuViewer.getCurrentSessionMenu();
        if (currentSessionMenu == null) return;
        if (ev.getSourceItem().isNull() && ev.getTargetItem().isNull()) return;

        if (!ev.isCursorClick() && !ev.getTargetInventory().equals(menuViewer.getInventory()) && !ev.getSourceInventory().equals(ev.getTargetInventory())) {
            ev.setCancelled();

            return;
        }

        Button button = this.getButtonBySlot(ev.getSourceSlot());
        if (!(button instanceof EmptyPrizeButton)) return;

        ((EmptyPrizeButton) button).setShowing(!ev.isCursorClick());

        int slot = ev.isCursorClick() ? ev.getSourceSlot() : ev.getTargetSlot();

        Server.getInstance()
                .getScheduler()
                .scheduleDelayedTask(
                        PrizesPlugin.getInstance(),
                        () -> {
                            MainPrizesEditorMenu.updateSlot(
                                    currentSessionMenu.getInventoryMenu(),
                                    viewer -> ((EmptyPrizeButton) button).isShowing() ? button.toNukkitItem(viewer) : Item.AIR,
                                    slot
                            );

                            source.getCursorInventory().setItem(0, button.toNukkitItem(source));
                            },
                        3
                );

        if (ev.isCursorClick()) return;

        button.setSlot(slot);

        ((EmptyPrizeButton) button).getPrize().setSlot(slot);

        Server.getInstance()
                .getScheduler()
                .scheduleDelayedTask(
                        PrizesPlugin.getInstance(),
                        () -> source.getCursorInventory().clearAll(),
                        3
                );

        EditorRegistry.getInstance()
                .getPreviewPrizeMenu()
                .adjustIntern();
    }
}
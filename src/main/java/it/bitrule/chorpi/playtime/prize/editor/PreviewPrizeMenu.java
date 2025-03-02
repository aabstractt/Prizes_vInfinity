package it.bitrule.chorpi.playtime.prize.editor;

import cn.nukkit.inventory.fake.FakeInventoryType;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.chorpi.playtime.prize.editor.button.EmptyPlayTimeButton;
import it.bitrule.chorpi.playtime.prize.editor.button.MainPrizeButton;
import it.bitrule.chorpi.playtime.registry.PrizesRegistry;
import it.bitrule.chorpi.utils.ServerUtils;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.impl.EmptyButton;
import it.bitrule.menuapi.object.inventory.InventoryMenu;

import java.util.function.BiFunction;

public final class PreviewPrizeMenu extends InventoryMenu {

    public PreviewPrizeMenu() {
        super(FakeInventoryType.DOUBLE_CHEST, TextFormat.YELLOW + "PlayTime rewards");
    }

    public void adjustIntern() {
        this.refresh(() -> PreviewPrizeMenu.adjustIntern(this, (prize, slot) -> new MainPrizeButton(slot, prize)));
    }

    public void tick() {
        for (Button button : this.getButtons()) {
            if (button instanceof EmptyButton) continue;

            MainPrizesEditorMenu.updateSlot(
                    this,
                    button::toNukkitItem,
                    button.getSlot()
            );
        }
    }

    /**
     * Applies the adjustments to the inventory.
     * Both GUIs use the same adjustments.
     *
     * @param inventoryMenu the inventory to adjust
     * @param buttonSupplier the button supplier
     */
    public static void adjustIntern(InventoryMenu inventoryMenu, BiFunction<Prize, Integer, Button> buttonSupplier) {
        inventoryMenu.addButton(Button.empty(
                MainPrizesEditorMenu.glass(),
                0
        ));
        inventoryMenu.addButton(Button.empty(
                MainPrizesEditorMenu.glass(),
                1
        ));

        inventoryMenu.addButton(Button.empty(
                MainPrizesEditorMenu.glass(),
                7
        ));

        inventoryMenu.addButton(Button.empty(
                MainPrizesEditorMenu.glass(),
                8
        ));
        inventoryMenu.addButton(Button.empty(
                MainPrizesEditorMenu.glass(),
                9
        ));

        inventoryMenu.addButton(Button.empty(
                MainPrizesEditorMenu.glass(),
                ServerUtils.getSlotAtRow(1, 8)
        ));

        inventoryMenu.addButton(Button.empty(
                MainPrizesEditorMenu.glass(),
                ServerUtils.getSlotAtRow(4, 0)
        ));
        inventoryMenu.addButton(Button.empty(
                MainPrizesEditorMenu.glass(),
                ServerUtils.getSlotAtRow(4, 8)
        ));

        inventoryMenu.addButton(Button.empty(
                MainPrizesEditorMenu.glass(),
                ServerUtils.getSlotAtRow(5, 0)
        ));
        inventoryMenu.addButton(Button.empty(
                MainPrizesEditorMenu.glass(),
                ServerUtils.getSlotAtRow(5, 1)
        ));

        inventoryMenu.addButton(Button.empty(
                MainPrizesEditorMenu.glass(),
                ServerUtils.getSlotAtRow(5, 7)
        ));
        inventoryMenu.addButton(Button.empty(
                MainPrizesEditorMenu.glass(),
                ServerUtils.getSlotAtRow(5, 8)
        ));

        inventoryMenu.addButton(new EmptyPlayTimeButton());

        int slot = 10;
        for (Prize prize : PrizesRegistry.getInstance().getAll()) {
            int sourceSlot = prize.getSlot();
            if (sourceSlot != -1) slot = sourceSlot;

            while (inventoryMenu.getButtonBySlot(slot) != null) {
                slot++;
            }

            inventoryMenu.addButton(buttonSupplier.apply(prize, slot));
        }
    }
}
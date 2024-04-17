package it.bitrule.chorpi.playtime.prize.editor;

import cn.nukkit.inventory.InventoryType;
import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.chorpi.playtime.prize.editor.button.EditorPrizesButton;
import it.bitrule.chorpi.playtime.registry.PrizesRegistry;
import it.bitrule.menuapi.object.inventory.InventoryMenu;

import java.util.concurrent.atomic.AtomicInteger;

public final class MainPrizesEditorMenu extends InventoryMenu {

    public MainPrizesEditorMenu() {
        super(InventoryType.DOUBLE_CHEST, "Prizes Editor");
    }

    /**
     * Refresh the inventory and after that update the buttons
     * Usually used when the server load
     * Or when the prizes registry is modified
     * Like when a prize is added or removed
     */
    public void update() {
        AtomicInteger slotCounter = new AtomicInteger(0);

        this.refresh(() -> {
            for (Prize prize : PrizesRegistry.getInstance().getAll()) {
                this.addButton(new EditorPrizesButton(slotCounter.getAndIncrement(), prize));
            }
        });
    }
}
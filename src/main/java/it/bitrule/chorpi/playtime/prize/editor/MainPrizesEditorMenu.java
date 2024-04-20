package it.bitrule.chorpi.playtime.prize.editor;

import cn.nukkit.Player;
import cn.nukkit.block.BlockID;
import cn.nukkit.inventory.Inventory;
import cn.nukkit.inventory.InventoryType;
import cn.nukkit.inventory.PlayerInventory;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemDye;
import cn.nukkit.item.enchantment.Enchantment;
import cn.nukkit.utils.DyeColor;
import cn.nukkit.utils.TextFormat;
import com.nukkitx.fakeinventories.inventory.FakeInventory;
import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.chorpi.playtime.prize.editor.button.EditPreviewButton;
import it.bitrule.chorpi.playtime.prize.editor.button.EditorPrizesButton;
import it.bitrule.chorpi.playtime.registry.EditorRegistry;
import it.bitrule.chorpi.playtime.registry.PrizesRegistry;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.inventory.InventoryClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import lombok.NonNull;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

public final class MainPrizesEditorMenu extends InventoryMenu implements InventoryClickable {

    public MainPrizesEditorMenu() {
        super(InventoryType.DOUBLE_CHEST, "Prizes Editor");
    }

    /**
     * Refresh the inventory and after that update the buttons
     * Usually used when the server load
     * Or when the prizes registry is modified
     * Like when a prize is added or removed
     */
    public void adjustIntern() {
        AtomicInteger slotCounter = new AtomicInteger(0);

        this.refresh(() -> {
            InventoryMenu.surroundInventory(
                    this,
                    glass()
            );

            for (Prize prize : PrizesRegistry.getInstance().getAll()) {
                while (this.getButtonBySlot(slotCounter.get()) != null) slotCounter.incrementAndGet();

                this.addButton(new EditorPrizesButton(slotCounter.getAndIncrement(), prize));
            }

            this.addButton(new EditPreviewButton(49));
        });
    }

    @Override
    public void onInventoryClickEvent(@NonNull InventoryClickEvent ev) {
        if (!ev.getClick().isShiftClick()) return;

        Player source = ev.getPlayer();
        if (!source.hasPermission("prizes.editor")) {
            ev.setCancelled();

            return;
        }

        if (!source.isOnline()) {
            throw new IllegalStateException("Player is not online");
        }

        Inventory sourceInventory = ev.getSourceInventory();
        Inventory targetInventory = ev.getTargetInventory();

        if (!(sourceInventory instanceof PlayerInventory) || !(targetInventory instanceof FakeInventory)) {
            ev.setCancelled();

            return;
        }

        PrizesRegistry.getInstance().registerNewPrize(new Prize(
                UUID.randomUUID(),
                new ItemDye(DyeColor.GRAY),
                ev.getSourceItem(),
                new ItemDye(DyeColor.RED)
        ));

        this.adjustIntern();
        EditorRegistry.getInstance().getPreviewPrizeEditorMenu().adjustIntern();

        source.sendMessage(TextFormat.GREEN + "Prize added successfully");
    }

    public static void updateSlot(@NonNull InventoryMenu inventoryMenu, @NonNull Function<Player, Item> item, int slot) {
        iterateViewers(
                inventoryMenu,
                inventorySession -> {
                    Player player = inventorySession.toPlayer();
                    if (player == null) return;

                    Button.setLiteralItem(
                            inventorySession.getInventory(),
                            slot,
                            item.apply(player)
                    );
                }
        );
    }

    public static @NonNull Item glass() {
        Item item = Item.get(BlockID.STAINED_GLASS_PANE, DyeColor.GREEN.getWoolData())
                .setCustomName(TextFormat.RED.toString());
        item.addEnchantment(Enchantment.getEnchantment(Enchantment.ID_FIRE_ASPECT));

        return item;
    }
}
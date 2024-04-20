package it.bitrule.chorpi.playtime.prize.editor;

import cn.nukkit.Player;
import cn.nukkit.inventory.Inventory;
import cn.nukkit.inventory.InventoryType;
import cn.nukkit.inventory.PlayerInventory;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemDye;
import cn.nukkit.utils.DyeColor;
import cn.nukkit.utils.TextFormat;
import com.nukkitx.fakeinventories.inventory.FakeInventory;
import it.bitrule.chorpi.playtime.TranslationKeys;
import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.chorpi.playtime.prize.editor.button.EditorPrizesButton;
import it.bitrule.chorpi.playtime.registry.PrizesRegistry;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.input.InputWrapper;
import it.bitrule.menuapi.object.inventory.InventoryClickable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import lombok.NonNull;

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
            for (Prize prize : PrizesRegistry.getInstance().getAll()) {
                this.addButton(new EditorPrizesButton(slotCounter.getAndIncrement(), prize));
            }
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

        InputWrapper.listenInput(
                ev.getPlayer(),
                TranslationKeys.EDITOR_PROMPT_INPUT.build("Insert the prize name"),
                inputHandler -> {
                    String textRaw = inputHandler.getTextRaw().trim();
                    if (textRaw.isEmpty()) {
                        source.sendMessage(TextFormat.RED + "The prize name cannot be empty");

                        return false;
                    }

                    if (textRaw.equals("cancel")) {
                        source.sendMessage(TextFormat.RED + "Operation canceled");

                        return true;
                    }

                    if (PrizesRegistry.getInstance().getUnsafePrize(textRaw).isPresent()) {
                        source.sendMessage(TextFormat.RED + "The prize already exists");

                        return false;
                    }

                    PrizesRegistry.getInstance().registerNewPrize(new Prize(
                            textRaw,
                            ev.getSourceItem(),
                            new ItemDye(DyeColor.RED)
                    ));

                    this.adjustIntern();

                    source.sendMessage(TextFormat.GREEN + "Prize added successfully");

                    return true;
                }
        );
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
}
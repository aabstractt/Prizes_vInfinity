package it.bitrule.chorpi.playtime.prize.editor;

import cn.nukkit.Player;
import cn.nukkit.inventory.fake.FakeInventoryType;
import cn.nukkit.item.ItemBed;
import it.bitrule.chorpi.playtime.prize.editor.button.options.*;
import it.bitrule.chorpi.playtime.registry.EditorRegistry;
import it.bitrule.menuapi.object.buttons.impl.BackButton;
import it.bitrule.menuapi.object.input.InputWrapper;
import it.bitrule.menuapi.object.inventory.InventoryClosable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import lombok.NonNull;

public final class OptionsPrizeEditorMenu extends InventoryMenu implements InventoryClosable {

    public OptionsPrizeEditorMenu() {
        super(FakeInventoryType.DOUBLE_CHEST, "Prizes Editor");
    }

    public void adjustIntern() {


        InventoryMenu.surroundInventory(
                this,
                MainPrizesEditorMenu.glass()
        );

        this.addButton(new ItemRepresentativeLockedOptionButton(21));
        this.addButton(new ItemRepresentativeUnlockedOptionButton(22));
        this.addButton(new ItemRepresentativeClaimedOptionButton(23));

        this.addButton(new DisplayNameOptionButton(30));
        this.addButton(new PlayTimeOptionButton(31));
        this.addButton(new CommandsOptionButton(32));

        this.addButton(new BackButton(
                49,
                new ItemBed(14),
                player -> {
                    EditorRegistry.getInstance().endEditingPrize(player.getLoginChainData().getXUID());
                    EditorRegistry.getInstance().getMainPrizesEditorMenu().open(player, 1);
                }
        ));
    }

    @Override
    public void onClose(@NonNull Player source, @NonNull MenuViewer viewer, boolean literal) {
        if (InputWrapper.hasPendingInput(source)) return;

        EditorRegistry.getInstance().endEditingPrize(source.getLoginChainData().getXUID());
        CommandsOptionButton.PLAYERS_EDITING_COMMANDS_LINE.remove(source.getLoginChainData().getXUID());
    }
}
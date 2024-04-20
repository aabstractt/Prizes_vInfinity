package it.bitrule.chorpi.playtime.prize.editor;

import cn.nukkit.Player;
import cn.nukkit.inventory.InventoryType;
import it.bitrule.chorpi.playtime.prize.editor.button.options.CommandsOptionButton;
import it.bitrule.chorpi.playtime.prize.editor.button.options.DisplayNameOptionButton;
import it.bitrule.chorpi.playtime.prize.editor.button.options.ItemClaimedOptionButton;
import it.bitrule.chorpi.playtime.prize.editor.button.options.PlayTimeOptionButton;
import it.bitrule.chorpi.playtime.registry.EditorRegistry;
import it.bitrule.menuapi.object.input.InputWrapper;
import it.bitrule.menuapi.object.inventory.InventoryClosable;
import it.bitrule.menuapi.object.inventory.InventoryMenu;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import lombok.NonNull;

public final class OptionsPrizeEditorMenu extends InventoryMenu implements InventoryClosable {

    public OptionsPrizeEditorMenu() {
        super(InventoryType.DOUBLE_CHEST, "Prizes Editor");
    }

    public void adjustIntern() {
        this.addButton(new ItemClaimedOptionButton(22));

        this.addButton(new DisplayNameOptionButton(30));
        this.addButton(new PlayTimeOptionButton(31));
        this.addButton(new CommandsOptionButton(32));
    }

    @Override
    public void onClose(@NonNull Player source, @NonNull MenuViewer viewer, boolean literal) {
        if (InputWrapper.hasPendingInput(source)) return;

        EditorRegistry.getInstance().endEditingPrize(source.getLoginChainData().getXUID());
        CommandsOptionButton.PLAYERS_EDITING_COMMANDS_LINE.remove(source.getLoginChainData().getXUID());
    }
}
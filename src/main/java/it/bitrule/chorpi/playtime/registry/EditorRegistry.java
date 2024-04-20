package it.bitrule.chorpi.playtime.registry;

import cn.nukkit.Server;
import it.bitrule.chorpi.playtime.PrizesPlugin;
import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.chorpi.playtime.prize.editor.MainPrizesEditorMenu;
import it.bitrule.chorpi.playtime.prize.editor.OptionsPrizeEditorMenu;
import it.bitrule.chorpi.playtime.prize.editor.PreviewPrizeEditorMenu;
import it.bitrule.chorpi.playtime.prize.editor.PreviewPrizeMenu;
import lombok.Getter;
import lombok.NonNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class EditorRegistry {

    @Getter private final static @NonNull EditorRegistry instance = new EditorRegistry();

    /**
     * The prizes that are currently being edited
     * Key: the player identifier
     * Value: the prize name
     */
    private final @NonNull Map<String, UUID> prizesEditing = new HashMap<>();
    /**
     * The main prizes editor menu
     */
    @Getter private final @NonNull MainPrizesEditorMenu mainPrizesEditorMenu = new MainPrizesEditorMenu();
    /**
     * The options prize editor menu
     */
    @Getter private final @NonNull OptionsPrizeEditorMenu optionsPrizeEditorMenu = new OptionsPrizeEditorMenu();
    /**
     * The preview prize editor menu
     */
    @Getter private final @NonNull PreviewPrizeEditorMenu previewPrizeEditorMenu = new PreviewPrizeEditorMenu();

    @Getter private final @NonNull PreviewPrizeMenu previewPrizeMenu = new PreviewPrizeMenu();

    /**
     * Adjust the internal state of the editor registry
     */
    public void adjustIntern(boolean firstTime) {
        this.mainPrizesEditorMenu.adjustIntern();
        this.optionsPrizeEditorMenu.adjustIntern();
        this.previewPrizeEditorMenu.adjustIntern();
        this.previewPrizeMenu.adjustIntern();

        if (!firstTime) return;

        Server.getInstance()
                .getScheduler()
                .scheduleRepeatingTask(
                        PrizesPlugin.getInstance(),
                        this.previewPrizeMenu::tick,
                        20
                );
    }

    /**
     * Register the editing of a prize
     *
     * @param sourceXuid the player identifier
     * @param prizeIdentifier the prize identifier
     */
    public void registerEditingPrize(@NonNull String sourceXuid, @NonNull UUID prizeIdentifier) {
        this.prizesEditing.put(sourceXuid, prizeIdentifier);
    }

    /**
     * End the editing of a prize
     *
     * @param sourceXuid the player identifier
     */
    public void endEditingPrize(@NonNull String sourceXuid) {
        this.prizesEditing.remove(sourceXuid);
    }

    /**
     * Get the editing prize of a player
     *
     * @param sourceXuid the player identifier
     * @return the prize
     */
    public @NonNull Optional<Prize> getUnsafeEditingPrize(@NonNull String sourceXuid) {
        return Optional.ofNullable(this.prizesEditing.get(sourceXuid))
                .flatMap(prizeIdentifier -> PrizesRegistry.getInstance().getUnsafePrize(prizeIdentifier));
    }
}
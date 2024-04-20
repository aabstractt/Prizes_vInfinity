package it.bitrule.chorpi.playtime.registry;

import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.chorpi.playtime.prize.editor.MainPrizesEditorMenu;
import it.bitrule.chorpi.playtime.prize.editor.OptionsPrizeEditorMenu;
import lombok.Getter;
import lombok.NonNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class EditorRegistry {

    @Getter private final static @NonNull EditorRegistry instance = new EditorRegistry();

    /**
     * The prizes that are currently being edited
     * Key: the player identifier
     * Value: the prize name
     */
    private final @NonNull Map<String, String> prizesEditing = new HashMap<>();
    /**
     * The main prizes editor menu
     */
    @Getter private final @NonNull MainPrizesEditorMenu mainPrizesEditorMenu = new MainPrizesEditorMenu();
    /**
     * The options prize editor menu
     */
    @Getter private final @NonNull OptionsPrizeEditorMenu optionsPrizeEditorMenu = new OptionsPrizeEditorMenu();

    /**
     * Adjust the internal state of the editor registry
     */
    public void adjustIntern() {
        this.mainPrizesEditorMenu.adjustIntern();
        this.optionsPrizeEditorMenu.adjustIntern();
    }

    /**
     * Register the editing of a prize
     *
     * @param sourceXuid the player identifier
     * @param prizeName the prize name
     */
    public void registerEditingPrize(@NonNull String sourceXuid, @NonNull String prizeName) {
        this.prizesEditing.put(sourceXuid, prizeName);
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
                .flatMap(prizeName -> PrizesRegistry.getInstance().getUnsafePrize(prizeName));
    }
}
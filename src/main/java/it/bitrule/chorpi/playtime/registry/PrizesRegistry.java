package it.bitrule.chorpi.playtime.registry;

import it.bitrule.chorpi.playtime.PrizesPlugin;
import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.chorpi.playtime.prize.editor.MainPrizesEditorMenu;
import lombok.Getter;
import lombok.NonNull;

import java.util.*;

public final class PrizesRegistry {

    @Getter private final static @NonNull PrizesRegistry instance = new PrizesRegistry();

    private final @NonNull Map<String, Prize> prizes = new HashMap<>();

    private final @NonNull MainPrizesEditorMenu mainPrizesEditorMenu = new MainPrizesEditorMenu();

    public void loadAll(PrizesPlugin plugin) {
        this.mainPrizesEditorMenu.update();
    }

    /**
     * Register a new prize into the registry
     *
     * @param prize the prize to register
     */
    public void registerNewPrize(@NonNull Prize prize) {
        this.prizes.put(prize.getName().toLowerCase(), prize);
    }

    /**
     * Get a prize by name
     *
     * @param name the name of the prize
     * @return the prize
     */
    public @NonNull Optional<Prize> getUnsafePrize(@NonNull String name) {
        return Optional.ofNullable(this.prizes.get(name));
    }

    /**
     * Get all prizes
     *
     * @return all prizes
     */
    public @NonNull Collection<Prize> getAll() {
        return Collections.unmodifiableCollection(this.prizes.values());
    }
}
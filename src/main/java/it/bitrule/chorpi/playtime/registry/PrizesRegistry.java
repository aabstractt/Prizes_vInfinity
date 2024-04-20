package it.bitrule.chorpi.playtime.registry;

import cn.nukkit.item.Item;
import cn.nukkit.utils.Config;
import cn.nukkit.utils.ConfigSection;
import it.bitrule.chorpi.playtime.PrizesPlugin;
import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.chorpi.playtime.prize.editor.MainPrizesEditorMenu;
import lombok.Getter;
import lombok.NonNull;

import java.io.File;
import java.util.*;

public final class PrizesRegistry {

    @Getter private final static @NonNull PrizesRegistry instance = new PrizesRegistry();

    private final @NonNull Map<String, Prize> prizes = new HashMap<>();

    private final @NonNull MainPrizesEditorMenu mainPrizesEditorMenu = new MainPrizesEditorMenu();

    public void loadAll(PrizesPlugin plugin) {
        Config config = new Config(new File(plugin.getDataFolder(), "prizes.yml"), Config.YAML);

        for (String key : config.getKeys(false)) {
            ConfigSection section = config.getSection(key);
            if (section == null) continue;

            Prize prize = new Prize(
                    key,
                    Item.get(section.getInt("item.id"), section.getInt("item.meta"), 1)
            );
            prize.getCommands().addAll(section.getStringList("commands"));

            prize.setSlot(section.getInt("slot", -1));
            prize.setSecondsNeeded(section.getLong("seconds-needed", -1L));

            this.prizes.put(key.toLowerCase(), prize);
        }

        this.mainPrizesEditorMenu.update();
    }

    public void saveAll() {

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
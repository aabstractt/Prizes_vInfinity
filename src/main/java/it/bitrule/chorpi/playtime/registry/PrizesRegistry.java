package it.bitrule.chorpi.playtime.registry;

import cn.nukkit.item.Item;
import cn.nukkit.utils.Config;
import cn.nukkit.utils.ConfigSection;
import cn.nukkit.utils.TextFormat;
import com.google.common.collect.ImmutableMap;
import it.bitrule.chorpi.playtime.PrizesPlugin;
import it.bitrule.chorpi.playtime.prize.Prize;
import lombok.Getter;
import lombok.NonNull;

import java.io.File;
import java.util.*;

public final class PrizesRegistry {

    @Getter private final static @NonNull PrizesRegistry instance = new PrizesRegistry();

    /**
     * The prizes registry
     * Key: the prize name
     * Value: the prize
     */
    private final @NonNull Map<String, Prize> prizes = new HashMap<>();

    public void loadAll(PrizesPlugin plugin) {
        Config config = new Config(new File(plugin.getDataFolder(), "prizes.yml"), Config.YAML);

        for (String key : config.getKeys(false)) {
            ConfigSection section = config.getSection(key);
            if (section == null) continue;

            Prize prize = new Prize(
                    key,
                    Item.get(
                            section.getInt("representative-item.id"),
                            section.getInt("representative-item.meta"),
                            1
                    ),
                    Item.get(
                            section.getInt("claimed-representative-item.id"),
                            section.getInt("claimed-representative-item.meta"),
                            1
                    )
            );
            prize.getCommands().addAll(section.getStringList("commands"));

            prize.setSlot(section.getInt("slot", -1));
            prize.setSecondsNeeded(section.getLong("seconds-needed", -1L));

            String displayName = section.getString("display-name");
            if (displayName != null && !displayName.isEmpty()) {
                prize.setDisplayName(TextFormat.colorize(displayName));
            }

            this.prizes.put(key.toLowerCase(), prize);
        }
    }

    /**
     * Save all prizes
     */
    public void saveAll() {
        Config config = new Config(new File(PrizesPlugin.getInstance().getDataFolder(), "prizes.yml"), Config.YAML);

        for (Prize prize : this.prizes.values()) {
            config.set(prize.getName(), ImmutableMap.<String, Object>builder()
                    .put("commands", prize.getCommands())
                    .put("slot", prize.getSlot())
                    .put("seconds-needed", prize.getSecondsNeeded())
                    .put("display-name", Objects.requireNonNull(prize.getDisplayName(), ""))
                    .put("representative-item", ImmutableMap.<String, Object>builder()
                            .put("id", prize.getRepresentativeItem().getId())
                            .put("meta", prize.getRepresentativeItem().getDamage())
                            .build()
                    )
                    .put("claimed-representative-item", ImmutableMap.<String, Object>builder()
                            .put("id", prize.getClaimedRepresentativeItem().getId())
                            .put("meta", prize.getClaimedRepresentativeItem().getDamage())
                            .build()
                    )
                    .build()
            );
            config.save();
        }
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
     * Unregister a prize from the registry
     * and save the changes
     *
     * @param name the name of the prize
     */
    public void unregisterPrize(@NonNull String name) {
        if (this.prizes.remove(name) == null) {
            throw new IllegalArgumentException("Prize not found");
        }

        Config config = new Config(new File(PrizesPlugin.getInstance().getDataFolder(), "prizes.yml"), Config.YAML);

        config.remove(name);
        config.save();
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
package it.bitrule.chorpi.playtime.registry;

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
    private final @NonNull Map<UUID, Prize> prizes = new HashMap<>();

    public void loadAll(PrizesPlugin plugin) {
        Config config = new Config(new File(plugin.getDataFolder(), "prizes.yml"), Config.YAML);

        for (String key : config.getKeys(false)) {
            ConfigSection mainSection = config.getSection(key);
            if (mainSection == null) continue;

            ConfigSection representativeItemSection = mainSection.getSection("representative-item");
            if (representativeItemSection == null) continue;

            Prize prize = new Prize(
                    UUID.fromString(key),
                    Prize.readItem(representativeItemSection.getSection("locked")),
                    Prize.readItem(representativeItemSection.getSection("unlocked")),
                    Prize.readItem(representativeItemSection.getSection("claimed"))
            );
            prize.getCommands().addAll(mainSection.getStringList("commands"));

            prize.setSlot(mainSection.getInt("slot", -1));
            prize.setSecondsNeeded(mainSection.getLong("seconds-needed", -1L));

            String displayName = mainSection.getString("display-name");
            if (displayName != null && !displayName.isEmpty()) {
                prize.setDisplayName(TextFormat.colorize(displayName));
            }

            this.prizes.put(prize.getIdentifier(), prize);
        }
    }

    /**
     * Save all prizes
     */
    public void saveAll() {
        Config config = new Config(new File(PrizesPlugin.getInstance().getDataFolder(), "prizes.yml"), Config.YAML);

        for (Prize prize : this.prizes.values()) {
            config.set(prize.getIdentifier().toString(), ImmutableMap.<String, Object>builder()
                    .put("commands", prize.getCommands())
                    .put("slot", prize.getSlot())
                    .put("seconds-needed", prize.getSecondsNeeded())
                    .put("display-name", Objects.requireNonNullElse(prize.getDisplayName(), ""))
                    .put("representative-item", ImmutableMap.<String, Object>builder()
                            .put("locked", Prize.writeItem(prize.getRepresentativeLockedItem()))
                            .put("unlocked", Prize.writeItem(prize.getRepresentativeUnlockedItem()))
                            .put("claimed", Prize.writeItem(prize.getRepresentativeClaimedItem()))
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
        this.prizes.put(prize.getIdentifier(), prize);
    }

    /**
     * Unregister a prize from the registry
     * and save the changes
     *
     * @param identifier the identifier of the prize
     */
    public void unregisterPrize(@NonNull UUID identifier) {
        if (this.prizes.remove(identifier) == null) {
            throw new IllegalArgumentException("Prize not found");
        }

        Config config = new Config(new File(PrizesPlugin.getInstance().getDataFolder(), "prizes.yml"), Config.YAML);

        config.remove(identifier.toString());
        config.save();
    }

    /**
     * Get a prize by identifier
     *
     * @param identifier the identifier of the prize
     * @return the prize
     */
    public @NonNull Optional<Prize> getUnsafePrize(@NonNull UUID identifier) {
        return Optional.ofNullable(this.prizes.get(identifier));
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
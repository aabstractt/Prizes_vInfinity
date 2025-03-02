package it.bitrule.chorpi.playtime.prize;

import cn.nukkit.item.Item;
import cn.nukkit.item.enchantment.Enchantment;
import com.google.common.collect.ImmutableMap;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.Nullable;

import java.util.*;

@RequiredArgsConstructor @Data
public final class Prize {

    /**
     * The name of the prize
     */
    private final @NonNull UUID identifier;
    /**
     * The commands to execute when the prize is claimed
     */
    private final @NonNull List<String> commands = new ArrayList<>();
    /**
     * The display name of the prize
     * If null, the name will be used
     * instead of the display name
     * <p>
     * This is shown in the prize menu
     */
    private @Nullable String displayName;

    /**
     * The item that represents the prize
     * When the prize is locked because the player
     * has not played enough
     */
    private @NonNull Item representativeLockedItem;
    /**
     * The item that represents the prize
     * When the prize is unlocked but not claimed
     */
    private @NonNull Item representativeUnlockedItem;
    /**
     * The item that represents the prize
     * When the prize is claimed
     */
    private @NonNull Item representativeClaimedItem;

    /**
     * The slot where the prize is located
     * into the prize menu
     */
    private int slot = -1;
    /**
     * Seconds needed to claim the prize
     */
    private long secondsNeeded = -1L;

    /**
     * Write the item to a map
     *
     * @param item the item
     * @return the map
     */
    public static @NonNull Map<String, Object> writeItem(@NonNull Item item) {
        return ImmutableMap.<String, Object>builder()
                .put("id", item.getId())
                .put("meta", item.getDamage())
                .put("enchantments", Arrays.stream(item.getEnchantments())
                        .map(enchantment -> ImmutableMap.<String, Object>builder()
                                .put("id", enchantment.getId())
                                .put("level", enchantment.getLevel())
                                .build()
                        )
                        .collect(ArrayList::new, ArrayList::add, ArrayList::addAll)
                )
                .build();
    }

    /**
     * Read the item from a map
     *
     * @param map the map
     * @return the item
     */
    public static @NonNull Item readItem(@NonNull Map<String, Object> map) {
        Item item = Item.get((String) map.get("id"), (int) map.get("meta"));

        List<Map<String, Object>> enchantments = (List<Map<String, Object>>) map.get("enchantments");
        for (Map<String, Object> enchantment : enchantments) {
            item.addEnchantment(Enchantment.getEnchantment((int) enchantment.get("id")).setLevel((int) enchantment.get("level")));
        }

        return item;
    }
}
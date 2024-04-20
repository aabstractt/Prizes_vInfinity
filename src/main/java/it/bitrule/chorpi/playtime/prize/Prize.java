package it.bitrule.chorpi.playtime.prize;

import cn.nukkit.item.Item;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor @Data
public final class Prize {

    /**
     * The name of the prize
     */
    private final @NonNull String name;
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
     * When the prize not claimed
     */
    private @NonNull Item representativeItem;
    /**
     * The item that represents the prize
     * When the prize is claimed
     */
    private @NonNull Item claimedRepresentativeItem;

    /**
     * The slot where the prize is located
     * into the prize menu
     */
    private int slot = -1;
    /**
     * Seconds needed to claim the prize
     */
    private long secondsNeeded = -1L;
}
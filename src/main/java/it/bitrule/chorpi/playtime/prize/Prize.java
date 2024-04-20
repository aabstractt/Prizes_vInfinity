package it.bitrule.chorpi.playtime.prize;

import cn.nukkit.item.Item;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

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
     * The item that represents the prize
     */
    private @NonNull Item representativeItem;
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
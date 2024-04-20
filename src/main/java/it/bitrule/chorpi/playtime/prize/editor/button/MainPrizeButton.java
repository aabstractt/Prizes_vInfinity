package it.bitrule.chorpi.playtime.prize.editor.button;

import cn.nukkit.Player;
import cn.nukkit.Server;
import cn.nukkit.item.Item;
import cn.nukkit.item.ItemEmerald;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.playtime.PrizesPlugin;
import it.bitrule.chorpi.playtime.TranslationKeys;
import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.chorpi.playtime.prize.editor.MainPrizesEditorMenu;
import it.bitrule.chorpi.playtime.prize.editor.PreviewPrizeMenu;
import it.bitrule.chorpi.playtime.profile.PrizeProfile;
import it.bitrule.chorpi.playtime.registry.ProfileRegistry;
import it.bitrule.cyrus.server.event.inventory.InventoryClickEvent;
import it.bitrule.menuapi.object.buttons.Button;
import it.bitrule.menuapi.object.buttons.ButtonClickable;
import it.bitrule.menuapi.object.viewer.MenuViewer;
import it.bitrule.menuapi.object.viewer.SessionMenu;
import it.bitrule.stray.common.utils.date.DateUtils;
import lombok.Data;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor @Data
public final class MainPrizeButton implements Button, ButtonClickable {

    private final int slot;
    private final @NonNull Prize prize;

    @Override
    public @NonNull Item toNukkitItem(@NonNull Player player) {
        PrizeProfile profile = ProfileRegistry.getInstance()
                .getUnsafeProfile(player.getLoginChainData().getXUID())
                .orElse(null);
        if (profile == null) return new ItemEmerald().setCustomName(TextFormat.RESET + TextFormat.RED.toString() + "An error occurred while loading your profile.");

        long secondsPlayed = ProfileRegistry.getInstance()
                .getUnsafeTimestampJoined(profile.getIdentifier())
                .map(profile::getSecondsPlayed)
                .orElse(0L);

        String prizeName = Objects.requireNonNullElse(this.prize.getDisplayName(), this.prize.getIdentifier().toString());
        if (this.prize.getSecondsNeeded() > secondsPlayed) {
            return this.prize.getRepresentativeLockedItem().clone()
                    .setCustomName(TranslationKeys.PRIZE_LOCKED_ITEM_NAME.build(prizeName))
                    .setLore(TranslationKeys.PRIZE_LOCKED_ITEM_LORE.build(
                            DateUtils.parseMillis(this.prize.getSecondsNeeded() * 1000L),
                            DateUtils.parseMillis((this.prize.getSecondsNeeded() - secondsPlayed) * 1000L)
                    ));
        }

        long sinceUnlocked = DateUtils.parseDate(profile.getRewardsClaimed().get(this.prize.getIdentifier()));
        if (sinceUnlocked == -1L) {
            return this.prize.getRepresentativeUnlockedItem().clone()
                    .setCustomName(TranslationKeys.PRIZE_UNLOCKED_ITEM_NAME.build(prizeName))
                    .setLore(TranslationKeys.PRIZE_UNLOCKED_ITEM_LORE.build());
        }

        return this.prize.getRepresentativeClaimedItem().clone()
                .setCustomName(TranslationKeys.PRIZE_CLAIMED_ITEM_NAME.build(prizeName))
                .setLore(TranslationKeys.PRIZE_CLAIMED_ITEM_LORE.build(DateUtils.parseMillis(System.currentTimeMillis() - sinceUnlocked)));
    }

    @Override
    public boolean onClick(@NonNull MenuViewer menuViewer, @NonNull InventoryClickEvent ev) {
        Player source = menuViewer.toPlayer();
        if (source == null || !source.isOnline()) return true;

        SessionMenu currentSessionMenu = menuViewer.getCurrentSessionMenu();
        if (currentSessionMenu == null || !(currentSessionMenu.getInventoryMenu() instanceof PreviewPrizeMenu)) return true;

        PrizeProfile profile = ProfileRegistry.getInstance()
                .getUnsafeProfile(source.getLoginChainData().getXUID())
                .orElse(null);
        if (profile == null) {
            source.kick(TextFormat.RED + "An error occurred while loading your profile.");

            return true;
        }

        long secondsPlayed = ProfileRegistry.getInstance()
                .getUnsafeTimestampJoined(profile.getIdentifier())
                .map(profile::getSecondsPlayed)
                .orElse(0L);
        if (this.prize.getSecondsNeeded() > secondsPlayed) {
            source.sendMessage(TextFormat.RED + "You have not played enough to unlock this prize.");

            return true;
        }

        long sinceUnlocked = DateUtils.parseDate(profile.getRewardsClaimed().get(this.prize.getIdentifier()));
        if (sinceUnlocked != -1L) {
            source.sendMessage(TextFormat.RED + "You have already claimed this prize.");

            return true;
        }

        profile.getRewardsClaimed().put(this.prize.getIdentifier(), DateUtils.now());

        for (String command : this.prize.getCommands()) {
            source.getServer().dispatchCommand(
                    Server.getInstance().getConsoleSender(),
                    command.replaceAll("<player>", source.getName())
            );
        }

        source.sendMessage(TextFormat.GREEN + "Successfully claimed the prize " + Objects.requireNonNullElse(this.prize.getDisplayName(), this.prize.getIdentifier().toString()) + ".");

        Server.getInstance().getScheduler().scheduleDelayedTask(
                PrizesPlugin.getInstance(),
                () -> MainPrizesEditorMenu.updateSlot(
                        currentSessionMenu.getInventoryMenu(),
                        this::toNukkitItem,
                        slot
                ),
                3
        );

        return true;
    }
}
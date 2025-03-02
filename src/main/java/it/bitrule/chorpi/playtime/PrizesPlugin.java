package it.bitrule.chorpi.playtime;

import cn.nukkit.plugin.PluginBase;
import it.bitrule.chorpi.Chorpi;
import it.bitrule.chorpi.playtime.argument.EditorArgument;
import it.bitrule.chorpi.playtime.listener.PlayerJoinListener;
import it.bitrule.chorpi.playtime.listener.PlayerQuitListener;
import it.bitrule.chorpi.playtime.listener.ServerResetListener;
import it.bitrule.chorpi.playtime.profile.PrizeProfile;
import it.bitrule.chorpi.playtime.registry.EditorRegistry;
import it.bitrule.chorpi.playtime.registry.PrizesRegistry;
import it.bitrule.miwiklark.common.Miwiklark;
import it.bitrule.plorex.commands.abstraction.MainCommand;
import it.bitrule.plorex.commands.abstraction.argument.spec.ArgumentSpec;
import it.bitrule.plorex.commands.util.Predicates;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

public final class PrizesPlugin extends PluginBase {

    private static @Nullable PrizesPlugin instance = null;

    public static @NonNull PrizesPlugin getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Plugin not enabled yet");
        }
        return instance;
    }

    @Override
    public void onEnable() {
        instance = this;

        this.saveResource("messages.yml", true);

        TranslationKeys.adjustIntern();

        Miwiklark.addRepository(
                PrizeProfile.class,
                Chorpi.getInstance().getConfig().getString("mongo-dbname"),
                "prizes"
        );

        PrizesRegistry.getInstance().loadAll(this);
        EditorRegistry.getInstance().adjustIntern(true);

        this.getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);
        this.getServer().getPluginManager().registerEvents(new PlayerQuitListener(), this);
        this.getServer().getPluginManager().registerEvents(new ServerResetListener(), this);

        MainCommand mainCommand = new MainCommand(
                "prizes",
                "Prizes command",
                new String[0],
                ArgumentSpec.of(
                        "prizes",
                        Predicates.alwaysTrue()
                )
        );
        mainCommand.registerArgument(new EditorArgument());
        mainCommand.injectSuggestions();

        mainCommand.setDefaultHandler((actor, argument) -> actor.toPlayer().ifPresent(player -> EditorRegistry.getInstance()
                .getPreviewPrizeMenu()
                .open(player, 1)
        ));

        this.getServer().getCommandMap().register("prizes", mainCommand);
    }

    @Override
    public void onDisable() {
        PrizesRegistry.getInstance().saveAll();
    }
}
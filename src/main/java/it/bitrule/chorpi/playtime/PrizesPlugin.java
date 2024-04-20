package it.bitrule.chorpi.playtime;

import cn.nukkit.plugin.PluginBase;
import it.bitrule.chorpi.playtime.listener.PlayerJoinListener;
import it.bitrule.chorpi.playtime.listener.PlayerQuitListener;
import it.bitrule.chorpi.playtime.registry.EditorRegistry;
import it.bitrule.chorpi.playtime.registry.PrizesRegistry;
import lombok.NonNull;

import javax.annotation.Nullable;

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

        TranslationKeys.adjustIntern();

        PrizesRegistry.getInstance().loadAll(this);
        EditorRegistry.getInstance().adjustIntern();

        this.getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);
        this.getServer().getPluginManager().registerEvents(new PlayerQuitListener(), this);
    }
}
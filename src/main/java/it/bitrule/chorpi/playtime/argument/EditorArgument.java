package it.bitrule.chorpi.playtime.argument;

import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.playtime.prize.Prize;
import it.bitrule.chorpi.playtime.registry.EditorRegistry;
import it.bitrule.chorpi.playtime.registry.PrizesRegistry;
import it.bitrule.plorex.commands.abstraction.argument.Argument;
import it.bitrule.plorex.commands.abstraction.argument.spec.ArgumentSpec;
import it.bitrule.plorex.commands.abstraction.argument.spec.PermissionSpec;
import it.bitrule.plorex.commands.actor.CommandActor;
import it.bitrule.plorex.commands.util.Predicates;
import lombok.NonNull;

public final class EditorArgument extends Argument {

    public EditorArgument() {
        super(
                "editor",
                new String[0],
                ArgumentSpec.of(
                        "editor",
                        Predicates.alwaysTrue(),
                        ArgumentSpec.string(
                                "prizes",
                                PrizesRegistry.getInstance().getAll().stream()
                                        .map(Prize::getName)
                                        .toArray(String[]::new)
                        )
                ),
                new PermissionSpec("prizes.editor", "You don't have the permission to edit prizes")
        );
    }

    @Override
    public void execute(@NonNull CommandActor commandActor, @NonNull String s, @NonNull String[] args) {
        commandActor.toPlayer().ifPresentOrElse(
                player -> EditorRegistry.getInstance().getMainPrizesEditorMenu().open(player, 1),
                () -> commandActor.sendMessage(TextFormat.RED + "You must be a player to execute this command")
        );
    }
}
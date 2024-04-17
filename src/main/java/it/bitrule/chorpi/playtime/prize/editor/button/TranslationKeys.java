package it.bitrule.chorpi.playtime.prize.editor.button;

import cn.nukkit.utils.Config;
import cn.nukkit.utils.TextFormat;
import it.bitrule.chorpi.playtime.PrizesPlugin;
import it.bitrule.stray.common.utils.JavaUtils;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.List;

public enum TranslationKeys {

    EDITOR_PRIZE_ITEM_NAME("editor.representative-item.name", "name"),
    EDITOR_PRIZE_ITEM_LORE("editor.representative-item.lore", "lore");

    private static @Nullable Config messagesConfig;

    static {
        reloadMessages();
    }

    private final @NonNull String messageKey;
    private final @NonNull String[] arguments;

    TranslationKeys(@NonNull String messageKey, @NonNull String... arguments) {
        this.messageKey = messageKey;
        this.arguments = arguments;
    }

    public @NonNull String build(@NonNull Object... args) {
        String message = wrapMessage(this.messageKey);
        for (int i = 0; i < this.arguments.length; i++) {
            try {
                message = message.replaceAll("<" + this.arguments[i] + ">", args[i].toString());
            } catch (Exception e) {
                e.printStackTrace(System.out);
            }
        }

        return message;
    }

    public static @NonNull String wrapMessage(@NonNull String messageKey) {
        if (messagesConfig == null) {
            return TextFormat.colorize("&f<Missing key '&a" + messageKey + "&f'>");
        }

        String message = messagesConfig.getString(messageKey);
        if (message.isBlank() || message.isEmpty()) return TextFormat.colorize("&f<Missing key '&a" + messageKey + "&f'>");

        String[] subStrings = JavaUtils.substringsBetween(message, "<!", ">");
        if (subStrings == null) return TextFormat.colorize(message);

        for (String substring : subStrings) {
            message = message.replaceAll("<!" + substring + ">", wrapMessage(substring));
        }

        return TextFormat.colorize(message);
    }

    public static void reloadMessages() {
        messagesConfig = new Config(new File(PrizesPlugin.getInstance().getDataFolder(), "messages.yml"));
    }

    public static @NonNull String wrapCorrectLore(@NonNull List<String> lines, int index) {
        if (lines.isEmpty()) return TextFormat.colorize("&7None");

        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < lines.size(); i++) {
            if (i != 0) stringBuilder.append("\n");

            if (i == index) stringBuilder.append("&7- ");

            stringBuilder.append("&r").append(lines.get(i));
        }

        return TextFormat.colorize(stringBuilder.toString());
    }
}
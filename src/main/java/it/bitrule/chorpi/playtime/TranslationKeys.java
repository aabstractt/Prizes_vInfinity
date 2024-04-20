package it.bitrule.chorpi.playtime;

import cn.nukkit.utils.Config;
import cn.nukkit.utils.TextFormat;
import it.bitrule.stray.common.utils.JavaUtils;
import lombok.NonNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.List;

public enum TranslationKeys {

    EDITOR_PRIZE_ITEM_NAME("editor.representative-item.name", "name"),
    EDITOR_PRIZE_ITEM_LORE("editor.representative-item.lore"),

    EDITOR_OPTION_PRIZE_LOCKED_ITEM_NAME("editor.prize-locked-item.name"),
    EDITOR_OPTION_PRIZE_LOCKED_ITEM_LORE("editor.prize-locked-item.lore"),

    EDITOR_OPTION_PRIZE_UNLOCKED_ITEM_NAME("editor.prize-unlocked-item.name"),
    EDITOR_OPTION_PRIZE_UNLOCKED_ITEM_LORE("editor.prize-unlocked-item.lore"),

    EDITOR_OPTION_PRIZE_CLAIMED_ITEM_NAME("editor.prize-claimed-item.name"),
    EDITOR_OPTION_PRIZE_CLAIMED_ITEM_LORE("editor.prize-claimed-item.lore"),

    EDITOR_OPTION_DISPLAY_NAME_ITEM_NAME("editor.display-name-option-item.name"),
    EDITOR_OPTION_DISPLAY_NAME_ITEM_LORE("editor.display-name-option-item.lore", "current"),

    EDITOR_OPTION_PLAY_TIME_ITEM_NAME("editor.play-time-option-item.name"),
    EDITOR_OPTION_PLAY_TIME_ITEM_LORE("editor.play-time-option-item.lore", "current"),

    EDITOR_OPTION_COMMANDS_ITEM_NAME("editor.commands-option-item.name"),
    EDITOR_OPTION_COMMANDS_ITEM_LORE("editor.commands-option-item.lore", "current"),

    EDITOR_PROMPT_INPUT("editor.prompt_input", "subtitle"),

    PRIZE_LOCKED_ITEM_NAME("prize.locked-item.name", "name"),
    PRIZE_LOCKED_ITEM_LORE("prize.locked-item.lore", "time-needed", "time"),

    PRIZE_UNLOCKED_ITEM_NAME("prize.unlocked-item.name", "name"),
    PRIZE_UNLOCKED_ITEM_LORE("prize.unlocked-item.lore"),

    PRIZE_CLAIMED_ITEM_NAME("prize.claimed-item.name", "name"),
    PRIZE_CLAIMED_ITEM_LORE("prize.claimed-item.lore", "since");

    private static @Nullable Config messagesConfig;

    static {
        adjustIntern();
    }

    /**
     * The message key
     */
    private final @NonNull String messageKey;
    /**
     * The arguments to replace
     */
    private final @NonNull String[] arguments;

    TranslationKeys(@NonNull String messageKey, @NonNull String... arguments) {
        this.messageKey = messageKey;
        this.arguments = arguments;
    }

    /**
     * Build the message with the arguments
     *
     * @param args the arguments
     * @return the built message
     */
    public @NonNull String build(@NonNull Object... args) {
        if (args.length != this.arguments.length) {
            throw new IllegalArgumentException("Invalid number of arguments");
        }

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

    /**
     * Adjust the internal configuration
     * for the messages
     */
    public static void adjustIntern() {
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
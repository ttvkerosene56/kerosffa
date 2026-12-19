package com.keros.ffa.premium;

import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

/** Loads premium.yml (ranks, kits, crates, messages). */
public final class PremiumConfig {
    private final JavaPlugin plugin;
    private YamlConfiguration yaml = new YamlConfiguration();

    public PremiumConfig(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "premium.yml");
        if (!file.exists()) {
            plugin.saveResource("premium.yml", false);
        }
        yaml = YamlConfiguration.loadConfiguration(file);
        InputStream defaults = plugin.getResource("premium.yml");
        if (defaults != null) {
            yaml.setDefaults(YamlConfiguration.loadConfiguration(
                    new InputStreamReader(defaults, StandardCharsets.UTF_8)));
        }
    }

    public YamlConfiguration yaml() {
        return yaml;
    }

    /** Parses & color codes. */
    public Component text(String legacy) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(legacy);
    }

    /** Message with {key} placeholders replaced. pairs = key, value, key, value... */
    public String raw(String key, String... pairs) {
        String message = yaml.getString("messages." + key, key);
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            message = message.replace("{" + pairs[i] + "}", pairs[i + 1]);
        }
        return message;
    }

    public void send(CommandSender to, String key, String... pairs) {
        to.sendMessage(Component.empty().color(NamedTextColor.YELLOW).append(text(raw(key, pairs))));
    }
}

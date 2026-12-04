/*
 * ChestSort - Paper 26.x port
 * Copyright (C) mfnalex / JEFF Media GbR and the ChestSort contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package de.jeff_media.chestsort.compat;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import de.jeff_media.chestsort.ChestSortPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Builds GUI items from a gui.yml section. Supported keys:
 * material, amount, display-name, lore (string or list), base64 (PLAYER_HEAD textures),
 * custom-model-data, damage, enchantments (key: level), prevent-stacking.
 */
@SuppressWarnings("deprecation") // legacy display-name / lore strings keep gui.yml fully backwards compatible
public final class GuiItems {

    private GuiItems() {
    }

    public static ItemStack fromConfigurationSection(@NotNull ConfigurationSection config) {
        String materialName = config.getString("material", "BARRIER").toUpperCase(Locale.ROOT);
        Material material = Material.matchMaterial(materialName);
        if (material == null || !material.isItem()) {
            ChestSortPlugin.getInstance().getLogger().warning("Unknown material in gui.yml (" + config.getCurrentPath() + "): " + materialName);
            material = Material.BARRIER;
        }

        int amount = config.isInt("amount") ? config.getInt("amount") : 1;
        ItemStack item = new ItemStack(material, Math.max(1, amount));

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        if (meta instanceof SkullMeta skullMeta && config.isString("base64")) {
            applyTexture(skullMeta, config.getString("base64"));
        }

        List<String> lore = new ArrayList<>();
        if (config.isString("lore")) {
            lore.add(TextFormat.format(config.getString("lore")));
        } else if (config.isList("lore")) {
            for (String line : config.getStringList("lore")) {
                lore.add(TextFormat.format(line));
            }
        }
        meta.setLore(lore);

        if (config.isSet("display-name")) {
            meta.setDisplayName(TextFormat.format(config.getString("display-name")));
        }

        if (config.isInt("custom-model-data")) {
            meta.setCustomModelData(config.getInt("custom-model-data"));
        }

        ConfigurationSection enchantments = config.getConfigurationSection("enchantments");
        if (enchantments != null) {
            for (String key : enchantments.getKeys(false)) {
                Enchantment enchantment = Registry.ENCHANTMENT.get(NamespacedKey.minecraft(key.toLowerCase(Locale.ROOT)));
                if (enchantment == null) {
                    throw new IllegalArgumentException("Unknown enchantment in gui.yml: " + key);
                }
                meta.addEnchant(enchantment, enchantments.getInt(key, 1), true);
            }
        }

        if (meta instanceof Damageable damageable) {
            damageable.setDamage(config.getInt("damage", 0));
        }

        if (config.getBoolean("prevent-stacking", false)) {
            meta.getPersistentDataContainer().set(new NamespacedKey(ChestSortPlugin.getInstance(), "prevent-stacking"),
                    PersistentDataType.STRING, UUID.randomUUID().toString());
        }

        item.setItemMeta(meta);
        return item;
    }

    private static void applyTexture(SkullMeta meta, String base64) {
        // Stable UUID per texture so identical heads stack and the client can cache the skin
        UUID id = UUID.nameUUIDFromBytes(base64.getBytes(StandardCharsets.UTF_8));
        PlayerProfile profile = Bukkit.createProfile(id);
        profile.setProperty(new ProfileProperty("textures", base64));
        meta.setPlayerProfile(profile);
    }
}

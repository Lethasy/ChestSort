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

import de.jeff_media.chestsort.ChestSortPlugin;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataHolder;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;

/**
 * Stores per-player string values in the player's PersistentDataContainer.
 * <p>
 * Uses the key layout ChestSort has always used ({@code chestsort:<key>}, STRING type),
 * so settings saved by older ChestSort versions are read back unchanged.
 */
public final class PlayerData {

    private PlayerData() {
    }

    private static NamespacedKey key(@NotNull String key) {
        return new NamespacedKey(ChestSortPlugin.getInstance(), key);
    }

    public static String get(@NotNull PersistentDataHolder holder, @NotNull String key, @NotNull String defaultValue) {
        String value = holder.getPersistentDataContainer().get(key(key), PersistentDataType.STRING);
        return value != null ? value : defaultValue;
    }

    public static void set(@NotNull PersistentDataHolder holder, @NotNull String key, @NotNull String value) {
        holder.getPersistentDataContainer().set(key(key), PersistentDataType.STRING, value);
    }

    public static void remove(@NotNull PersistentDataHolder holder, @NotNull String key) {
        PersistentDataContainer pdc = holder.getPersistentDataContainer();
        pdc.remove(key(key));
    }
}

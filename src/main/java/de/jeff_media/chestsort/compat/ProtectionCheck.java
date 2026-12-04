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

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * "Quiet" protection check used when {@code mute-protection-plugins: true}:
 * asks protection plugins directly instead of firing a test event (which would make them
 * send "you can't do that here" messages).
 * <p>
 * WorldGuard is queried through its API. For any other installed protection plugin
 * (Lands, PlotSquared) this returns {@code null}, so the caller falls back to the
 * event-based check: protection is never skipped, the player may just see a message.
 */
public final class ProtectionCheck {

    private ProtectionCheck() {
    }

    /**
     * @return true/false if every installed protection plugin could be asked quietly,
     * or null if the caller must use the event-based check instead.
     */
    public static @Nullable Boolean canBreakQuietly(@NotNull Player player, @NotNull Location location) {
        var pm = Bukkit.getPluginManager();
        if (pm.isPluginEnabled("Lands") || pm.isPluginEnabled("PlotSquared")) {
            return null;
        }
        if (pm.isPluginEnabled("WorldGuard")) {
            try {
                return WorldGuardCheck.canBreak(player, location);
            } catch (Throwable t) {
                // Unknown WorldGuard version: fall back to the event-based check
                return null;
            }
        }
        return true;
    }
}

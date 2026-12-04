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
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns the color syntax used in ChestSort's config.yml / gui.yml into legacy section-sign text.
 * <p>
 * Supported syntax (same as previous ChestSort versions):
 * <ul>
 *     <li>{@code &a}, {@code &l}, ... legacy codes</li>
 *     <li>{@code &&} for a literal ampersand</li>
 *     <li>{@code <#rrggbb>} and {@code &#rrggbb} hex colors</li>
 *     <li>{@code <#rrggbb>text<#/rrggbb>} gradients (text after the gradient keeps the end color)</li>
 *     <li>PlaceholderAPI placeholders, when PlaceholderAPI is installed</li>
 * </ul>
 */
@SuppressWarnings("deprecation") // legacy section-sign strings are what the rest of ChestSort works with
public final class TextFormat {

    private static final String HEX = "([0-9a-fA-F]{6})";
    private static final Pattern GRADIENT = Pattern.compile("<#" + HEX + ">(.*?)<#/" + HEX + ">");
    private static final Pattern XML_HEX = Pattern.compile("<#" + HEX + ">");
    private static final Pattern AMP_HEX = Pattern.compile("&#" + HEX);
    private static final String AMPERSAND_PLACEHOLDER = "\u0000amp\u0000";

    private TextFormat() {
    }

    public static String format(@Nullable String text) {
        if (text == null) return null;
        text = applyPlaceholders(text, null);
        return color(text);
    }

    public static String color(String text) {
        text = text.replace("&&", AMPERSAND_PLACEHOLDER);
        text = applyGradients(text);
        text = replaceHex(text, XML_HEX);
        text = replaceHex(text, AMP_HEX);
        text = ChatColor.translateAlternateColorCodes('&', text);
        return text.replace(AMPERSAND_PLACEHOLDER, "&");
    }

    private static String applyPlaceholders(String text, @Nullable OfflinePlayer player) {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") == null) return text;
        try {
            return me.clip.placeholderapi.PlaceholderAPI.setPlaceholders(player, text);
        } catch (Throwable t) {
            // Never let a broken placeholder expansion break message loading
            return text;
        }
    }

    private static String replaceHex(String text, Pattern pattern) {
        Matcher matcher = pattern.matcher(text);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(out, Matcher.quoteReplacement(hexCode(matcher.group(1))));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    /** "ff8800" -> "&x&f&f&8&8&0&0" (translated to section signs later) */
    private static String hexCode(String hex) {
        StringBuilder sb = new StringBuilder("&x");
        for (char c : hex.toLowerCase().toCharArray()) {
            sb.append('&').append(c);
        }
        return sb.toString();
    }

    private static String applyGradients(String text) {
        Matcher matcher = GRADIENT.matcher(text);
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            String gradient = gradient(matcher.group(2), parseHex(matcher.group(1)), parseHex(matcher.group(3)));
            // Text after the gradient continues in the end color
            String replacement = gradient + "<#" + matcher.group(3) + ">";
            matcher.appendReplacement(out, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    /**
     * Colors every visible character of {@code body} with an interpolated color.
     * Formatting codes inside the body (e.g. {@code &l}) are not counted as visible characters
     * and are re-applied after every color code, because a color code resets formatting.
     */
    private static String gradient(String body, int[] from, int[] to) {
        StringBuilder formats = new StringBuilder();
        StringBuilder visible = new StringBuilder();
        // first pass: count visible characters
        for (int i = 0; i < body.length(); i++) {
            char c = body.charAt(i);
            if (c == '&' && i + 1 < body.length() && isFormatOrReset(body.charAt(i + 1))) {
                i++;
                continue;
            }
            visible.append(c);
        }
        int total = Math.max(1, visible.length() - 1);

        StringBuilder out = new StringBuilder();
        int index = 0;
        for (int i = 0; i < body.length(); i++) {
            char c = body.charAt(i);
            if (c == '&' && i + 1 < body.length() && isFormatOrReset(body.charAt(i + 1))) {
                char code = Character.toLowerCase(body.charAt(i + 1));
                if (code == 'r') {
                    formats.setLength(0);
                } else {
                    formats.append('&').append(code);
                }
                i++;
                continue;
            }
            double ratio = (double) index / total;
            out.append(hexCode(String.format("%02x%02x%02x",
                    lerp(from[0], to[0], ratio), lerp(from[1], to[1], ratio), lerp(from[2], to[2], ratio))));
            out.append(formats);
            out.append(c);
            index++;
        }
        return out.toString();
    }

    private static boolean isFormatOrReset(char c) {
        return "klmnorKLMNOR".indexOf(c) >= 0;
    }

    private static int lerp(int a, int b, double ratio) {
        return (int) Math.round(a + (b - a) * ratio);
    }

    private static int[] parseHex(String hex) {
        int rgb = Integer.parseInt(hex, 16);
        return new int[]{(rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF};
    }
}

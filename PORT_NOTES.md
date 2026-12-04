# ChestSort: Paper 26.3 port ("26.x Rescue")

This branch (`port/paper-26.3`) gets ChestSort 14.2.0 building and running on **Paper 26.3 / Java 25** again. ChestSort is licensed under **GPL-3.0** (see [LICENSE](LICENSE)), and this port is too.

## What was broken

| Problem | Symptom |
|---|---|
| JeffLib's `McVersion` can't parse 26.x version strings such as `26.2` | Plugin fails to enable: `ExceptionInInitializerError at JeffLib.init` ([#216](https://github.com/mfnalex/ChestSort/issues/216), [JeffLib #39](https://github.com/mfnalex/JeffLib/issues/39)) |
| `repo.jeff-media.com` / `hub.jeff-media.com` are offline, and `papermc.io/repo` returns 403 | The project can't be built at all: JeffLib, SpigotUpdateChecker, MorePersistentDataTypes, yaml-commands, InvUnload and folia-api fail to resolve ([#210](https://github.com/mfnalex/ChestSort/issues/210)) |
| Built against spigot-api 1.16.1 / Java 8 | Uses `PotionMeta#getBasePotionData()`, which is deprecated for removal |
| Default category files were rewritten on every start/reload | On Windows, when security software stops the server from modifying existing files, this printed 13 `FileNotFoundException (Access denied)` stack traces per start |

Reproduced on Paper 26.3 build 273: the original 14.2.0 jar fails with `ExceptionInInitializerError at JeffLib.init`, caused by `NumberFormatException: For input string: "build"` in `McVersion.<clinit>`.

## What changed

- **Build:** `paper-api 26.3.build.273-stable`, compiled with `--release 25`. paper-api 26.3 is published for JVM 25, so Java 25 bytecode is the clean target. Repositories were moved to `repo.papermc.io`. Nothing is shaded any more (the jar is ~150 KB).
- **JeffLib removed.** Its helpers were replaced by small classes in `de.jeff_media.chestsort.compat`:
  - `PlayerData`: player settings in the PersistentDataContainer. **Same keys (`chestsort:<name>`, STRING) as before, so existing players keep their settings.**
  - `TextFormat`: `&` codes, `&&`, `<#rrggbb>`, `&#rrggbb`, `<#a>gradients<#/b>` (with `&l` etc. kept inside gradients), and PlaceholderAPI.
  - `GuiItems`: gui.yml items (material, amount, name, lore, base64 heads via Paper's profile API, custom-model-data, damage, enchantments, prevent-stacking).
  - `ProtectionCheck` / `WorldGuardCheck`: the quiet protection check used when `mute-protection-plugins: true`. WorldGuard is asked directly. With Lands or PlotSquared installed it falls back to the event-based check, so protection is never skipped.
- **MorePersistentDataTypes** → native `PersistentDataType.LIST.strings()`.
- **Version detection:** the runtime `>= 1.14.4` check (the cause of the crash) is replaced by a constant, since PDC storage always exists on 26.x.
- **Potions:** `getBasePotionData()` → `getBasePotionType()`. The sort key is unchanged.
- **Default category files** are only written when their content differs from the jar, and a failed write logs one line instead of a stack trace.
- **Removed:** the update checker (its endpoint and the jeff-media repos are gone) and bStats. The bStats ID belongs to the upstream author, so a fork shouldn't report into it. The `check-for-updates` config option is now ignored.

## Known limitations

- ItemsAdder `:emoji:` replacement in messages (a JeffLib extra) isn't reimplemented.
- `api-version` stays `"1.13"`, unchanged from upstream.
- New 26.x items aren't yet listed in the category files, so they sort as "uncategorized", just as in upstream.

## Build

```
mvn clean package
# -> target/ChestSort-14.2.0-paper26.3.jar  (requires JDK 25)
```

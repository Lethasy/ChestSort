# ChestSort

> ## 🔧 Paper 26.3 / Java 25 port (unofficial)
>
> This fork gets ChestSort 14.2.0 running on **Paper 26.3** again. It is not affiliated with the original author, mfnalex / JEFF Media GbR. License: GPL-3.0, same as upstream.
>
> ![In game on Paper 26.3: a messy chest, the /sort settings GUI, then the sorted chest](docs/port/sorting.gif)
>
> *Recorded in game on Paper 26.3 with the ported build.*
>
> ![Before: official 14.2.0 crashes on Paper 26.3](docs/port/before-console.gif)
>
> ![After: the ported build enables and reloads cleanly](docs/port/after-console.gif)
>
> *Console replays rendered from the real server logs.*
>
> **Before:** the official 14.2.0 jar fails to enable on Paper 26.3 (build 273):
> ```
> [ERROR]: Error occurred while enabling ChestSort v14.2.0 (Is it up to date?)
> java.lang.ExceptionInInitializerError
>     at de.jeff_media.chestsort.jefflib.JeffLib.init(JeffLib.java:339)
> Caused by: java.lang.NumberFormatException: For input string: "build"
>     at de.jeff_media.chestsort.jefflib.data.McVersion.<clinit>(McVersion.java:38)
> ```
> It also no longer builds from source, because its Maven repositories are offline.
>
> **After:**
> ```
> [INFO]: [ChestSort] Enabling ChestSort v14.2.0-paper26.3
> [INFO]: Done (31.319s)! For help, type "help"
> [INFO]: ChestSort has been reloaded.
> ```
> Tested in game on Paper 26.3: automatic and hotkey chest sorting, inventory sorting, the `/sort` settings GUI, `/sort reload`, and settings persisting across relogs and restarts. Existing player settings carry over.
>
> **Download:** see [Releases](../../releases). **What changed and why:** [PORT_NOTES.md](PORT_NOTES.md)

1.8 to 1.19.3 compatible Minecraft-/Spigot-Plugin to allow automatic chest and inventory sorting.

## Download & more information

Please see the related topic at spigotmc.org for information regarding the commands, permissions and download links:

https://www.spigotmc.org/resources/1-13-chestsort.59773/

## Maven repository

If you want to use ChestSort as dependency for your own plugin, you can use our public maven repository. More information can be found in the [API documentation](https://github.com/JEFF-Media-GbR/Spigot-ChestSort/blob/master/HOW_TO_USE_API.md).

## Building .jar file

~~To build the .jar file, you will need maven. Also, the CrackShot library is in no public repository, so please create a directory called `lib` and put the latest CrackShot.jar file [(available here)](https://www.spigotmc.org/resources/crackshot-guns.48301/) inside it.~~ (Not required as of ChestSort 9.6.0+)

## API

If you want to use ChestSort's advanced sorting features for your own plugin, you can use the ChestSort API. It provides methods to sort any given inventory, following the rules you have specified in your ChestSort's plugin.yml and the corresponding category files.

More information about the API can be found [HERE](https://github.com/JEFF-Media-GbR/Spigot-ChestSort/blob/master/HOW_TO_USE_API.md).

## Technical stuff

ChestSort takes an instance of org.bukkit.inventory.Inventory and copies the contents. The resulting array is sorted by rules defined in the config.yml. This takes far less than one millisecond for a whole chest. So there should be no problems even on big servers, where hundreds of players are using chests at the same time.
The plugin should cause no lag at all.

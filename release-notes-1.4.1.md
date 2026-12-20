Backport of ImmediatelyFast 1.5.0–1.5.6 fixes to Minecraft 1.19–1.19.2, built against Forge 43.3.8 (compatible with Valhelsia 5).

**Changelog**
* Backported fixes and improvements from ImmediatelyFast 1.5.0 - 1.5.6 (Minecraft 1.20.x) to Minecraft 1.19-1.19.2
* Targeting Forge 43.3.8 (compatible with Valhelsia 5)
* Resource packs with modified core shaders can now declare compatible features (`immediatelyfast.compatible_features` in pack.mcmeta)
* Fixed core shader incompatibility detection logic bug
* Clamp out of bounds shader color in HUD batching
* Fixed font atlas resizing state inconsistency
* Improved compatibility with mods which don't render into the batching buffer while batching
* Fixed potential performance issue with Iris/Oculus
* Fixed villager type, profession and profession level layer render order
* Fixed Cataclysm Phantom Halberds render order
* Fixed rendering issues with Ars Nouveau
* Disabled HUD batching when Draconic Evolution or Multiblocked2 is loaded
* Don't use fast buffer upload for static buffers (fixes OpenGL performance warning on AMD GPUs)
* Fixed config file handle leak
* Fixed exception when closing unused buffers

Tested: Forge 43.3.8 client starts to the main menu without mixin errors. The Fabric jar is built from the same code but was not launched.

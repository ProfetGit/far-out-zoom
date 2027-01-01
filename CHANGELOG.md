# Changelog

## 0.3.4 — 2027-01-01

- Fixed a second copy of your hand and held item showing with Punchy Lite and shaders.
- Fixed the settings screen showing only a blurred game in NeoForge 1.21.1 packs with many on-screen overlays from other mods.

## 0.3.2 — 2026-12-23

- Now runs on Minecraft 26.4.1 (Fabric, NeoForge, Forge).
- New, crisper icon.
- On Minecraft 26.3 this also brings the change from 0.3.1: no more crash report card on the title screen.

## 0.3.1 — 2026-12-10

- Now runs on Minecraft 26.4 (Fabric, NeoForge, Forge).
- No more crash report card on the title screen. The Report bug button in the settings screen stays.

## 0.3.0

- New settings screen: the shared Profet settings screen replaces the plain options page, on every version and loader. Options are grouped (Zoom, Aim, Seeing far), searchable, with a reset arrow on each changed option and four Quick setups (Simple, Default, Scout, Spyglass). It opens from Mod Menu, the NeoForge/Forge config button or the settings key, and has a Report bug button.
- Live previews: hovering an option plays the zoom with your settings (zoom key modes, scroll, speed, springy zoom, overlays, far mobs, haze, rangefinder, zoomed sensitivity). An option that is off shows what vanilla does.
- Now also runs on Minecraft 26.1.2 (Fabric, Quilt, NeoForge, Forge).
- Your settings file is unchanged: the same options keep their values.

## 0.2.11

- Minecraft 1.21.11 Forge no longer logs "Couldn't load mod:far_out_zoom pack metadata". The 1.21.11 Forge file declared a pack format the game rejects. Other versions and loaders are unchanged.

## 0.2.10

- Fixed the rangefinder under water: it named the water around you instead of the block or mob you were zooming in on. It now looks through the water you are in (also lava).

## 0.2.9

- Now also runs on NeoForge and Forge for Minecraft Java 1.21.1 and 1.21.11. Nothing changes on the other versions.

## 0.2.8

- First 26.2 and 26.3 build since 0.2.2: includes the frame-timer zoom animation (0.2.3). Release channel; no other changes.

## 0.2.7

- Now also runs on Minecraft Java 1.20.1 (Fabric, Quilt and Forge). Nothing changes on the other versions.

## 0.2.6

- Fixed a crash when opening Controls on Minecraft Java 1.21.1, 1.21.4 and 1.21.8. Nothing changes on 26.2 and 26.3.

## 0.2.5

- Fixed the mod's textures and text missing on Minecraft Java 1.21.1, 1.21.4 and 1.21.8 (its resource pack metadata was in the 1.21.9 format). Nothing changes on 26.2 and 26.3.

## 0.2.4

- Now also runs on Minecraft Java 1.21.1, 1.21.4, 1.21.8 and 1.21.11 (Fabric). Nothing changes on 26.2 and 26.3.

## 0.2.3

- The zoom animation now runs on Minecraft's frame timer instead of the system clock. It feels the same in play, and screen recorders that capture the game frame by frame now show the zoom at its real speed.

## 0.2.2

- Fixed: with Iris shaders on, the hand no longer stayed in view while zoomed (Iris draws the hand its own way).

## 0.2.1

- Renamed to Far Out Zoom (mod id `far_out_zoom`, config `config/far_out_zoom.json`), so zoom searches find it. Never released as Far Out.

## 0.2.0

- Renamed to Far Out (mod id `far_out`, config `config/far_out.json`). The mod was never released under the old name.
- New icon: the view through the scope, zooming in on a far creeper.

## 0.1.1

- Mod icon: the copper golem in a barrel crow's nest, spyglass out, a zoom bubble on a far creeper (Mod Menu, NeoForge and Forge mod lists).

## 0.1.0

First build.

- Zoom with C: hold (default), toggle, or hybrid (hold for a quick look, tap to stay zoomed).
- Springy zoom on real time: the same feel at any frame rate and any magnification, with a small overshoot that settles. Zooming out is quicker.
- Scroll wheel zooms in and out while zoomed, in steps of sqrt 2 (2x, 2.8x, 4x, 5.7x, 8x ... 64x), with a soft click per step. The hotbar slot doesn't change. Double-tap the key to go back to the starting zoom.
- Steady aim: mouse turns are divided by the magnification, so the view moves the same amount on screen at every zoom. Optional cinematic camera while zoomed.
- Sprinting, Speed and drawing a bow don't change the zoomed view.
- The hand slides out of view and view bobbing fades out while zoomed.
- Far mobs: mobs, players and block entities (signs, chests, banners) stay drawn as far out as the zoom brings them. Vanilla stops drawing a cow at about 68 blocks and a sign at 64.
- Clear haze: distance haze and rain fog thin while zoomed. The fog at the edge of the render distance stays.
- Rangefinder: distance and name of what the crosshair points at, out to the edge of the loaded world ("> 224 m" past it). Entities are named by type.
- With Distant Horizons the zoom reaches its LOD terrain, and the rangefinder measures it too (shown as ≈, from DH's own data).
- Zoom level under the crosshair. Optional vignette or spyglass-scope overlay.
- Vanilla's Save Hotbar Activator is also on C. While they share the key it is paused, because zooming and then pressing a number key in creative would overwrite a saved hotbar. A one-time toast says so.
- Settings screen from Mod Menu (Fabric), the mod list (NeoForge, Forge), or an unbound "Zoom settings" key.
- Client-only. Fabric (and Quilt), NeoForge and Forge, Minecraft 26.2 and 26.3.

# Far Out Zoom guide

**The horizon, up close.**

Far Out Zoom is a client-side mod for **Minecraft Java 26.4.1, 26.4, 26.3, 26.2, 26.1.2, 1.21.11, 1.21.1 and 1.20.1** on **Fabric, Quilt, NeoForge and Forge** (also 1.21.8 and 1.21.4 on Fabric and Quilt; no Quilt on 26.4 and 26.4.1 yet).

## How to use

Hold **C** to zoom in and let go to zoom out. Scroll while zoomed to go further in or back out, from 1.25x to 64x. The next zoom starts where you last scrolled to; double-tap the key to go back to the starting zoom.

C is also vanilla's "Save Hotbar Activator" (creative only). While both share C, Far Out Zoom turns that one off so a zoom never overwrites a saved hotbar. Rebind either in Controls to get it back.

## Features

- **Springy zoom:** glides in with a small overshoot, and smooth at any frame rate.
- **Scroll to zoom:** one clean step per notch.
- **Steady aim:** mouse sensitivity follows the zoom, so tiny movements stay tiny at 32x.
- **Far mobs:** mobs, players, signs, chests and banners stay visible as far as the zoom reaches.
- **Clear haze:** distance haze and rain fog thin out while zoomed.
- **Rangefinder:** the distance and name of what you're looking at, far beyond your reach. With Distant Horizons it reads its terrain too.
- **A clean view:** your hand slides away, and view bobbing, sprinting and a drawn bow don't shake the zoom.

## Settings

Open them from Mod Menu (Fabric and Quilt), the Mods list (NeoForge and Forge), or bind the "Zoom settings" key in Controls. Hover an option to see a live preview of it. Quick setups: Simple, Default, Scout and Spyglass.

- **Zoom:** zoom key (hold, toggle or hybrid), starting zoom, most zoom, scroll to zoom, remember zoom, zoom speed, springy zoom, overlay (none, vignette or spyglass), show zoom level, sounds and their volume.
- **Aim:** zoomed sensitivity, cinematic camera, ignore FOV effects, steady view, hide hand.
- **Seeing far:** far mobs, clear haze, rangefinder.

## Works with

- **Any server**, vanilla servers and Realms included. Nothing to install there.
- **Sodium**, **Iris** shaders and **Distant Horizons**: zoom into its far terrain and measure it, in singleplayer and on servers.
- Use one zoom mod at a time: others on C (Zoomify, Ok Zoomer and so on) would fight over the key.

## Good to know

- Far mobs are only visible as far as the server sends them (its entity range). The zoom can't show what your game doesn't know about.
- The zoom only changes what you see: other players can't tell you're zooming.

## Installation

Put the jar for your loader and Minecraft version in your `mods` folder. Fabric and Quilt don't need Fabric API.

To uninstall, remove the jar. Its settings live in `config/far_out_zoom.json`.

## License

All rights reserved; see [LICENSE](../LICENSE). Use it in any world and on any server, include it in modpacks that credit Profet and link the CurseForge page, and show it in videos. No re-uploading or selling.

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.

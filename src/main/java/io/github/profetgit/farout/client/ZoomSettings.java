package io.github.profetgit.farout.client;

import io.github.profetgit.farout.Config;
import io.github.profetgit.farout.FarOut;
import io.github.profetgit.profetsettings.ModDef;
import io.github.profetgit.profetsettings.ProfetSettings;
import io.github.profetgit.profetsettings.Setting;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;

/** Far Out Zoom's options for the shared Profet screen (tools/ProfetSettings), bound to the same Config fields and file. */
public final class ZoomSettings {
    private ZoomSettings() {
    }

    private static String t(String key) {
        return I18n.get("far_out_zoom." + key);
    }

    public static void register() {
        ProfetSettings.register(FarOut.MOD_ID, ZoomSettings::create);
    }

    public static Screen screen(Screen parent) {
        return ProfetSettings.screen(parent, FarOut.MOD_ID);
    }

    private static Setting bool(String k, Function<Config, Boolean> get, BiConsumer<Config, Boolean> set) {
        return Setting.bool(k, t("setting." + k), t("setting." + k + ".desc"), () -> get.apply(Config.get()), v -> set.accept(Config.get(), v), get.apply(new Config()));
    }

    private static Setting range(String k, int min, int max, Function<Config, Integer> get, BiConsumer<Config, Integer> set) {
        return Setting.range(k, t("setting." + k), t("setting." + k + ".desc"), min, max, () -> get.apply(Config.get()), v -> set.accept(Config.get(), v), get.apply(new Config()));
    }

    private static <E extends Enum<E>> Setting choice(String k, String prefix, E[] values, Function<Config, E> get, BiConsumer<Config, E> set) {
        String[] names = new String[values.length];
        for (int i = 0; i < names.length; i++) names[i] = t(prefix + values[i].name().toLowerCase(Locale.ROOT));
        return Setting.choice(k, t("setting." + k), t("setting." + k + ".desc"), names, () -> get.apply(Config.get()).ordinal(), i -> set.accept(Config.get(), values[i]),
            get.apply(new Config()).ordinal());
    }

    /** Scroll steps are powers of sqrt 2; the sliders move by the same steps. */
    static double notchLevel(int n) {
        return Math.pow(2, n / 2.0);
    }

    static int notchOf(double level) {
        return (int) Math.round(Math.log(level) / Math.log(Math.sqrt(2)));
    }

    static String times(double v) {
        return (v < 10 ? String.format(Locale.ROOT, "%.1f", v) : String.format(Locale.ROOT, "%d", Math.round(v))) + "×";
    }

    public static ModDef create() {
        ModDef m = new ModDef(FarOut.MOD_ID, "Far Out Zoom", "Far Out", ProfetSettings.modVersion(FarOut.MOD_ID), t("tagline"), "far_out_zoom:icon.png")
            .issues("ProfetGit/far-out-zoom");
        m.onChange = Config::save;
        m.group(t("group.zoom"),
            choice("mode", "mode.", Config.Mode.values(), c -> c.mode, (c, v) -> c.mode = v),
            range("defaultZoom", 1, 12, c -> notchOf(c.defaultZoom), (c, v) -> {
                c.defaultZoom = notchLevel(v);
                Zoom.level = Math.min(c.maxZoom, c.defaultZoom);
            }).format(v -> times(notchLevel(v))),
            range("maxZoom", 2, 13, c -> notchOf(c.maxZoom), (c, v) -> c.maxZoom = notchLevel(v)).format(v -> times(notchLevel(v))),
            bool("scrollZoom", c -> c.scrollZoom, (c, v) -> c.scrollZoom = v),
            bool("rememberZoom", c -> c.rememberZoom, (c, v) -> c.rememberZoom = v),
            range("zoomSpeed", 2, 8, c -> Math.round(c.zoomSpeed / 25F), (c, v) -> c.zoomSpeed = v * 25).format(v -> v * 25 + "%"),
            bool("springy", c -> c.springy, (c, v) -> c.springy = v));
        m.group(t("group.aim"),
            range("relativeSensitivity", 0, 15, c -> Math.round(c.relativeSensitivity / 10F), (c, v) -> c.relativeSensitivity = v * 10).format(v -> v * 10 + "%"),
            bool("smoothCamera", c -> c.smoothCamera, (c, v) -> c.smoothCamera = v),
            bool("ignoreFovEffects", c -> c.ignoreFovEffects, (c, v) -> c.ignoreFovEffects = v),
            bool("steadyView", c -> c.steadyView, (c, v) -> c.steadyView = v),
            bool("hideHand", c -> c.hideHand, (c, v) -> c.hideHand = v));
        m.group(t("group.far"),
            bool("farEntities", c -> c.farEntities, (c, v) -> c.farEntities = v),
            //? if >=1.21.6 {
            bool("clearHaze", c -> c.clearHaze, (c, v) -> c.clearHaze = v),
            //?}
            bool("rangefinder", c -> c.rangefinder, (c, v) -> c.rangefinder = v),
            bool("showMagnification", c -> c.showMagnification, (c, v) -> c.showMagnification = v),
            choice("overlay", "overlay.", Config.Overlay.values(), c -> c.overlay, (c, v) -> c.overlay = v),
            bool("sounds", c -> c.sounds, (c, v) -> c.sounds = v),
            range("soundVolume", 0, 10, c -> Math.round(c.soundVolume / 10F), (c, v) -> c.soundVolume = v * 10).format(v -> v * 10 + "%"));
        for (String k : new String[] {"mode", "defaultZoom", "maxZoom", "scrollZoom", "rememberZoom", "zoomSpeed", "springy", "overlay"}) m.find(k).preview("zoom");
        m.find("relativeSensitivity").preview("aim");
        for (String k : new String[] {"farEntities", "clearHaze", "rangefinder", "showMagnification"}) {
            Setting f = m.find(k);
            if (f != null) f.preview("far");
        }
        m.scene("zoom", d -> new ZoomScenes.Zoomed()).scene("far", d -> new ZoomScenes.Far()).scene("aim", d -> new ZoomScenes.Aim());
        // presets: choice values are option positions (mode Hold/Toggle/Hybrid, overlay None/Vignette/Spyglass), zoom steps are sqrt 2
        m.preset(t("preset.simple"), "scrollZoom", false, "rememberZoom", false, "springy", false, "sounds", false, "rangefinder", false, "showMagnification", false);
        m.preset(t("preset.default"));
        m.preset(t("preset.scout"), "mode", 2, "maxZoom", 12, "overlay", 1);
        m.preset(t("preset.spyglass"), "mode", 1, "defaultZoom", 6, "overlay", 2, "smoothCamera", true);
        return m;
    }
}

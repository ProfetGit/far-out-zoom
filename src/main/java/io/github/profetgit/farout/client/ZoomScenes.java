package io.github.profetgit.farout.client;

import io.github.profetgit.farout.Config;
import io.github.profetgit.profetsettings.Ctx;
import io.github.profetgit.profetsettings.Gfx;
import io.github.profetgit.profetsettings.Preview;
import io.github.profetgit.profetsettings.Skin;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.Identifier;

// The settings previews: the view through the window at the mod's own magnification spring (Zoom.spring), a few far
// tiles that grow around the crosshair. Only the scene is drawn here; every number comes from the live config.
final class ZoomScenes {
    private ZoomScenes() {}

    private static final int FILL = 0xFF1a1816;
    private static final double NOTCH = Math.log(Math.sqrt(2));

    // a far object: offset from the crosshair at 1x (px), size, distance (m), texture
    private record Tile(float dx, float dy, float size, int dist, String tex) {}

    private static final String[] TEX = {"bricks", "oak_planks", "stone_bricks", "gold_block", "mossy_cobblestone", "lapis_block", "spruce_planks", "copper_block", "emerald_block"};
    private static final Tile[] TILES = field();

    // a fixed scatter of far tiles around the crosshair: the same on every frame and every machine
    private static Tile[] field() {
        java.util.List<Tile> out = new java.util.ArrayList<>();
        java.util.Random r = new java.util.Random(26);
        for (int gy = -5; gy <= 5; gy++) {
            for (int gx = -8; gx <= 8; gx++) {
                if (gx == 0 && gy == 0) {
                    out.add(new Tile(0, 0, 6, 85, "oak_log"));
                    continue;
                }
                if (r.nextInt(100) < 38) continue;
                out.add(new Tile(gx * 11 + r.nextInt(5) - 2, gy * 11 + r.nextInt(5) - 2, 5 + r.nextInt(3), 30 + r.nextInt(390), TEX[r.nextInt(TEX.length)]));
            }
        }
        // creepers last, so they stand in front: the far ones vanish without Far mobs
        out.add(new Tile(-14, -6, 9, 150, "creeper"));
        out.add(new Tile(13, 7, 9, 260, "creeper"));
        out.add(new Tile(-30, 14, 9, 380, "creeper"));
        out.add(new Tile(31, -12, 9, 330, "creeper"));
        return out.toArray(new Tile[0]);
    }

    private static Identifier tex(String block) {
        return Identifier.tryParse("textures/block/" + block + ".png");
    }

    private static String off(String key, boolean on) {
        return on ? null : I18n.get("far_out_zoom.preview.off", I18n.get("far_out_zoom.setting." + key));
    }

    abstract static class Base extends Preview {
        float time(Ctx c, float period) {
            Config k = Config.get();
            return clock(c, Objects.hash(k.mode, k.defaultZoom, k.maxZoom, k.scrollZoom, k.zoomSpeed, k.springy, k.relativeSensitivity,
                k.overlay, k.showMagnification, k.rangefinder, k.farEntities, k.clearHaze), period);
        }

        // u (log magnification) at {@code time} for a target that is {@code level(t)} while {@code active(t)}
        static double magnification(float time, java.util.function.DoubleUnaryOperator level, java.util.function.DoublePredicate active) {
            Config k = Config.get();
            double u = 0, v = 0;
            for (double t = 0; t < time; t += 8) {
                boolean on = active.test(t);
                double[] r = Zoom.spring(u, v, on ? Math.log(level.applyAsDouble(t)) : 0, 0.008, on, k);
                u = r[0];
                v = r[1];
            }
            return u;
        }

        static void window(Gfx g, int wx, int wy, int ww, int wh) {
            g.recessed(wx - 2, wy - 2, ww + 4, wh + 4);
            g.rect(wx, wy, ww, wh, FILL);
        }

        // the far tiles at magnification m around the crosshair, shifted by pan screen px; haze and distance as the mod does them
        static void tiles(Gfx g, int wx, int wy, int ww, int wh, double m, float pan, boolean farMobs, boolean haze) {
            float cx = wx + ww / 2f, cy = wy + wh / 2f;
            g.clip(wx, wy, ww, wh);
            double hs = haze ? Math.sqrt(Math.max(1, m)) : 1;
            double reach = 96 * (farMobs ? Math.max(1, m) : 1);
            for (Tile t : TILES) {
                boolean mob = t.tex.equals("creeper");
                if (mob && t.dist > reach) continue;
                float s = (float) (t.size * m);
                float x = cx + (float) (t.dx * m) + pan - s / 2, y = cy + (float) (t.dy * m) - s / 2;
                if (x + s < wx || x > wx + ww || y + s < wy || y > wy + wh) continue;
                // placed by the transform, never by rounded pixels: a rounded corner under a magnifying scale swims by up to m/2 px
                g.push();
                g.translate(x, y);
                g.scale((float) m, (float) m);
                if (mob) {
                    // a creeper's face from the game's own entity texture (head front: 8x8 at 8,8 of 64x32)
                    g.blit(Identifier.tryParse("textures/entity/creeper/creeper.png"), 0, 0, 8, 8, (int) t.size, (int) t.size, 8, 8, 64, 32);
                } else {
                    g.blit(tex(t.tex), 0, 0, 0, 0, (int) t.size, (int) t.size, 16, 16, 16, 16);
                }
                double wash = Math.min(0.8, t.dist / (260 * hs));
                g.rectF(0, 0, t.size, t.size, ((int) (wash * 255) << 24) | 0x9aa4ad);
                g.pop();
            }
            g.unclip();
        }
        static void crosshair(Gfx g, int cx, int cy) {
            g.rect(cx - 6, cy - 1, 6, 3, 0x66000000);
            g.rect(cx + 1, cy - 1, 6, 3, 0x66000000);
            g.rect(cx - 1, cy - 6, 3, 6, 0x66000000);
            g.rect(cx - 1, cy + 1, 3, 6, 0x66000000);
            g.rect(cx - 5, cy, 4, 1, 0xFFE8E8E8);
            g.rect(cx + 2, cy, 4, 1, 0xFFE8E8E8);
            g.rect(cx, cy - 5, 1, 4, 0xFFE8E8E8);
            g.rect(cx, cy + 2, 1, 4, 0xFFE8E8E8);
        }

        static void readout(Gfx g, int cx, int cy, double level, double progress, boolean rangefinder) {
            Config k = Config.get();
            int a = (int) (255 * Zoom.smooth((progress - 0.05) / 0.6));
            if (a < 8) return;
            int y = cy + 9;
            int lines = (k.showMagnification ? 1 : 0) + (rangefinder && k.rangefinder ? 1 : 0);
            if (lines > 0) g.rect(cx - 40, y - 2, 80, lines * 10 + 2, (a / 3 << 24));
            if (k.showMagnification) {
                String s = (level < 10 ? String.format(Locale.ROOT, "%.1f", level) : String.format(Locale.ROOT, "%d", Math.round(level))) + "×";
                g.vanillaF(s, cx - g.vanillaWidth(s) / 2f, y, (a << 24) | 0xFFFFFF, true);
                y += 10;
            }
            if (rangefinder && k.rangefinder) {
                String s = "85 m · " + net.minecraft.world.level.block.Blocks.OAK_LOG.getName().getString();
                g.vanillaF(s, cx - g.vanillaWidth(s) / 2f, y, ((a * 7 / 8) << 24) | 0xD8D8D8, true);
            }
        }

        static void overlay(Gfx g, int wx, int wy, int ww, int wh, double p) {
            double s = Zoom.smooth(p);
            switch (Config.get().overlay) {
                case VIGNETTE -> {
                    for (int i = 0; i < 18; i++) {
                        int a = (int) (s * 0.6 * 255 * Math.pow(1 - i / 18f, 2));
                        int col = a << 24;
                        g.rect(wx, wy + i, ww, 1, col);
                        g.rect(wx, wy + wh - 1 - i, ww, 1, col);
                        g.rect(wx + i, wy, 1, wh, col);
                        g.rect(wx + ww - 1 - i, wy, 1, wh, col);
                    }
                }
                case SPYGLASS -> {
                    // vanilla's own scope texture, a square as tall as the view times the scope scale, black beyond it
                    g.clip(wx, wy, ww, wh);
                    float side = (float) (wh * Zoom.lerp(s, 2.4, 1.125));
                    float sx = wx + (ww - side) / 2f, sy = wy + (wh - side) / 2f;
                    g.push();
                    g.translate(sx, sy);
                    g.scale(side / 256f, side / 256f);
                    g.blit(Identifier.tryParse("textures/misc/spyglass_scope.png"), 0, 0, 0, 0, 256, 256, 256, 256, 256, 256);
                    g.pop();
                    int l = Math.max(0, Math.round(sx) - wx), r = Math.max(0, wx + ww - Math.round(sx + side));
                    if (l > 0) g.rect(wx, wy, l, wh, 0xFF000000);
                    if (r > 0) g.rect(wx + ww - r, wy, r, wh, 0xFF000000);
                    g.unclip();
                }
                case NONE -> {
                }
            }
        }

        static void note(Gfx g, Ctx c, int x, int y, int w, int h, String s) {
            if (s == null) return;
            float sz = g.fit(Gfx.Face.FIVE, s, c.sz.fs, w - 8, 0.55f);
            g.text(Gfx.Face.FIVE, s, x + (w - g.width(Gfx.Face.FIVE, s, sz)) / 2f, y + h - 12, sz, 0xFFF0A566, true);
        }

        // the first of these switches that is off, as the orange note
        static String firstOff(Object... kv) {
            for (int i = 0; i + 1 < kv.length; i += 2) if (!(Boolean) kv[i + 1]) return off((String) kv[i], false);
            return null;
        }

        static int[] box(int x, int y, int w) {
            int ww = Math.min(w - 20, 164), wh = 100;
            return new int[] {x + (w - ww) / 2, y + 8, ww, wh};
        }
    }

    // press, scroll twice, release or press again
    static final class Zoomed extends Base {
        private static final float PERIOD = 4400, PRESS = 500, S1 = 1500, S2 = 1900, END = 3000;

        @Override
        public void render(Gfx g, Ctx c, int x, int y, int w, int h) {
            float time = time(c, PERIOD);
            Config k = Config.get();
            int[] b = box(x, y, w);
            double def = Math.max(Zoom.MIN, k.defaultZoom), max = k.maxZoom;
            java.util.function.DoubleUnaryOperator level = t -> {
                int n = !k.scrollZoom ? 0 : (t >= S2 ? 2 : t >= S1 ? 1 : 0);
                return Math.max(Zoom.MIN, Math.min(max, def * Math.exp(n * NOTCH)));
            };
            double u = magnification(time, level, t -> t >= PRESS && t < END);
            double m = Math.exp(u);
            double p = u <= 0 ? 0 : Math.min(1, u / Math.max(Math.log(level.applyAsDouble(time)), 0.05));
            window(g, b[0], b[1], b[2], b[3]);
            tiles(g, b[0], b[1], b[2], b[3], m, 0, true, true);
            overlay(g, b[0], b[1], b[2], b[3], p);
            int cx = b[0] + b[2] / 2, cy = b[1] + b[3] / 2;
            crosshair(g, cx, cy);
            g.clip(b[0], b[1], b[2], b[3]);
            readout(g, cx, cy, level.applyAsDouble(time), p, false);
            g.unclip();
            boolean down = switch (k.mode) {
                case HOLD -> time >= PRESS && time < END;
                case TOGGLE -> time >= PRESS && time < PRESS + 160 || time >= END && time < END + 160;
                case HYBRID -> time >= PRESS && time < PRESS + 140 || time >= END && time < END + 160;
            };
            g.binding(Keys.ZOOM, x + w / 2f, y + h - 26, c.sz.fs, down);
            note(g, c, x, y, w, h, firstOff("springy", k.springy, "scrollZoom", k.scrollZoom));
            if (k.scrollZoom && (time >= S1 - 60 && time < S1 + 120 || time >= S2 - 60 && time < S2 + 120)) {
                g.sprite(Gfx.id("profet_settings", "mouse_wheel"), x + w / 2 + 28, y + h - 26, 16, 16);
            }
        }
    }

    // far mobs, haze, rangefinder at a fixed 8x
    static final class Far extends Base {
        private static final float PERIOD = 4000, PRESS = 500, END = 3500;

        @Override
        public void render(Gfx g, Ctx c, int x, int y, int w, int h) {
            float time = time(c, PERIOD);
            Config k = Config.get();
            int[] b = box(x, y, w);
            double u = magnification(time, t -> 4, t -> t >= PRESS && t < END);
            double m = Math.exp(u);
            double p = Math.min(1, u / Math.log(4));
            window(g, b[0], b[1], b[2], b[3]);
            tiles(g, b[0], b[1], b[2], b[3], m, 0, k.farEntities, k.clearHaze);
            int cx = b[0] + b[2] / 2, cy = b[1] + b[3] / 2;
            crosshair(g, cx, cy);
            g.clip(b[0], b[1], b[2], b[3]);
            readout(g, cx, cy, 4, p, true);
            g.unclip();
            g.binding(Keys.ZOOM, x + w / 2f, y + h - 26, c.sz.fs, time >= PRESS && time < END);
            note(g, c, x, y, w, h, firstOff("farEntities", k.farEntities, "clearHaze", k.clearHaze, "rangefinder", k.rangefinder, "showMagnification", k.showMagnification));
        }
    }

    // the mouse moves the same way each time; the view follows by the zoomed sensitivity
    static final class Aim extends Base {
        private static final float PERIOD = 4400, PRESS = 300, END = 4000;

        @Override
        public void render(Gfx g, Ctx c, int x, int y, int w, int h) {
            float time = time(c, PERIOD);
            Config k = Config.get();
            int[] b = box(x, y, w);
            double u = magnification(time, t -> 8, t -> t >= PRESS && t < END);
            double m = Math.exp(u);
            // the hand moves 0..1 right between 1000 and 1900, waits, returns 2800..3600
            float s = time < 1000 ? 0 : time < 1900 ? step(time, 1000, 900) : time < 2800 ? 1 : 1 - step(time, 2800, 800);
            float mouse = s * 28;
            double scale = Math.pow(Math.max(1, m), -k.relativeSensitivity / 100.0);
            float pan = (float) (-mouse * 0.8 * m * scale);
            window(g, b[0], b[1], b[2], b[3]);
            tiles(g, b[0], b[1], b[2], b[3], m, pan, true, true);
            int cx = b[0] + b[2] / 2, cy = b[1] + b[3] / 2;
            crosshair(g, cx, cy);
            g.clip(b[0], b[1], b[2], b[3]);
            readout(g, cx, cy, 8, Math.min(1, u / Math.log(8)), false);
            g.unclip();
            int ty = y + h - 22;
            g.rect(cx - 40, ty + 7, 80, 1, Skin.rgb(0x4a4a4f));
            cursor(g, Math.round(cx - 20 + mouse), ty);
        }
    }
}


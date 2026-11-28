package fr.citizen.ui.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** Outils de dessin du thème médiéval (bois sombre, or ancien, rouge sombre). */
final class HudDraw {
    // Palette Citizen
    static final int NOIR = 0xFF120C08;
    static final int BOIS = 0xFF2B1D14;
    static final int BOIS_FONCE = 0xFF1A110B;
    static final int BOIS_CLAIR = 0xFF4A3322;
    static final int OR = 0xFFC8A24A;
    static final int OR_CLAIR = 0xFFF0D27A;
    static final int OR_SOMBRE = 0xFF7A5C22;
    static final int ROUGE = 0xFF6E0F0F;
    static final int PARCHEMIN = 0xFFE8D5A6;

    private HudDraw() {}

    /** Cadre : contour noir, filet d'or, fond bois foncé, rivets dorés aux coins. */
    static void frame(GuiGraphics g, int x, int y, int w, int h, int gold) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, NOIR);
        g.fill(x, y, x + w, y + h, gold);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, BOIS_FONCE);
        rivet(g, x - 1, y - 1);
        rivet(g, x + w - 1, y - 1);
        rivet(g, x - 1, y + h - 1);
        rivet(g, x + w - 1, y + h - 1);
    }

    static void rivet(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + 2, y + 2, OR_CLAIR);
    }

    /**
     * Barre de jauge encadrée.
     * @param frac  remplissage 0..1
     * @param ghost traînée claire 0..1 (dégâts récents), -1 pour aucune
     */
    static void bar(GuiGraphics g, int x, int y, int w, int h, float frac, float ghost,
                    int top, int bottom, int gold) {
        frame(g, x, y, w, h, gold);
        int inner = w - 2;
        int fw = Math.round(inner * clamp(frac));
        if (ghost > frac) {
            int gw = Math.round(inner * clamp(ghost));
            g.fill(x + 1 + fw, y + 1, x + 1 + gw, y + h - 1, 0xD0F2E2B0);
        }
        if (fw > 0) {
            g.fillGradient(x + 1, y + 1, x + 1 + fw, y + h - 1, top, bottom);
            g.fill(x + 1, y + 1, x + 1 + fw, y + 2, 0x50FFFFFF); // reflet
        }
        // Encoches tous les 10 %
        if (h >= 7) {
            for (int i = 1; i < 10; i++) {
                int nx = x + 1 + inner * i / 10;
                g.fill(nx, y + h - 3, nx + 1, y + h - 1, 0x90000000);
            }
        }
    }

    /** Petit écusson encadré contenant une icône vanilla. */
    static void badge(GuiGraphics g, ResourceLocation sprite, int x, int y, int size, int gold) {
        frame(g, x, y, size + 2, size + 2, gold);
        g.blitSprite(sprite, x + 1, y + 1, size, size);
    }

    /** Disque plein (approximation pixel). */
    static void disc(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int dx = (int) Math.round(Math.sqrt(r * r - dy * dy) - 0.25);
            g.fill(cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, color);
        }
    }

    /** Losange plein, pour les ornements. */
    static void diamond(GuiGraphics g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy++) {
            int dx = r - Math.abs(dy);
            g.fill(cx - dx, cy + dy, cx + dx + 1, cy + dy + 1, color);
        }
    }

    /** Texte réduit, centré horizontalement sur cx. */
    static void smallCentered(GuiGraphics g, Font font, String s, int cx, int y, float scale, int color) {
        g.pose().pushPose();
        g.pose().translate(cx - font.width(s) * scale / 2f, y, 0);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, s, 0, 0, color, true);
        g.pose().popPose();
    }

    static void small(GuiGraphics g, Font font, String s, float x, float y, float scale, int color) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, s, 0, 0, color, false);
        g.pose().popPose();
    }

    /** Texte doré cerné de noir (comme le niveau d'XP vanilla). */
    static void outlined(GuiGraphics g, Font font, String s, float x, float y, float scale, int color) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, s, 1, 0, 0xFF000000, false);
        g.drawString(font, s, -1, 0, 0xFF000000, false);
        g.drawString(font, s, 0, 1, 0xFF000000, false);
        g.drawString(font, s, 0, -1, 0xFF000000, false);
        g.drawString(font, s, 0, 0, color, false);
        g.pose().popPose();
    }

    static void text(GuiGraphics g, Font font, Component c, int x, int y, int color) {
        g.drawString(font, c, x, y, color, true);
    }

    static int alpha(int color, int a) {
        int base = (color >>> 24) & 0xFF;
        return ((base * a / 255) << 24) | (color & 0xFFFFFF);
    }

    static int lerpColor(int a, int b, float t) {
        t = clamp(t);
        int r = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int ca = (a >>> shift) & 0xFF, cb = (b >>> shift) & 0xFF;
            r |= (Math.round(ca + (cb - ca) * t) & 0xFF) << shift;
        }
        return r;
    }

    static float clamp(float f) {
        return f < 0 ? 0 : (f > 1 ? 1 : f);
    }

    private static final String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"};

    static String roman(int i) {
        return ROMAN[i];
    }
}

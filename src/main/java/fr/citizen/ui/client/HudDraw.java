package fr.citizen.ui.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import static fr.citizen.ui.client.CitizenCouleurs.*;

/** Outils de dessin du design system « Citizen HUD ». 1 unité = 1 pixel GUI. */
final class HudDraw {
    /** Hauteur d'une jauge : contour 1 px + intérieur 5 px + contour 1 px. */
    static final int JAUGE_H = 7;

    private HudDraw() {}

    /**
     * Jauge Citizen : fond jauge_fond (9-slice), plein c1, reflet c2 (1 px haut), ombre c3 (1 px bas),
     * graduation sombre tous les 10 %.
     * @param frac     remplissage 0..1
     * @param trainee  partie récemment perdue 0..1 (dessinée en texte-clair), -1 pour aucune
     * @param contour  couleur du contour (NUIT_950 normalement, ROUGE_400 pour la vie critique)
     */
    static void jauge(GuiGraphics g, int x, int y, int w, float frac, float trainee,
                      int c1, int c2, int c3, int contour) {
        g.blitSprite(HudSprites.JAUGE_FOND, x, y, w, JAUGE_H);
        if (contour != NUIT_950) contour(g, x, y, w, JAUGE_H, contour);
        int ix = x + 1, iy = y + 1, iw = w - 2, ih = JAUGE_H - 2;
        int fw = Math.round(iw * clamp(frac));
        if (trainee > frac) {
            int tw = Math.round(iw * clamp(trainee));
            g.fill(ix + fw, iy, ix + tw, iy + ih, alpha(TEXTE_CLAIR, 0xC0));
        }
        if (fw > 0) {
            g.fill(ix, iy, ix + fw, iy + ih, c1);
            g.fill(ix, iy, ix + fw, iy + 1, c2);
            g.fill(ix, iy + ih - 1, ix + fw, iy + ih, c3);
        }
        for (int i = 1; i < 10; i++) {
            int nx = ix + iw * i / 10;
            g.fill(nx, iy, nx + 1, iy + ih, 0x8C0B0806);
        }
    }

    /** Segment ajouté après le plein d'une jauge (absorption…). */
    static void segment(GuiGraphics g, int x, int y, int w, float depuis, float longueur, int couleur) {
        int ix = x + 1, iw = w - 2;
        int a = ix + Math.round(iw * clamp(depuis));
        int b = Math.min(ix + iw, a + Math.round(iw * clamp(longueur)));
        if (b > a) g.fill(a, y + 1, b, y + JAUGE_H - 1, couleur);
    }

    /** Contour d'1 px. */
    static void contour(GuiGraphics g, int x, int y, int w, int h, int couleur) {
        g.fill(x, y, x + w, y + 1, couleur);
        g.fill(x, y + h - 1, x + w, y + h, couleur);
        g.fill(x, y, x + 1, y + h, couleur);
        g.fill(x + w - 1, y, x + w, y + h, couleur);
    }

    /** Texte réduit, centré horizontalement sur cx. */
    static void smallCentered(GuiGraphics g, Font font, String s, int cx, int y, float scale, int color) {
        g.pose().pushPose();
        g.pose().translate(cx - font.width(s) * scale / 2f, y, 0);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, s, 0, 0, color, true);
        g.pose().popPose();
    }

    /** Texte cerné de nuit-950 (comme le niveau d'XP vanilla). */
    static void outlined(GuiGraphics g, Font font, String s, float x, float y, float scale, int color) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, s, 1, 0, NUIT_950, false);
        g.drawString(font, s, -1, 0, NUIT_950, false);
        g.drawString(font, s, 0, 1, NUIT_950, false);
        g.drawString(font, s, 0, -1, NUIT_950, false);
        g.drawString(font, s, 0, 0, color, false);
        g.pose().popPose();
    }

    static int alpha(int color, int a) {
        int base = (color >>> 24) & 0xFF;
        return ((base * a / 255) << 24) | (color & 0xFFFFFF);
    }

    static float clamp(float f) {
        return f < 0 ? 0 : (f > 1 ? 1 : f);
    }

    private static final String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX"};

    static String roman(int i) {
        return ROMAN[i];
    }
}

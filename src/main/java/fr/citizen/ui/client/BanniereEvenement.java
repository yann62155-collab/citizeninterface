package fr.citizen.ui.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.lang.reflect.Field;
import java.util.Optional;

import static fr.citizen.ui.client.CitizenCouleurs.*;

/**
 * BanniereEvenement (design system) : les titres au centre de l'ecran (/title : eclipse, donjon de guilde, regeneration,
 * debut de saison...) deviennent une banniere. Titre en rouge = alerte (rouge-800, liseres or, queues d'etendard) ;
 * sinon information (nuit-800, sans queues). Memes temps de fondu que /title.
 */
public final class BanniereEvenement {
    private static Field fTitle, fSub, fTime, fIn, fStay, fOut;
    private static boolean ready, broken;

    private BanniereEvenement() { }

    private static boolean init() {
        if (ready || broken) return ready;
        try {
            fTitle = field("title"); fSub = field("subtitle"); fTime = field("titleTime");
            fIn = field("titleFadeInTime"); fStay = field("titleStayTime"); fOut = field("titleFadeOutTime");
            ready = true;
        } catch (ReflectiveOperationException e) {
            broken = true;
        }
        return ready;
    }

    private static Field field(String n) throws NoSuchFieldException {
        Field f = Gui.class.getDeclaredField(n);
        f.setAccessible(true);
        return f;
    }

    public static void onRenderLayerPre(RenderGuiLayerEvent.Pre e) {
        if (!e.getName().equals(VanillaGuiLayers.TITLE) || !InterfaceConfig.BANNIERE.get() || !init()) return;
        Minecraft mc = Minecraft.getInstance();
        try {
            Gui gui = mc.gui;
            Component title = (Component) fTitle.get(gui);
            int time = fTime.getInt(gui);
            if (title == null || time <= 0) return;
            Component sub = (Component) fSub.get(gui);
            int in = fIn.getInt(gui), stay = fStay.getInt(gui), out = fOut.getInt(gui);
            e.setCanceled(true);
            if (mc.options.hideGui) return;
            float f = time - e.getPartialTick().getGameTimeDeltaPartialTick(false);
            int alpha = 255;
            if (time > out + stay) alpha = (int) ((in + stay + out - f) * 255f / Math.max(1, in));
            if (time <= out) alpha = (int) (f * 255f / Math.max(1, out));
            alpha = Math.max(0, Math.min(255, alpha));
            if (alpha <= 8) return;
            draw(e.getGuiGraphics(), mc.font, title, sub, alpha);
        } catch (IllegalAccessException ex) {
            broken = true;
        }
    }

    /** Titre en rouge (ou rouge fonce) : alerte. */
    private static boolean alerte(Component c) {
        TextColor red = TextColor.fromLegacyFormat(ChatFormatting.RED), dark = TextColor.fromLegacyFormat(ChatFormatting.DARK_RED);
        Optional<Boolean> found = c.visit((Style s, String txt) -> {
            TextColor col = s.getColor();
            if (!txt.isBlank() && col != null && (col.equals(red) || col.equals(dark) || col.getValue() == 0xD2463A)) return Optional.of(true);
            return Optional.empty();
        }, Style.EMPTY);
        return found.orElse(false);
    }

    private static int a(int argb, int alpha) { return ((argb >>> 24) * alpha / 255) << 24 | (argb & 0xFFFFFF); }

    private static void draw(GuiGraphics g, Font font, Component title, Component sub, int alpha) {
        boolean alert = alerte(title);
        String t = alert ? title.getString().toUpperCase(java.util.Locale.ROOT) : title.getString();
        String s = sub == null ? "" : sub.getString();
        float scale = alert ? 2f : 1.5f;
        int tw = Math.round(font.width(t) * scale), sw = font.width(s);
        int th = Math.round(9 * scale);
        int w = Math.max(tw, sw) + 2 * 30, h = 8 + th + (s.isEmpty() ? 0 : 4 + 9) + 9;
        int cx = g.guiWidth() / 2, x = cx - w / 2, y = (int) (g.guiHeight() * 0.30f) - h / 2;

        if (alert) { // queues d'etendard, derriere la banniere
            int qw = 18, qy = y + 5, qh = h - 1;
            for (int side = 0; side < 2; side++) {
                int qx = side == 0 ? x - qw + 4 : x + w - 4;
                for (int r = 0; r < qh; r++) {
                    int notch = Math.max(0, 6 - Math.abs(r - qh / 2) * 12 / Math.max(1, qh)); // encoche en V
                    int x0 = side == 0 ? qx + notch : qx, x1 = side == 0 ? qx + qw : qx + qw - notch;
                    g.fill(x0 - 1, qy + r, x1 + 1, qy + r + 1, a(NUIT_950, alpha));
                    g.fill(x0, qy + r, x1, qy + r + 1, a(ROUGE_600, alpha));
                }
            }
        }
        // ombre portee, contour nuit-950, double liseré (or-500 puis nuit-950)
        g.fill(x + 1, y + 1, x + w + 1, y + h + 1, a(NUIT_950, alpha));
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, a(NUIT_950, alpha));
        g.fill(x, y, x + w, y + h, a(alert ? ROUGE_800 : NUIT_800, alpha));
        if (alert) {
            g.fill(x, y, x + w, y + 1, a(OR_500, alpha)); g.fill(x, y + h - 1, x + w, y + h, a(OR_500, alpha));
            g.fill(x, y, x + 1, y + h, a(OR_500, alpha)); g.fill(x + w - 1, y, x + w, y + h, a(OR_500, alpha));
            g.fill(x + 1, y + 1, x + w - 1, y + 2, a(NUIT_950, alpha)); g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, a(NUIT_950, alpha));
            g.fill(x + 1, y + 1, x + 2, y + h - 1, a(NUIT_950, alpha)); g.fill(x + w - 2, y + 1, x + w - 1, y + h - 1, a(NUIT_950, alpha));
        } else {
            g.fill(x, y, x + w, y + 1, a(OR_700, alpha)); g.fill(x, y + h - 1, x + w, y + h, a(OR_700, alpha));
        }
        int ty = y + 8;
        g.pose().pushPose();
        g.pose().translate(cx, ty, 0);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, t, -font.width(t) / 2, 0, a(OR_300, alpha), true);
        g.pose().popPose();
        if (!s.isEmpty()) g.drawString(font, s, cx - sw / 2, ty + th + 4, a(alert ? TEXTE_CLAIR : TEXTE_MUTE, alpha), !alert);
    }
}

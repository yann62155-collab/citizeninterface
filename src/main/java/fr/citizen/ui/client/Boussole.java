package fr.citizen.ui.client;

import com.mojang.blaze3d.systems.RenderSystem;
import fr.citizen.ui.CitizenInterface;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;

import static fr.citizen.ui.client.CitizenCouleurs.*;

/**
 * Boussole du design system « Citizen HUD » : ruban de cap 180 x 13 en haut au centre,
 * repères tous les 22,5°, Nord en or, et dessous « Jour N · H h ».
 * Se place sous les barres de boss quand il y en a.
 */
public final class Boussole {
    public static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(CitizenInterface.MOD_ID, "boussole");

    private static final int RUBAN_W = 180, RUBAN_H = 13, DEMI_CHAMP = 90;
    private static final String[] REPERES = {
            "N", "·", "NE", "·", "E", "·", "SE", "·", "S", "·", "SO", "·", "O", "·", "NO", "·"};

    /** Bas de la dernière barre de boss dessinée pendant cette image (0 = aucune). */
    private static int bossBas;

    private Boussole() {}

    public static void onBossBar(CustomizeGuiOverlayEvent.BossEventProgress event) {
        bossBas = Math.max(bossBas, event.getY() + 5);
    }

    public static void render(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        int haut = Math.max(4, bossBas + 4);
        bossBas = 0;
        if (!InterfaceConfig.BOUSSOLE.get() || mc.options.hideGui || mc.player == null || mc.level == null) return;

        Font font = mc.font;
        int cx = g.guiWidth() / 2;
        int x = cx - RUBAN_W / 2;

        RenderSystem.enableBlend();
        g.blitSprite(HudSprites.CADRE_VOILE_SIMPLE, x, haut, RUBAN_W, RUBAN_H);

        // Cap : 0 = nord, 90 = est (le yaw Minecraft vaut 180 face au nord)
        float cap = Mth.wrapDegrees(mc.player.getViewYRot(delta.getGameTimeDeltaPartialTick(true)) + 180f);
        if (cap < 0) cap += 360f;

        g.enableScissor(x + 2, haut + 2, x + RUBAN_W - 2, haut + RUBAN_H - 2);
        int premier = (int) Math.floor((cap - DEMI_CHAMP) / 22.5f);
        for (int k = premier; k * 22.5f <= cap + DEMI_CHAMP + 22.5f; k++) {
            int px = Math.round(cx + (k * 22.5f - cap));
            int idx = Math.floorMod(k, 16);
            if (idx % 2 == 1) {
                g.fill(px, haut + 5, px + 1, haut + 8, TEXTE_MUTE);
                continue;
            }
            String s = REPERES[idx];
            int couleur = idx == 0 ? OR_300 : (idx % 4 == 0 ? TEXTE_CLAIR : TEXTE_MUTE);
            g.drawString(font, s, px - font.width(s) / 2, haut + 3, couleur, true);
        }
        g.disableScissor();
        g.fill(cx, haut + 1, cx + 1, haut + RUBAN_H - 1, OR_500); // repère central

        long temps = mc.level.getDayTime();
        long jour = temps / 24000L + 1;
        int heure = (int) ((temps % 24000L) / 1000L + 6) % 24;
        String date = "Jour " + jour + " · " + heure + " h";
        g.drawString(font, date, cx - font.width(date) / 2, haut + RUBAN_H + 3, TEXTE_CLAIR, true);
        RenderSystem.disableBlend();
    }
}

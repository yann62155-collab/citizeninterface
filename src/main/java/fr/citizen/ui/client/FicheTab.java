package fr.citizen.ui.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import static fr.citizen.ui.client.CitizenCouleurs.*;

/**
 * FicheTab (design system) : la liste Tab devient la liste des citoyens — nom RP, age, profession, latence.
 * Les fiches viennent du nom affiche dans la liste Tab, deja mis en forme par Citizen Tab cote serveur
 * (« Prénom Nom • 34 ans • Profession », ou « Citoyen non recensé ») : rien n'est lu depuis le pseudo.
 */
public final class FicheTab {
    private static final String SEP = " • ";
    private static final int PAD = 8, ROW = 11;

    private record Ligne(String nom, String age, String profession, int barres, boolean recense) { }

    private FicheTab() { }

    public static void onRenderLayerPre(RenderGuiLayerEvent.Pre e) {
        if (!e.getName().equals(VanillaGuiLayers.TAB_LIST) || !InterfaceConfig.FICHE_TAB.get()) return;
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener net = mc.getConnection();
        if (net == null || mc.player == null) return;
        e.setCanceled(true);
        if (!mc.options.keyPlayerList.isDown() || mc.options.hideGui) return;
        render(e.getGuiGraphics(), mc, net);
    }

    private static int barres(int ms) {
        if (ms < 0) return 0;
        if (ms < 150) return 4;
        if (ms < 300) return 3;
        if (ms < 600) return 2;
        if (ms < 1000) return 1;
        return 0;
    }

    private static Ligne ligne(PlayerInfo pi) {
        Component d = pi.getTabListDisplayName();
        String s = d == null ? "" : d.getString();
        String[] p = s.split(SEP);
        if (p.length >= 3) return new Ligne(p[0].trim(), p[1].trim(), p[2].trim(), barres(pi.getLatency()), true);
        return new Ligne(pi.getProfile().getName(), "", "Non recensé", barres(pi.getLatency()), false);
    }

    private static void render(GuiGraphics g, Minecraft mc, ClientPacketListener net) {
        Font f = mc.font;
        List<Ligne> lignes = new ArrayList<>();
        for (PlayerInfo pi : net.getListedOnlinePlayers()) lignes.add(ligne(pi));
        lignes.sort(Comparator.comparing((Ligne l) -> !l.recense()).thenComparing(l -> l.nom().toLowerCase(Locale.ROOT)));

        int wNom = f.width("Nom"), wAge = f.width("Âge"), wProf = f.width("Profession");
        for (Ligne l : lignes) {
            wNom = Math.max(wNom, f.width(l.nom()));
            wAge = Math.max(wAge, f.width(l.age()));
            wProf = Math.max(wProf, f.width(l.profession()));
        }
        int col = 12, wPing = 4 * 2;
        String titre = "Citizen · Saison 2", sous = "Royaume de la Capitale";
        int inner = Math.max(wNom + col + wAge + col + wProf + col + wPing, Math.max(f.width(titre) * 3 / 2, f.width(sous)));
        int w = Math.max(230, inner + 2 * PAD);
        int screenW = g.guiWidth(), screenH = g.guiHeight();
        int maxRows = Math.max(1, (screenH - 16 - 60) / ROW);
        int shown = Math.min(lignes.size(), maxRows);
        boolean plus = lignes.size() > shown;
        if (plus) shown = Math.max(1, shown - 1);
        int h = PAD + 14 + 10 + 6 + ROW + shown * ROW + (plus ? ROW : 0) + 6 + 10 + PAD;
        int x = (screenW - w) / 2, y = 8;

        g.blitSprite(HudSprites.CADRE_VOILE, x, y, w, h);
        int cy = y + PAD;
        g.pose().pushPose();
        g.pose().translate(screenW / 2f, cy, 0);
        g.pose().scale(1.5f, 1.5f, 1f);
        g.drawString(f, titre, -f.width(titre) / 2, 0, OR_300, true);
        g.pose().popPose();
        cy += 14;
        g.drawString(f, sous, (screenW - f.width(sous)) / 2, cy, TEXTE_MUTE, false);
        cy += 10;
        g.fill(x + PAD, cy + 2, x + w - PAD, cy + 3, OR_700);
        cy += 6;

        int cNom = x + PAD + 2, cAge = cNom + wNom + col, cProf = cAge + wAge + col, cPing = x + w - PAD - wPing - 2;
        g.drawString(f, "Nom", cNom, cy, TEXTE_MUTE, false);
        g.drawString(f, "Âge", cAge, cy, TEXTE_MUTE, false);
        g.drawString(f, "Profession", cProf, cy, TEXTE_MUTE, false);
        cy += ROW;
        for (int i = 0; i < shown; i++) {
            Ligne l = lignes.get(i);
            if (i % 2 == 1) g.fill(x + PAD, cy - 1, x + w - PAD, cy + ROW - 1, 0xB32E251E); // nuit-700 a 70 %
            g.drawString(f, l.nom(), cNom, cy + 1, l.recense() ? TEXTE_CLAIR : TEXTE_MUTE, false);
            if (!l.age().isEmpty()) g.drawString(f, l.age(), cAge, cy + 1, TEXTE_MUTE, false);
            g.drawString(f, l.profession(), cProf, cy + 1, l.recense() ? OR_300 : TEXTE_MUTE, false);
            for (int b = 0; b < 4; b++) {
                int bh = 2 + b * 2;
                g.fill(cPing + b * 2, cy + 8 - bh, cPing + b * 2 + 1, cy + 8, b < l.barres() ? VERT_400 : NUIT_600);
            }
            cy += ROW;
        }
        if (plus) {
            String reste = "… et " + (lignes.size() - shown) + " autre(s)";
            g.drawString(f, reste, (screenW - f.width(reste)) / 2, cy + 1, TEXTE_MUTE, false);
            cy += ROW;
        }
        g.fill(x + PAD, cy + 2, x + w - PAD, cy + 3, OR_700);
        cy += 6;
        int recenses = (int) lignes.stream().filter(Ligne::recense).count();
        String pied = lignes.size() + " citoyen" + (lignes.size() > 1 ? "s" : "") + " en ligne"
                + (recenses < lignes.size() ? " · " + (lignes.size() - recenses) + " non recensé" + (lignes.size() - recenses > 1 ? "s" : "") : "");
        g.drawString(f, pied, (screenW - f.width(pied)) / 2, cy, TEXTE_CLAIR, false);
    }
}

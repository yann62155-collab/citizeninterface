package fr.citizen.ui.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static fr.citizen.ui.client.CitizenCouleurs.*;

/**
 * ToastHibou (design system) : notification en haut a droite pour une lettre, un colis, une beuglante ou une facture.
 * Cadre voile, case avec l'icone (un hibou pour le courrier), titre or-300, expediteur, action en texte-mute, montant rouge-400.
 * Reste 5 s, empile par le gestionnaire de toasts de Minecraft (le plus recent en haut).
 * Declenche par les messages d'arrivee du mod Hibou Postal et les avis de facture de Citizen Economy.
 */
public final class ToastHibou implements Toast {
    private static final long DUREE = 5000L;
    private static final int H = 32, PAD = 6, CASE = 20;

    private final ResourceLocation icone;
    private final String titre, ligne2, ligne3, montant;
    private final int width;

    public ToastHibou(ResourceLocation icone, String titre, String ligne2, String ligne3, String montant) {
        this.icone = icone;
        this.titre = titre;
        this.ligne2 = ligne2 == null ? "" : ligne2;
        this.ligne3 = ligne3 == null ? "" : ligne3;
        this.montant = montant;
        Font f = Minecraft.getInstance().font;
        int text = Math.max(f.width(titre), Math.max(f.width(this.ligne2), f.width(this.ligne3)));
        int right = montant == null ? 0 : f.width(montant) + 8;
        this.width = Math.min(240, Math.max(140, PAD + CASE + 6 + text + right + PAD));
    }

    @Override public int width() { return width; }

    @Override public int height() { return H; }

    @Override
    public Visibility render(GuiGraphics g, ToastComponent toasts, long t) {
        Font f = toasts.getMinecraft().font;
        g.blitSprite(HudSprites.CADRE_VOILE, 0, 0, width, H);
        int cy = (H - CASE) / 2;
        g.blitSprite(HudSprites.CASE, PAD, cy, CASE, CASE);
        g.blitSprite(icone, PAD + 2, cy + 2, 16, 16);
        int x = PAD + CASE + 6;
        boolean deux = ligne3.isEmpty();
        int y = deux ? 7 : 3;
        g.drawString(f, titre, x, y, OR_300, true);
        if (!ligne2.isEmpty()) g.drawString(f, clip(f, ligne2, width - x - PAD - (montant == null ? 0 : f.width(montant) + 8)), x, y + 10, TEXTE_CLAIR, false);
        if (!deux) g.drawString(f, clip(f, ligne3, width - x - PAD), x, y + 20, TEXTE_MUTE, false);
        if (montant != null) g.drawString(f, montant, width - PAD - f.width(montant), (H - 8) / 2, ROUGE_400, true);
        return t >= DUREE * toasts.getNotificationDisplayTimeMultiplier() ? Visibility.HIDE : Visibility.SHOW;
    }

    private static String clip(Font f, String s, int max) {
        if (max <= 8 || f.width(s) <= max) return s;
        return f.plainSubstrByWidth(s, max - f.width("…")) + "…";
    }

    // ------------------------------------------------------------------ declencheurs

    private static final Pattern LETTRE = Pattern.compile("missive scellée de la part de (.+?) \\((\\d+)\\)\\.(?: Objet : « (.+?) »)?");
    private static final Pattern COLIS = Pattern.compile("carton ficelé, envoyé par (.+?) \\((\\d+)\\)");
    private static final Pattern BOITE = Pattern.compile("dans votre boîte aux lettres (un carton envoyé par|une missive de) (.+?) \\((\\d+)\\)");
    private static final Pattern FACTURE = Pattern.compile("Facture (FAC-\\d+) de « (.+?) » : (.+?)\\.?\\s*$");

    /** « Lettre de Aldric · Hibou n° 0427 » ; pas de numero pour le courrier officiel (n° 0). */
    private static String de(String prefix, String name, String number) {
        boolean official = number.chars().allMatch(ch -> ch == '0');
        return prefix + name.trim() + (official ? "" : " · Hibou n° " + number);
    }

    public static void show(ResourceLocation icone, String titre, String l2, String l3, String montant, boolean hibou) {
        Minecraft mc = Minecraft.getInstance();
        if (!InterfaceConfig.TOASTS.get()) return;
        mc.getToasts().addToast(new ToastHibou(icone, titre, l2, l3, montant));
        if (hibou) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PARROT_FLY, 0.7f, 0.8f));
    }

    public static void onChat(ClientChatReceivedEvent e) {
        String s = e.getMessage().getString();
        if (s.isEmpty() || s.length() > 400) return;
        Matcher m;
        if ((m = LETTRE.matcher(s)).find()) {
            show(HudSprites.HIBOU, "Un hibou est arrivé", de("Lettre de ", m.group(1), m.group(2)),
                    m.group(3) != null ? "Objet : " + m.group(3) : "Brisez le sceau pour la lire", null, true);
        } else if ((m = COLIS.matcher(s)).find()) {
            show(HudSprites.HIBOU, "Colis livré", de("De ", m.group(1), m.group(2)), null, null, true);
        } else if ((m = BOITE.matcher(s)).find()) {
            show(HudSprites.HIBOU, m.group(1).startsWith("un carton") ? "Colis dans votre boîte" : "Lettre dans votre boîte",
                    de("De ", m.group(2), m.group(3)), "Votre besace était pleine", null, true);
        } else if (s.contains("enveloppe rouge fumante")) {
            show(HudSprites.HIBOU, "Une beuglante !", "Un hibou affolé fond sur vous", null, null, true);
        } else if (s.startsWith("[Citizen Economy]") && (m = FACTURE.matcher(s)).find()) {
            show(HudSprites.PARCHEMIN_ICONE, "Facture reçue", m.group(2) + " · " + m.group(1), "/ceconomy → Factures", m.group(3), false);
        }
    }
}

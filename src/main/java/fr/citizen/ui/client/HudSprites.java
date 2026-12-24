package fr.citizen.ui.client;

import fr.citizen.ui.CitizenInterface;
import net.minecraft.resources.ResourceLocation;

/**
 * Textures du design system « Citizen HUD » (générées par outils/generer_hud.py).
 * Utilisables aussi par les autres mods Citizen : "citizeninterface:hud/cadre", etc.
 * Les cadres, boutons et la jauge sont en 9-slice : on peut les dessiner à n'importe quelle taille.
 */
public final class HudSprites {
    // Surfaces (9-slice)
    public static final ResourceLocation CADRE = id("cadre");
    public static final ResourceLocation CADRE_VOILE = id("cadre_voile");
    public static final ResourceLocation CADRE_SIMPLE = id("cadre_simple");
    public static final ResourceLocation CADRE_VOILE_SIMPLE = id("cadre_voile_simple");
    public static final ResourceLocation PARCHEMIN = id("parchemin");
    public static final ResourceLocation ROULEAU = id("rouleau");
    public static final ResourceLocation JAUGE_FOND = id("jauge_fond");
    // Cases (taille fixe)
    public static final ResourceLocation CASE = id("case");                // 20 x 20
    public static final ResourceLocation CASE_INV = id("case_inv");        // 18 x 18
    public static final ResourceLocation CASE_ON = id("case_on");          // 24 x 24, posée 2 px autour
    public static final ResourceLocation CASE_VERROU = id("case_verrou");  // 16 x 16, au-dessus de l'objet
    // Boutons (9-slice, 200 x 20)
    public static final ResourceLocation BOUTON = id("bouton");
    public static final ResourceLocation BOUTON_SURVOL = id("bouton_survol");
    public static final ResourceLocation BOUTON_PRINCIPAL = id("bouton_principal");
    public static final ResourceLocation BOUTON_DANGER = id("bouton_danger");
    public static final ResourceLocation BOUTON_OFF = id("bouton_off");
    // Icônes de jauge (9 x 8)
    public static final ResourceLocation COEUR = id("coeur");
    public static final ResourceLocation VIANDE = id("viande");
    public static final ResourceLocation BOUCLIER = id("bouclier");
    public static final ResourceLocation GOUTTE = id("goutte");
    public static final ResourceLocation HIBOU = id("hibou");                // 16 x 16, ToastHibou
    public static final ResourceLocation LETTRE = id("lettre");
    public static final ResourceLocation PARCHEMIN_ICONE = id("parchemin_icone");

    private HudSprites() {}

    public static ResourceLocation id(String nom) {
        return ResourceLocation.fromNamespaceAndPath(CitizenInterface.MOD_ID, "hud/" + nom);
    }
}

package fr.citizen.ui.client;

/**
 * Couleurs du design system « Citizen HUD » (ARGB). Mêmes noms que les tokens :
 * nuit-950 → NUIT_950, or-300 → OR_300, etc. Ne jamais inventer une couleur hors de cette liste.
 */
public final class CitizenCouleurs {
    // Nuit : contours, fonds de cadres, cases
    public static final int NUIT_950 = 0xFF0B0806, NUIT_900 = 0xFF14100D, NUIT_800 = 0xFF1F1915,
            NUIT_700 = 0xFF2E251E, NUIT_600 = 0xFF42362B;
    /** Fond translucide des HUD posés sur le monde (nuit-900 à 82 %). */
    public static final int VOILE = 0xD114100D;
    // Bois et fer
    public static final int BOIS_500 = 0xFF6E4A2C, BOIS_300 = 0xFF9C7048, FER_400 = 0xFF7D8287, FER_200 = 0xFFB6BBBF;
    // Or ancien
    public static final int OR_700 = 0xFF8A6A24, OR_500 = 0xFFC9A24A, OR_300 = 0xFFECD38E;
    // Rouge sombre
    public static final int ROUGE_800 = 0xFF5E1414, ROUGE_600 = 0xFF9B2323, ROUGE_400 = 0xFFD2463A;
    // Jauges
    public static final int FAIM_600 = 0xFF8F5A24, FAIM_400 = 0xFFD08C3F;
    public static final int MANA_700 = 0xFF23427A, MANA_500 = 0xFF3F6FB5, MANA_300 = 0xFF8DB3EA;
    public static final int VERT_600 = 0xFF3F6B2E, VERT_400 = 0xFF79B04F;
    // Parchemin et encre
    public static final int PARCHEMIN_100 = 0xFFF1E4C3, PARCHEMIN_200 = 0xFFE3D0A2, PARCHEMIN_400 = 0xFFC4A46C;
    public static final int ENCRE_900 = 0xFF2B1D12, ENCRE_600 = 0xFF5C4530;
    // Texte sur fond sombre
    public static final int TEXTE_CLAIR = 0xFFF3EAD3, TEXTE_MUTE = 0xFFB3A384;
    // Monnaie (PO)
    public static final int BRONZE = 0xFFB06D3C, ARGENT = 0xFFC3C8CC, PLATINE = 0xFFD9ECF2;

    private CitizenCouleurs() {}
}

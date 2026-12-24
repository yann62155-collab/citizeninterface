package fr.citizen.ui.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Réglages client (fichier config/citizeninterface-client.toml). */
public final class InterfaceConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue SHOW_NUMBERS;
    public static final ModConfigSpec.BooleanValue ROMAN_NUMERALS;
    public static final ModConfigSpec.BooleanValue DAMAGE_TRAIL;
    public static final ModConfigSpec.BooleanValue BOUSSOLE;
    public static final ModConfigSpec.BooleanValue TOASTS;
    public static final ModConfigSpec.BooleanValue FICHE_TAB;
    public static final ModConfigSpec.BooleanValue BANNIERE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        SHOW_NUMBERS = b.comment("Afficher les valeurs chiffrées à droite des jauges")
                .define("showNumbers", true);
        ROMAN_NUMERALS = b.comment("Chiffres romains I à IX sur les cases vides de la barre d'objets")
                .define("romanNumerals", true);
        DAMAGE_TRAIL = b.comment("Traînée claire sur la barre de vie quand on prend des dégâts")
                .define("damageTrail", true);
        BOUSSOLE = b.comment("Boussole et date du royaume en haut de l'écran")
                .define("boussole", true);
        TOASTS = b.comment("Toasts du hibou (lettre, colis, beuglante) et des factures en haut à droite")
                .define("toastsHibou", true);
        FICHE_TAB = b.comment("Liste Tab des citoyens (nom RP, âge, profession) à la place de la liste des joueurs")
                .define("ficheTab", true);
        BANNIERE = b.comment("Titres au centre de l'écran (éclipse, donjon...) en bannière médiévale")
                .define("banniere", true);
        SPEC = b.build();
    }

    private InterfaceConfig() {}
}

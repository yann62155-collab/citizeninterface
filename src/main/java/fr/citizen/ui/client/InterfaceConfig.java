package fr.citizen.ui.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Réglages client (fichier config/citizeninterface-client.toml). */
public final class InterfaceConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue SHOW_NUMBERS;
    public static final ModConfigSpec.BooleanValue ROMAN_NUMERALS;
    public static final ModConfigSpec.BooleanValue DAMAGE_TRAIL;
    public static final ModConfigSpec.BooleanValue BOUSSOLE;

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
        SPEC = b.build();
    }

    private InterfaceConfig() {}
}

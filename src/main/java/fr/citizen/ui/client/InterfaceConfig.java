package fr.citizen.ui.client;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Réglages client (fichier config/citizeninterface-client.toml). */
public final class InterfaceConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue ENABLED;
    public static final ModConfigSpec.BooleanValue SHOW_NUMBERS;
    public static final ModConfigSpec.BooleanValue ROMAN_NUMERALS;
    public static final ModConfigSpec.BooleanValue DAMAGE_TRAIL;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        ENABLED = b.comment("HUD médiéval activé (false = HUD Minecraft classique)")
                .define("enabled", true);
        SHOW_NUMBERS = b.comment("Afficher les valeurs chiffrées sur les barres")
                .define("showNumbers", true);
        ROMAN_NUMERALS = b.comment("Chiffres romains I à IX sur les cases vides de la barre d'objets")
                .define("romanNumerals", true);
        DAMAGE_TRAIL = b.comment("Traînée claire sur la barre de vie quand on prend des dégâts")
                .define("damageTrail", true);
        SPEC = b.build();
    }

    private InterfaceConfig() {}
}

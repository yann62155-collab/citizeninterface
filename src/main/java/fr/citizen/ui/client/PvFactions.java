package fr.citizen.ui.client;

import net.neoforged.fml.ModList;

import java.lang.reflect.Method;

/**
 * PV de grade de Citizen Factions (ex. 5000 PV). Citizen Factions garde la vie Minecraft normale
 * (plafonnée à 1024) et n'envoie au client que le maximum « affiché » : PV affichés = vie / vie max × maximum.
 * Lu par réflexion pour ne pas dépendre de citizenfactions : sans lui (ou ancienne version), renvoie 0.
 */
final class PvFactions {
    private static Method getter;
    private static boolean cherche;

    private PvFactions() {}

    /** PV maximum affichés par Citizen Factions, 0 si aucun. */
    static float maxAffiche() {
        if (!cherche) {
            cherche = true;
            try {
                if (ModList.get().isLoaded("citizenfactions")) {
                    getter = Class.forName("fr.citizen.factions.client.HpHud").getMethod("displayMaxHp");
                }
            } catch (Throwable t) {
                getter = null;
            }
        }
        if (getter == null) return 0f;
        try {
            return ((Number) getter.invoke(null)).floatValue();
        } catch (Throwable t) {
            return 0f;
        }
    }
}

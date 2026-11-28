package fr.citizen.ui;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

/**
 * Citizen Interface : HUD médiéval du serveur Citizen.
 * Tout le travail est côté client (voir client/CitizenInterfaceClient).
 * Sur un serveur dédié ce mod ne fait rien : il peut y être présent sans risque.
 */
@Mod(CitizenInterface.MOD_ID)
public class CitizenInterface {
    public static final String MOD_ID = "citizeninterface";

    public CitizenInterface(IEventBus modBus) {
    }
}

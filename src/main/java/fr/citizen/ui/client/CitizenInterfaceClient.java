package fr.citizen.ui.client;

import fr.citizen.ui.CitizenInterface;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/** Point d'entrée client : config, calque HUD, événements, commande /interface. */
@Mod(value = CitizenInterface.MOD_ID, dist = Dist.CLIENT)
public class CitizenInterfaceClient {

    public CitizenInterfaceClient(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, InterfaceConfig.SPEC);
        // Bouton « Config » dans la liste des mods
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);

        modBus.addListener(CitizenInterfaceClient::registerLayers);

        NeoForge.EVENT_BUS.addListener(MedievalHud::onRenderLayerPre);
        NeoForge.EVENT_BUS.addListener(MedievalHud::onClientTick);
        NeoForge.EVENT_BUS.addListener(Boussole::onBossBar);
        NeoForge.EVENT_BUS.addListener(FicheTab::onRenderLayerPre);
        NeoForge.EVENT_BUS.addListener(BanniereEvenement::onRenderLayerPre);
        NeoForge.EVENT_BUS.addListener(ToastHibou::onChat);
        NeoForge.EVENT_BUS.addListener(InterfaceCommand::register);
    }

    private static void registerLayers(RegisterGuiLayersEvent event) {
        // Notre calque se dessine à la place de la barre d'objets vanilla,
        // avant les effets, le chat, la liste Tab, etc.
        event.registerAbove(VanillaGuiLayers.HOTBAR, MedievalHud.LAYER_ID, MedievalHud::render);
        // Boussole juste après les barres de boss, pour savoir où elles s'arrêtent
        event.registerAbove(VanillaGuiLayers.BOSS_OVERLAY, Boussole.LAYER_ID, Boussole::render);
    }
}

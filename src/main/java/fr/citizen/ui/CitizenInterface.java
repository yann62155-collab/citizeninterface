package fr.citizen.ui;

import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.connection.ConnectionType;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Citizen Interface : HUD médiéval obligatoire du serveur Citizen.
 *
 * Côté serveur : un joueur Java (NeoForge) qui se connecte sans Citizen Interface
 * est expulsé avec un message. Les joueurs console (Geyser / ViaProxy, connexion
 * non NeoForge) ne sont pas concernés : ils gardent le HUD Bedrock.
 */
@Mod(CitizenInterface.MOD_ID)
public class CitizenInterface {
    public static final String MOD_ID = "citizeninterface";

    /** Canal « présence » : sert uniquement à savoir si le client a le mod. */
    public record Presence() implements CustomPacketPayload {
        public static final Type<Presence> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(MOD_ID, "presence"));
        public static final StreamCodec<ByteBuf, Presence> CODEC = StreamCodec.unit(new Presence());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public CitizenInterface(IEventBus modBus) {
        modBus.addListener(CitizenInterface::registerPayloads);
        NeoForge.EVENT_BUS.addListener(CitizenInterface::onLogin);
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        // Optionnel pour la négociation NeoForge (sinon les joueurs console seraient refusés) ;
        // l'obligation est appliquée à la connexion ci-dessous.
        event.registrar("1").optional().playToClient(Presence.TYPE, Presence.CODEC, (payload, ctx) -> {});
    }

    private static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var connection = player.connection;
        if (connection.getConnectionType() != ConnectionType.NEOFORGE) return; // console / Geyser
        if (connection.hasChannel(Presence.TYPE)) return;                      // mod présent
        connection.disconnect(Component.literal("⚜ Citizen ⚜\n\n").withStyle(ChatFormatting.GOLD)
                .append(Component.literal("L'interface médiévale est obligatoire sur ce serveur.\n")
                        .withStyle(ChatFormatting.YELLOW))
                .append(Component.literal("Installe le mod Citizen Interface (ou relance avec Citizen Updater).")
                        .withStyle(ChatFormatting.GRAY)));
    }
}

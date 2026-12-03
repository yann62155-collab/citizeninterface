package fr.citizen.ui.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Commande client /interface : chaque joueur règle son propre HUD. */
public final class InterfaceCommand {
    private InterfaceCommand() {}

    public static void register(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("interface")
                .executes(c -> { help(); return 1; })
                .then(Commands.literal("chiffres").executes(c -> toggle(InterfaceConfig.SHOW_NUMBERS, "Valeurs chiffrées")))
                .then(Commands.literal("romains").executes(c -> toggle(InterfaceConfig.ROMAN_NUMERALS, "Chiffres romains")))
                .then(Commands.literal("degats").executes(c -> toggle(InterfaceConfig.DAMAGE_TRAIL, "Traînée de dégâts")))
                .then(Commands.literal("boussole").executes(c -> toggle(InterfaceConfig.BOUSSOLE, "Boussole"))));
    }

    private static int set(ModConfigSpec.BooleanValue value, boolean v, String msg) {
        value.set(v);
        InterfaceConfig.SPEC.save();
        say(msg);
        return 1;
    }

    private static int toggle(ModConfigSpec.BooleanValue value, String label) {
        boolean v = !value.get();
        return set(value, v, label + (v ? " : affichés." : " : masqués."));
    }

    private static void help() {
        say("/interface chiffres | romains | degats | boussole");
    }

    private static void say(String msg) {
        var player = Minecraft.getInstance().player;
        if (player != null) {
            player.displayClientMessage(Component.literal("⚜ ").withStyle(ChatFormatting.GOLD)
                    .append(Component.literal(msg).withStyle(ChatFormatting.YELLOW)), false);
        }
    }
}

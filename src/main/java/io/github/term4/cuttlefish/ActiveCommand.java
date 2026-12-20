package io.github.term4.cuttlefish;

import io.github.term4.cuttlefish.rule.Rule;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;
//?} else {
/*import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
*///?}

import java.util.List;

/** {@code /cuttlefish}: what this server has on. */
final class ActiveCommand {

    private ActiveCommand() {}

    static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registries) -> dispatcher.register(literal(Cuttlefish.ID).executes(context -> {
            List<String> on = Rule.active();
            context.getSource().sendFeedback(Component.literal(on.isEmpty()
                    ? "Cuttlefish " + Cuttlefish.version() + ": this server has nothing on"
                    : "Cuttlefish " + Cuttlefish.version() + ": " + String.join(", ", on)));
            return on.size();
        })));
    }
}

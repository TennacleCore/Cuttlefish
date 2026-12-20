package io.github.term4.cuttlefish;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.term4.cuttlefish.rule.Rule;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;
//?} else {
/*import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
*///?}

import java.util.List;

/** {@code /cuttlefish}: what this server has on. {@code /cuttlefish <setting> [true|false]}: the player's own. */
final class CuttlefishCommand {

    private CuttlefishCommand() {}

    static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registries) -> {
            LiteralArgumentBuilder<FabricClientCommandSource> root = literal(Cuttlefish.ID).executes(context -> {
                List<String> on = Rule.active();
                context.getSource().sendFeedback(Component.literal(on.isEmpty()
                        ? "Cuttlefish " + Cuttlefish.version() + ": this server has nothing on"
                        : "Cuttlefish " + Cuttlefish.version() + ": " + String.join(", ", on)));
                return on.size();
            });
            for (Setting setting : Setting.values()) {
                root.then(literal(setting.id())
                        .executes(context -> tell(context.getSource(), setting))
                        .then(argument("on", BoolArgumentType.bool()).executes(context -> {
                            setting.set(BoolArgumentType.getBool(context, "on"));
                            return tell(context.getSource(), setting);
                        })));
            }
            dispatcher.register(root);
        });
    }

    private static int tell(FabricClientCommandSource source, Setting setting) {
        source.sendFeedback(Component.literal(setting.id() + " is " + (setting.on() ? "on" : "off")));
        return setting.on() ? 1 : 0;
    }
}

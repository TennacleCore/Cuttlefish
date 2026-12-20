package io.github.term4.cuttlefish;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.term4.cuttlefish.rule.Rule;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;
//?} else {
/*import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
*///?}

import java.util.List;

/** {@code /cuttlefish}: what this server has on. {@code /cuttlefish <setting> [value]}: the player's own. */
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
                LiteralArgumentBuilder<FabricClientCommandSource> own = literal(setting.id()).executes(context -> tell(context.getSource(), setting));
                for (String option : setting.options()) {
                    own.then(literal(option).executes(context -> {
                        setting.set(option);
                        return tell(context.getSource(), setting);
                    }));
                }
                root.then(own);
            }
            dispatcher.register(root);
        });
    }

    private static int tell(FabricClientCommandSource source, Setting setting) {
        source.sendFeedback(Component.literal(setting.id() + " is " + setting.value()));
        return 1;
    }
}

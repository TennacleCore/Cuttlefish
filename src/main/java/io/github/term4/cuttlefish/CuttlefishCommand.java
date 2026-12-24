package io.github.term4.cuttlefish;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.screen.BindingsScreen;
import io.github.term4.cuttlefish.screen.Texts;
import io.github.term4.cuttlefish.protocol.GameContext;
import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.link.Why;
import io.github.term4.cuttlefish.rule.Rule;
import io.github.term4.cuttlefish.screen.Screens;
import io.github.term4.cuttlefish.screen.ProfilesScreen;
import io.github.term4.cuttlefish.screen.SettingsScreen;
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

import java.util.Arrays;
import java.util.List;

/** {@code /cuttlefish} or {@code /cf}: what this server has on; {@code settings}, {@code profiles}: the screens; {@code set <setting> [value]}: one of the player's own; {@code why <id>}: where a value comes from. */
final class CuttlefishCommand {

    private CuttlefishCommand() {}

    static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registries) -> {
            dispatcher.register(tree(Cuttlefish.ID));
            dispatcher.register(tree("cf"));
        });
    }

    // a redirect alias can't run bare in Brigadier, so the alias is a second tree
    private static LiteralArgumentBuilder<FabricClientCommandSource> tree(String name) {
        LiteralArgumentBuilder<FabricClientCommandSource> root = literal(name).executes(context -> {
            List<String> on = Rule.active();
            GameContext game = Link.context();
            if (game != null) context.getSource().sendFeedback(Component.translatable(Texts.key("command.game"), game.name(), game.era()));
            context.getSource().sendFeedback(Component.literal(on.isEmpty()
                    ? "Cuttlefish " + Cuttlefish.version() + ": this server has nothing on"
                    : "Cuttlefish " + Cuttlefish.version() + ": " + String.join(", ", on)));
            return on.size();
        });
        // the chat closes after the command
        root.then(literal("settings").executes(context -> {
            context.getSource().getClient().schedule(() -> SettingsScreen.open(Screens.settings(null)));
            return 1;
        }));
        root.then(literal("games").executes(context -> {
            context.getSource().getClient().schedule(() -> SettingsScreen.open(new BindingsScreen(null)));
            return 1;
        }));
        root.then(literal("profiles").executes(context -> {
            context.getSource().getClient().schedule(() -> SettingsScreen.open(new ProfilesScreen(null)));
            return 1;
        }));
        LiteralArgumentBuilder<FabricClientCommandSource> set = literal("set");
        for (Setting setting : Setting.values()) {
            LiteralArgumentBuilder<FabricClientCommandSource> own = literal(setting.id()).executes(context -> tell(context.getSource(), setting));
            Setting.Range range = setting.range();
            if (range != null) {
                own.then(argument("value", DoubleArgumentType.doubleArg(range.min(), range.max())).executes(context -> {
                    Profiles.edit(setting, String.valueOf(DoubleArgumentType.getDouble(context, "value")));
                    return tell(context.getSource(), setting);
                }));
            }
            for (String option : setting.options()) {
                own.then(literal(option).executes(context -> {
                    Profiles.edit(setting, option);
                    return tell(context.getSource(), setting);
                }));
            }
            set.then(own);
        }
        LiteralArgumentBuilder<FabricClientCommandSource> why = literal("why");
        for (Setting setting : Setting.values()) {
            if (setting.look()) why.then(literal(setting.id()).executes(context -> explain(context.getSource(), Why.line(setting))));
        }
        for (Rule rule : Rule.values()) {
            if (Arrays.stream(Setting.values()).noneMatch(setting -> setting.id().equals(rule.id())))
                why.then(literal(rule.id()).executes(context -> explain(context.getSource(), Why.line(rule))));
        }
        return root.then(set).then(why);
    }

    private static int explain(FabricClientCommandSource source, Component line) {
        source.sendFeedback(line);
        return 1;
    }

    private static int tell(FabricClientCommandSource source, Setting setting) {
        source.sendFeedback(Component.literal(setting.id() + " is " + setting.value()));
        return 1;
    }
}

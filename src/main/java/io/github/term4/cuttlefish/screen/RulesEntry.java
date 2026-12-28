package io.github.term4.cuttlefish.screen;

import io.github.term4.cuttlefish.Cuttlefish;
import io.github.term4.cuttlefish.link.Link;
import io.github.term4.cuttlefish.protocol.GameContext;
import io.github.term4.cuttlefish.rule.Rule;
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
//? if >=26.4
import net.minecraft.client.gui.components.debug.DebugGroup;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** The server's rules on the F3 screen. Off until picked in F3 + F6. */
public final class RulesEntry implements DebugScreenEntry {

    public static final Identifier ID = Identifier.fromNamespaceAndPath(Cuttlefish.ID, "rules");
    private static final int WIDTH = 60;

    //? if >=26.4 {
    private static final DebugGroup GROUP = DebugGroup.Builder.titled("Cuttlefish").build();
    //?} else {
    /*private static final Identifier GROUP = ID;
    *///?}

    @Override
    public void display(DebugScreenDisplayer screen, @Nullable Level level, @Nullable LevelChunk chunk, @Nullable LevelChunk serverChunk) {
        screen.addToGroup(GROUP, shown());
    }

    public static List<String> shown() {
        List<String> lines = lines(Rule.active());
        GameContext game = Link.context();
        if (game != null) lines.addFirst("Game: " + game.name() + " (" + game.era() + ")");
        return lines;
    }

    @Override
    public boolean isAllowed(boolean reducedInfo) { return true; }

    static List<String> lines(List<String> rules) {
        List<String> lines = new ArrayList<>(List.of("Cuttlefish rules: " + rules.size()));
        StringBuilder line = new StringBuilder();
        for (String rule : rules) {
            if (!line.isEmpty() && line.length() + rule.length() > WIDTH) {
                lines.add(line.toString());
                line.setLength(0);
            }
            line.append(line.isEmpty() ? "" : ", ").append(rule);
        }
        if (!line.isEmpty()) lines.add(line.toString());
        return lines;
    }
}

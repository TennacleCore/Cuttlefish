package io.github.term4.cuttlefish.check;

import io.github.term4.cuttlefish.Setting;
import io.github.term4.cuttlefish.profile.Profiles;
import io.github.term4.cuttlefish.link.TestServer;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import java.util.List;

public final class ChecksGameTest implements FabricClientGameTest {

    @Override
    public void runTest(ClientGameTestContext context) {
        if (!Checks.runs("Checks")) return;
        TestServer.listen();
        // a run that crashed leaves its looks saved
        context.runOnClient(client -> Setting.apply(Profiles.era("modern")));
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            context.waitTicks(40);
            for (Checks checks : List.of(new HandChecks(), new PoseChecks(), new BodyChecks(), new HeldChecks(), new PlacementChecks(), new BlockChecks(), new LookChecks(), new OtherChecks(), new HoldChecks(),
                    new MiningChecks(), new ClickChecks(), new OldClickChecks(), new WorldLookChecks(), new ItemLookChecks(), new AnimationLookChecks(), new ViewLookChecks(), new HudChecks(), new ScreenLookChecks(), new ScreenChecks())) if (Checks.picked(checks)) checks.run(context, world);
        }
        Checks.finish();
    }
}

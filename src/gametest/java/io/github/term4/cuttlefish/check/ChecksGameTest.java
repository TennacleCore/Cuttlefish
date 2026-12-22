package io.github.term4.cuttlefish.check;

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
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            context.waitTicks(40);
            for (Checks checks : List.of(new HandChecks(), new PoseChecks(), new BodyChecks(), new HeldChecks(), new PlacementChecks(), new BlockChecks(), new LookChecks(), new OtherChecks(),
                    new MiningChecks(), new ClickChecks(), new OldClickChecks(), new WorldLookChecks(), new ItemLookChecks(), new AnimationLookChecks(), new ViewLookChecks(), new HudChecks(), new ScreenLookChecks(), new ScreenChecks())) checks.run(context, world);
        }
        Checks.finish();
    }
}

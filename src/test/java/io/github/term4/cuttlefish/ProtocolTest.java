package io.github.term4.cuttlefish;

import io.github.term4.cuttlefish.protocol.Ack;
import io.github.term4.cuttlefish.protocol.ExplosionPush;
import io.github.term4.cuttlefish.protocol.Hello;
import io.github.term4.cuttlefish.protocol.ProfileOffer;
import io.github.term4.cuttlefish.protocol.ShortVelocity;
import io.github.term4.cuttlefish.protocol.GameContext;
import io.github.term4.cuttlefish.protocol.ServerGames;
import io.github.term4.cuttlefish.protocol.ServerProfiles;
import io.github.term4.cuttlefish.protocol.Wire;
import io.github.term4.cuttlefish.protocol.Want;
import io.github.term4.cuttlefish.rule.Rule;
import org.junit.jupiter.api.Test;

import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The same bytes as Polyp's CuttlefishBytesTest. */
class ProtocolTest {

    private static byte[] hex(String s) { return HexFormat.of().parseHex(s.replace(" ", "")); }

    @Test
    void hello() {
        byte[] bytes = new Hello("0.1.0", List.of("sprint_off"), Map.of("animatium", "4.5"), true, false).encode();
        assertArrayEquals(hex("05 302e312e30 04 01 0a 737072696e745f6f6666 01 09 616e696d617469756d 03 342e35 01 00"), bytes);
    }

    @Test
    void want() {
        Want want = Want.decode(hex("ac02 02 0a 737072696e745f6f6666 00 01 61 01 01 62 3ff0000000000000"));
        assertEquals(300, want.seq());
        assertEquals(Map.of("sprint_off", Map.of(), "a", Map.of("b", 1.0)), want.rules());
        assertEquals(Set.of(), want.required(), "a server that names none");
        assertEquals(Set.of("sprint_off"), Want.decode(hex("01 01 0a 737072696e745f6f6666 00 01 0a 737072696e745f6f6666")).required());
    }

    @Test
    void ack() {
        assertArrayEquals(hex("ac02 01 0a 737072696e745f6f6666 00 01 0a 737072696e745f6f6666 01 01 61 3ff0000000000000 01"),
                new Ack(300, List.of("sprint_off"), false, Map.of("sprint_off", Map.of("a", 1.0)), true).encode());
    }

    @Test
    void choices() {
        Want want = Want.decode(hex("01 01 0a 737072696e745f6f6666 00 00 01 0a 737072696e745f6f6666 01 04 65617365 02 0000000000000000 3fd999999999999a"));
        assertEquals(Map.of("sprint_off", Map.of("ease", List.of(0.0, 0.4))), want.choices());
        assertEquals(Map.of(), Want.decode(hex("01 00 00")).choices(), "a server from before");
    }

    @Test
    void refusingOnlyKeeps() {
        Want want = new Want(1, Map.of("a", Map.of(), "b", Map.of(), "c", Map.of()), Set.of("a", "b"));
        assertEquals(Map.of(), want.refused(List.of()));
        assertEquals(Map.of("a", Map.of()), want.refused(List.of("a", "c")), "c is the player's to drop");
    }

    @Test
    void velocity() {
        assertEquals(new ShortVelocity(300, 1.0, -0.5, 2891 / 8000.0), ShortVelocity.decode(hex("ac02 1f40 f060 0b4b")));
    }

    @Test
    void explosionPush() {
        assertEquals(new ExplosionPush(1, -0.5f, 0.1f), ExplosionPush.decode(hex("3f800000 bf000000 3dcccccd")));
    }

    @Test
    void badCountRefused() {
        assertThrows(IllegalArgumentException.class, () -> Want.decode(hex("01 ffffffff07")));
    }

    @Test
    void wantIsTheWholeSet() {
        assertEquals(Set.of(Rule.SPRINT_OFF), Rule.set(Map.of("sprint_off", Map.of(), "from_the_future", Map.of())));
        assertEquals(List.of("sprint_off"), Rule.active());
        assertEquals(Set.of(Rule.SPRINT_OFF, Rule.PICK_MARGIN), Rule.set(Map.of("pick_margin", Map.of())));
        assertFalse(Rule.SPRINT_OFF.on());
        assertTrue(Rule.PICK_MARGIN.on());
        Rule.set(Map.of());
    }

    @Test
    void valuesAreTheServers() {
        Rule.set(Map.of("sneak_edge", Map.of("drop", 0.6, "from_the_future", 1.0), "pick_margin", Map.of("margin", Double.NaN)));
        assertEquals(0.6, Rule.SNEAK_EDGE.get("drop"));
        assertEquals(0.1, Rule.PICK_MARGIN.get("margin"));
        assertEquals(Set.of(Rule.SNEAK_EDGE), Rule.set(Map.of("sneak_edge", Map.of(), "pick_margin", Map.of())));
        assertEquals(1.0, Rule.SNEAK_EDGE.get("drop"));
        Rule.set(Map.of());
    }

    @Test
    void profileOffer() {
        ProfileOffer offer = ProfileOffer.decode(hex("04 6875627a 01 04 666f6773 03 312e38"));
        assertEquals(new ProfileOffer("hubz", Map.of("fogs", "1.8")), offer);
    }

    @Test
    void context() {
        byte[] data = new Wire.Writer().varInt(1).varInt(0).varInt(0).varInt(0).bool(true)
                .string("bridge").string("Bridge").string("1.8").bytes();
        assertEquals(new GameContext("bridge", "Bridge", "1.8"), Want.decode(data).context());
        byte[] named = new Wire.Writer().varInt(1).varInt(0).varInt(0).varInt(0).bool(true)
                .string("cts").string("Combat Test").string("custom").string("CTS").bytes();
        assertEquals(new GameContext("cts", "Combat Test", "custom", "CTS"), Want.decode(named).context());
        assertNull(Want.decode(hex("01 00 00 00")).context(), "a server from before");
        assertNull(Want.decode(new Wire.Writer().varInt(1).varInt(0).varInt(0).varInt(0).bool(false).bytes()).context());
    }

    @Test
    void serverGames() {
        byte[] data = new Wire.Writer().varInt(2).string("sumo").string("Sumo").string("1.8").string("").string("").string("")
                .string("bw_solo").string("Bed Wars Solo").string("1.8").string("").string("bed_wars").string("Bed Wars").bytes();
        assertEquals(List.of(new GameContext("sumo", "Sumo", "1.8"), new GameContext("bw_solo", "Bed Wars Solo", "1.8", null, new GameContext.Family("bed_wars", "Bed Wars"))),
                ServerGames.decode(data));
    }

    @Test
    void serverProfiles() {
        byte[] data = new Wire.Writer().varInt(1).string("Net 1.8").string("1.8").varInt(1).string("fog").string("1.7").bytes();
        assertEquals(List.of(new ServerProfiles.Listed("Net 1.8", "1.8", Map.of("fog", "1.7"))), ServerProfiles.decode(data));
    }
}

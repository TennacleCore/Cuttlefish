package io.github.term4.cuttlefish.look;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BodyTurnTest {

    @Test
    void backwardKeepsTheWalk() {
        // facing +z, walking -z: modern hands over the walk turned around
        assertEquals(-180.0F, BodyTurn.target(-360.0F, 0, -0.3));
        assertEquals(-43.2F, BodyTurn.step(0, -180.0F, 0), 1e-4);
    }

    @Test
    void standingKeepsTheTarget() {
        assertEquals(12.0F, BodyTurn.target(12.0F, 0.01, 0.01));
        assertEquals(0.0F, BodyTurn.step(0, 0, 0));
    }

    @Test
    void neverPastSeventyFive() {
        // clamped to 75 off the head, then a fifth given back past 50
        assertEquals(-60.0F, BodyTurn.step(-120, -120, 0), 1e-4);
    }
}

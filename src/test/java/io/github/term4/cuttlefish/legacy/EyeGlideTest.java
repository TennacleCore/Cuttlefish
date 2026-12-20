package io.github.term4.cuttlefish.legacy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EyeGlideTest {

    private final EyeGlide eye = new EyeGlide();

    // 1.7.10 sinks the eye by 0.2, times 0.4 at each move: 0.08 while sneaking, then 0.032, 0.0128
    @Test
    void glidesAsIn17() {
        for (float target : new float[]{1.62f, 1.54f, 1.54f}) eye.tick(target, 0.4);
        assertEquals(1.54f, eye.now(), 1e-6);
        assertEquals(1.54f, eye.before(), 1e-6);
        eye.tick(1.62f, 0.4);
        assertEquals(1.588f, eye.now(), 1e-6);
        assertEquals(1.564f, eye.at(0.5f), 1e-6);
        eye.tick(1.62f, 0.4);
        assertEquals(1.6072f, eye.now(), 1e-6);
    }

    @Test
    void goesDownWithinATick() {
        eye.tick(1.62f, 0.4);
        eye.tick(1.54f, 0.4);
        assertEquals(1.58f, eye.at(0.5f), 1e-6);
        assertEquals(1.54f, eye.now(), 1e-6);
    }

    @Test
    void snapsAsIn18() {
        eye.tick(1.62f, 0);
        eye.tick(1.54f, 0);
        assertEquals(1.54f, eye.at(0), 1e-6);
        eye.tick(1.62f, 0);
        assertEquals(1.62f, eye.at(0), 1e-6);
    }
}

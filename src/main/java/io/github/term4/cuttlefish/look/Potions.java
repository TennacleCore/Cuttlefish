package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.ARGB;

import java.util.List;
import java.util.Map;

/** 1.7 and 1.8's potion colors, and their one blended cloud of effect particles. */
public final class Potions {

    // modern color -> 1.7/1.8's; effects that kept their color, or came later, are left out
    private static final Map<Integer, Integer> OLD = Map.ofEntries(
            Map.entry(3402751, 8171462),   // speed
            Map.entry(9154528, 5926017),   // slowness
            Map.entry(16762624, 9643043),  // strength
            Map.entry(11101546, 4393481),  // instant damage
            Map.entry(16646020, 2293580),  // jump boost
            Map.entry(9520880, 10044730),  // resistance
            Map.entry(16750848, 14981690), // fire resistance
            Map.entry(10017472, 3035801),  // water breathing
            Map.entry(16185078, 8356754),  // invisibility
            Map.entry(12779366, 2039713),  // night vision
            Map.entry(8889187, 5149489),   // poison
            Map.entry(7561558, 3484199));  // wither

    private Potions() {}

    public static boolean legacy() { return !Setting.POTION_COLORS.value().equals("modern"); }

    /** An effect's color, or a single effect's splash; alpha kept. A blend of several isn't one of them, and stays. */
    public static int color(int color) {
        if (!legacy()) return color;
        Integer old = OLD.get(color & 0xFFFFFF);
        return old == null ? color : (color & 0xFF000000) | old;
    }

    /** The server's one particle per effect, as one color blended from all, as 1.8 sent it. Each counts once: the amplifiers aren't sent. */
    public static ParticleOptions blend(List<ParticleOptions> particles) {
        int red = 0, green = 0, blue = 0, alpha = 0;
        for (ParticleOptions particle : particles) {
            if (!(particle instanceof ColorParticleOption option) || option.getType() != ParticleTypes.ENTITY_EFFECT) return particles.getFirst();
            int color = color(ARGB.color(channel(option.getAlpha()), channel(option.getRed()), channel(option.getGreen()), channel(option.getBlue())));
            red += ARGB.red(color);
            green += ARGB.green(color);
            blue += ARGB.blue(color);
            alpha = Math.max(alpha, ARGB.alpha(color));
        }
        int n = particles.size();
        return ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, ARGB.color(alpha, red / n, green / n, blue / n));
    }

    // the option keeps only floats, and ARGB's own conversion floors 50.99 to 50
    private static int channel(float value) { return Math.round(value * 255); }
}

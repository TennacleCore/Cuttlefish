package io.github.term4.cuttlefish.look;

import io.github.term4.cuttlefish.Setting;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;

/** 1.8's strikethrough height, and obfuscated text drawn only from its first font page, spaces included. */
public final class TextLook {

    /** 1.8's strikethrough runs from 3 to 4 below the top; modern's from 3.5 to 4.5. */
    public static final float STRIKE_TOP = 3, STRIKE_BOTTOM = 4;

    public static final IntSet PAGE = new IntOpenHashSet();

    static {
        "ÀÁÂÈÊËÍÓÔÕÚßãõğİıŒœŞşŴŵžȇ !\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~ÇüéâäàåçêëèïîìÄÅÉæÆôöòûùÿÖÜø£Ø×ƒáíóúñÑªº¿®¬½¼¡«»░▒▓│┤╡╢╖╕╣║╗╝╜╛┐└┴┬├─┼╞╟╚╔╩╦╠═╬╧╨╤╥╙╘╒╓╫╪┘┌█▄▌▐▀αβΓπΣσμτΦΘΩδ∞∅∈∩≡±≥≤⌠⌡÷≈°∙·√ⁿ²■"
                .codePoints().forEach(PAGE::add);
    }

    private TextLook() {}

    public static boolean legacy() { return !Setting.TEXT.value().equals("modern"); }
}

package com.yeh.mzmix2024.displayfix.refactor.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import com.slilage.controllerdebug.R;

/** Light ground, black thick lines, liquid-glass card. No shadows. */
public final class Theme {
    public static final int BG = Color.rgb(242, 244, 247);
    public static final int INK = Color.rgb(17, 19, 24);
    public static final int GREY = Color.rgb(104, 110, 122);
    public static final int DIM = Color.rgb(146, 152, 164);
    public static final int LINE = Color.rgb(219, 224, 232);
    // Kept for the switch / splash mark semantics (black on light).
    public static final int BLACK = INK;
    public static final int WHITE = Color.WHITE;
    private static Typeface bold;
    /** MiSans Bold everywhere (bundled), so digits/labels share one
     *  face and one baseline grid. Falls back to system bold. */
    public static Typeface font(Context c) {
        if (bold == null) {
            try { bold = c.getResources().getFont(R.font.misans_bold); }
            catch (Exception e) { bold = Typeface.DEFAULT_BOLD; }
            if (bold == null) bold = Typeface.DEFAULT_BOLD;
        }
        return bold;
    }
    private Theme() {}
}

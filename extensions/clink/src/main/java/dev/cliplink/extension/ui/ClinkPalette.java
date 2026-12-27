package dev.cliplink.extension.ui;

import android.content.Context;
import android.content.res.Configuration;

/** Colors shared by the settings screen and the QR scanner. */
public final class ClinkPalette {
    public enum StatusTone {
        NEUTRAL, INFO, WARNING
    }

    final boolean dark;
    final int background;
    final int surface;
    final int border;
    final int text;
    final int secondary;
    final int warning;
    public final int accent;

    private ClinkPalette(boolean dark) {
        this.dark = dark;
        background = dark ? 0xff151917 : 0xfff2f6f3;
        surface = dark ? 0xff202822 : 0xffffffff;
        border = dark ? 0xff405148 : 0xffcbd9d1;
        text = dark ? 0xffedf5ef : 0xff172921;
        secondary = dark ? 0xffbdcdc3 : 0xff475c51;
        accent = dark ? 0xff8de2b5 : 0xff176944;
        warning = dark ? 0xffffc795 : 0xff964212;
    }

    public static ClinkPalette from(Context context) {
        int mode = context.getResources().getConfiguration().uiMode;
        return new ClinkPalette((mode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES);
    }

    int theme() {
        return dark ? android.R.style.Theme_Material_NoActionBar
                : android.R.style.Theme_Material_Light_NoActionBar;
    }

    int statusColor(StatusTone tone) {
        switch (tone) {
            case INFO:
                return accent;
            case WARNING:
                return warning;
            default:
                return text;
        }
    }
}

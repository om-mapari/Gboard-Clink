package dev.cliplink.extension.ui;

import android.app.Activity;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/** Native widgets used by the Clink settings activity. */
public final class ClinkSettingsViews {
    private static final int MATCH = LinearLayout.LayoutParams.MATCH_PARENT;
    private static final int WRAP = LinearLayout.LayoutParams.WRAP_CONTENT;
    private static final int RIPPLE = 0x29176944;

    private ClinkSettingsViews() {}

    public static void configureWindow(Activity activity, ClinkPalette palette) {
        activity.setTheme(palette.theme());
        Window window = activity.getWindow();
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false);
        }
        configureSystemBars(activity, palette);
    }

    public static void configureSystemBars(Activity activity, ClinkPalette palette) {
        Window window = activity.getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(palette.dark ? 0 : mask, mask);
            }
        } else {
            int layout = View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION;
            int lightBars = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            window.getDecorView().setSystemUiVisibility(layout | (palette.dark ? 0 : lightBars));
        }
    }

    public static final class Page {
        public final LinearLayout root;
        public final LinearLayout content;

        private Page(LinearLayout root, LinearLayout content) {
            this.root = root;
            this.content = content;
        }
    }

    public static Page page(Activity activity, ClinkPalette palette, String title, String description) {
        LinearLayout root = column(activity);
        root.setBackgroundColor(palette.background);
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            applySafeArea(view, insets);
            return insets;
        });

        LinearLayout header = new LinearLayout(activity);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPaddingRelative(dp(activity, 12), 0, dp(activity, 18), 0);
        View back = backButton(activity, palette.text, RIPPLE);
        back.setOnClickListener(view -> activity.finish());
        header.addView(back, new LinearLayout.LayoutParams(dp(activity, 48), dp(activity, 48)));
        TextView heading = text(activity, title, 21, palette.text, true);
        header.addView(heading, new LinearLayout.LayoutParams(0, WRAP, 1f));
        root.addView(header, new LinearLayout.LayoutParams(MATCH, WRAP));

        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        root.addView(scroll, new LinearLayout.LayoutParams(MATCH, 0, 1f));
        LinearLayout content = column(activity);
        content.setPaddingRelative(dp(activity, 20), dp(activity, 6), dp(activity, 20), dp(activity, 28));
        scroll.addView(content, new ScrollView.LayoutParams(MATCH, WRAP));
        TextView summary = text(activity, description, 15, palette.secondary, false);
        summary.setPadding(0, dp(activity, 8), 0, dp(activity, 16));
        content.addView(summary);
        return new Page(root, content);
    }

    @SuppressWarnings("deprecation")
    private static void applySafeArea(View view, WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= 30) {
            Insets safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
        } else {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
        }
    }

    public static View backButton(Context context, int color, int ripple) {
        TextView back = text(context, "\u2190", 24, color, false);
        back.setGravity(Gravity.CENTER);
        back.setContentDescription("Back");
        back.setFocusable(true);
        back.setBackground(new RippleDrawable(
                ColorStateList.valueOf(ripple), null, shape(Color.WHITE, dp(context, 12), 0, 0)));
        return back;
    }

    public static TextView section(Context context, ClinkPalette palette, String name) {
        TextView title = text(context, name, 14, palette.accent, true);
        title.setPaddingRelative(dp(context, 4), dp(context, 16), 0, dp(context, 6));
        if (Build.VERSION.SDK_INT >= 28) {
            title.setAccessibilityHeading(true);
        }
        return title;
    }

    public static final class Toggle {
        public final LinearLayout root;
        public final Switch control;

        private Toggle(LinearLayout root, Switch control) {
            this.root = root;
            this.control = control;
        }

        public void setEnabled(boolean enabled) {
            ClinkSettingsViews.setEnabled(root, enabled);
            control.setEnabled(enabled);
        }
    }

    public static Toggle toggle(Context context, ClinkPalette palette, String label, String description) {
        LinearLayout row = card(context, palette, true);
        row.addView(labels(context, palette, label, description), new LinearLayout.LayoutParams(0, WRAP, 1f));
        Switch control = new Switch(context);
        control.setThumbTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}}, new int[]{palette.accent, palette.secondary}));
        control.setTrackTintList(ColorStateList.valueOf(palette.border));
        control.setContentDescription(label);
        LinearLayout.LayoutParams controlLayout = new LinearLayout.LayoutParams(WRAP, WRAP);
        controlLayout.setMarginStart(dp(context, 14));
        row.addView(control, controlLayout);
        row.setOnClickListener(view -> control.performClick());
        return new Toggle(row, control);
    }

    public static final class Status {
        public final LinearLayout root;
        private final ClinkPalette palette;
        private final TextView title;
        private final TextView description;
        private final TextView action;

        private Status(LinearLayout root, ClinkPalette palette, TextView title, TextView description,
                TextView action) {
            this.root = root;
            this.palette = palette;
            this.title = title;
            this.description = description;
            this.action = action;
        }

        public void update(String headline, String detail, ClinkPalette.StatusTone tone) {
            update(headline, detail, tone, null, null);
        }

        public void update(String headline, String detail, ClinkPalette.StatusTone tone,
                String actionLabel, View.OnClickListener listener) {
            title.setText(headline);
            title.setTextColor(palette.statusColor(tone));
            description.setText(detail);
            action.setVisibility(listener == null ? View.GONE : View.VISIBLE);
            action.setText(actionLabel);
            action.setOnClickListener(listener);
        }

        public void setActionEnabled(boolean enabled) {
            ClinkSettingsViews.setEnabled(action, enabled);
        }
    }

    public static Status status(Context context, ClinkPalette palette) {
        LinearLayout row = card(context, palette, false);
        LinearLayout labels = column(context);
        TextView title = text(context, "", 16, palette.text, true);
        TextView detail = text(context, "", 14, palette.secondary, false);
        title.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        labels.addView(title);
        labels.addView(detail);
        row.addView(labels, new LinearLayout.LayoutParams(0, WRAP, 1f));
        TextView action = trailing(context, palette, "");
        action.setBackground(new RippleDrawable(ColorStateList.valueOf(RIPPLE), null,
                shape(Color.WHITE, dp(context, 8), 0, 0)));
        row.addView(action);
        return new Status(row, palette, title, detail, action);
    }

    public static LinearLayout action(Context context, ClinkPalette palette, int icon, String title,
            String description, String trailing) {
        return informationRow(context, palette, icon, title, description, trailing, true);
    }

    public static LinearLayout detail(Context context, ClinkPalette palette, int icon, String title,
            String description) {
        return informationRow(context, palette, icon, title, description, null, false);
    }

    private static LinearLayout informationRow(Context context, ClinkPalette palette, int icon,
            String title, String description, String trailing, boolean interactive) {
        LinearLayout row = card(context, palette, interactive);
        if (icon != 0) {
            ImageView symbol = new ImageView(context);
            symbol.setImageResource(icon);
            symbol.setImageTintList(ColorStateList.valueOf(palette.accent));
            symbol.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconLayout = new LinearLayout.LayoutParams(dp(context, 24), dp(context, 24));
            iconLayout.setMarginEnd(dp(context, 14));
            row.addView(symbol, iconLayout);
        }
        row.addView(labels(context, palette, title, description), new LinearLayout.LayoutParams(0, WRAP, 1f));
        if (trailing != null) {
            row.addView(trailing(context, palette, trailing));
        }
        return row;
    }

    public static void setEnabled(View view, boolean enabled) {
        view.setEnabled(enabled);
        view.setAlpha(enabled ? 1f : 0.5f);
    }

    private static TextView trailing(Context context, ClinkPalette palette, String label) {
        TextView view = text(context, label, 14, palette.accent, true);
        view.setMinHeight(dp(context, 48));
        view.setPaddingRelative(dp(context, 12), 0, dp(context, 3), 0);
        view.setGravity(Gravity.CENTER_VERTICAL);
        return view;
    }

    private static LinearLayout labels(Context context, ClinkPalette palette, String title,
            String description) {
        LinearLayout group = column(context);
        group.addView(text(context, title, 16, palette.text, true));
        if (description != null && !description.isEmpty()) {
            TextView secondary = text(context, description, 14, palette.secondary, false);
            secondary.setPadding(0, dp(context, 3), 0, 0);
            group.addView(secondary);
        }
        return group;
    }

    private static LinearLayout card(Context context, ClinkPalette palette, boolean interactive) {
        LinearLayout row = new LinearLayout(context);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(dp(context, 60));
        row.setPaddingRelative(dp(context, 14), dp(context, 9), dp(context, 14), dp(context, 9));
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(MATCH, WRAP);
        layout.bottomMargin = dp(context, 7);
        row.setLayoutParams(layout);
        GradientDrawable base = shape(palette.surface, dp(context, 12), dp(context, 1), palette.border);
        row.setBackground(interactive
                ? new RippleDrawable(ColorStateList.valueOf(RIPPLE), base, null)
                : base);
        return row;
    }

    private static GradientDrawable shape(int color, int radius, int strokeWidth, int stroke) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        if (strokeWidth > 0) {
            drawable.setStroke(strokeWidth, stroke);
        }
        return drawable;
    }

    private static LinearLayout column(Context context) {
        LinearLayout layout = new LinearLayout(context);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private static TextView text(Context context, String label, int size, int color, boolean bold) {
        TextView view = new TextView(context);
        view.setText(label);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return view;
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }
}

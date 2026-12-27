package com.redechoes.ui.theme;

import com.jme3.math.ColorRGBA;
import com.jme3.math.Vector3f;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.GuiGlobals;
import com.simsilica.lemur.Insets3f;
import com.simsilica.lemur.Label;
import com.simsilica.lemur.component.QuadBackgroundComponent;
import com.simsilica.lemur.style.BaseStyles;
import com.simsilica.lemur.style.ElementId;
import com.simsilica.lemur.style.Styles;

public final class RedEchoesTheme {

    public static final String STYLE = "glass";
    public static final String DANGER = "danger";
    public static final ElementId TITLE = new ElementId("menuTitle");

    private static final ColorRGBA PANEL_BG  = new ColorRGBA(0.06f, 0.06f, 0.08f, 0.82f);
    private static final ColorRGBA BUTTON_BG = new ColorRGBA(0.14f, 0.12f, 0.14f, 0.90f);
    private static final ColorRGBA ACCENT    = new ColorRGBA(0.65f, 0.12f, 0.15f, 0.95f);
    private static final ColorRGBA TEXT      = new ColorRGBA(0.93f, 0.91f, 0.90f, 1.0f);
    private static final ColorRGBA TITLE_RED = new ColorRGBA(0.85f, 0.18f, 0.20f, 1.0f);

    private RedEchoesTheme() {}

    /** Call once, right after GuiGlobals.initialize. */
    public static void initialize() {
        BaseStyles.loadGlassStyle();
        Styles styles = GuiGlobals.getInstance().getStyles();

        styles.getSelector(STYLE).set("fontSize", 18);

        var container = styles.getSelector(Container.ELEMENT_ID, STYLE);
        container.set("background", new QuadBackgroundComponent(PANEL_BG));
        container.set("insets", new Insets3f(18, 22, 18, 22));

        var label = styles.getSelector(Label.ELEMENT_ID, STYLE);
        label.set("color", TEXT);
        label.set("insets", new Insets3f(4, 4, 8, 4));

        var title = styles.getSelector(TITLE.getId(), STYLE);
        title.set("color", TITLE_RED);
        title.set("fontSize", 26);
        title.set("insets", new Insets3f(4, 4, 8, 4));

        button(styles, STYLE, BUTTON_BG);
        button(styles, DANGER, ACCENT);

        styles.setDefaultStyle(STYLE);
    }

    private static void button(Styles styles, String style, ColorRGBA bg) {
        var s = styles.getSelector(Button.ELEMENT_ID, style);
        s.set("color", TEXT);
        s.set("background", new QuadBackgroundComponent(bg));
        s.set("insets", new Insets3f(8, 16, 8, 16));
        s.set("preferredSize", new Vector3f(220, 42, 0));
    }
}
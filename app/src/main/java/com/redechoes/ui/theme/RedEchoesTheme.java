package com.redechoes.ui.theme;

import com.jme3.math.ColorRGBA;
import com.jme3.font.BitmapFont;
import com.jme3.math.Vector3f;
import com.simsilica.lemur.HAlignment;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.GuiGlobals;
import com.simsilica.lemur.Insets3f;
import com.simsilica.lemur.Label;
import com.simsilica.lemur.component.QuadBackgroundComponent;
import com.simsilica.lemur.style.BaseStyles;
import com.simsilica.lemur.style.ElementId;
import com.simsilica.lemur.style.Styles;

/**
 * Global Lemur styles. Colors come from the Red Echoes color palette.
 */
public final class RedEchoesTheme {

    public static final String STYLE = "glass";
    public static final String DANGER = "danger";
    public static final ElementId TITLE = new ElementId("menuTitle");
    public static final ElementId DIALOG = new ElementId("dialog");
    public static final ElementId SIDE_PANEL = new ElementId("sidePanel");
    public static final ElementId MENU_BUTTON = new ElementId("menuButton");
    public static final ElementId MENU_EXIT = new ElementId("menuExit");

    // Bitmap fonts generated from OFL fonts (Bebas Neue, Oswald), see Interface/Fonts/licenses
    private static final String TITLE_FONT = "Interface/Fonts/RedEchoesTitle.fnt";
    private static final String UI_FONT = "Interface/Fonts/RedEchoesUI.fnt";

    // Palette principale / Cielo e atmosfera / Dettagli e accenti
    private static final ColorRGBA PANEL_BG    = hex("#4E2D6F", 0.90f);
    private static final ColorRGBA DIALOG_BG   = hex("#6A1B6D", 1.00f);
    private static final ColorRGBA BUTTON_BG   = hex("#8B0F3C", 0.95f);
    private static final ColorRGBA DANGER_BG   = hex("#D4143A", 0.95f);
    private static final ColorRGBA TEXT        = hex("#F1B7B7", 1.00f);
    private static final ColorRGBA BUTTON_TEXT = hex("#FFF0F3", 1.00f);
    private static final ColorRGBA HIGHLIGHT   = hex("#5FD3FF", 1.00f);
    private static final ColorRGBA TITLE_COLOR = hex("#F75C7E", 1.00f);
    private static final ColorRGBA CLICK_AREA  = new ColorRGBA(0, 0, 0, 0);

    private RedEchoesTheme() {}

    /** Call once, right after GuiGlobals.initialize. */
    public static void initialize() {
        BaseStyles.loadGlassStyle();
        Styles styles = GuiGlobals.getInstance().getStyles();

        BitmapFont uiFont = GuiGlobals.getInstance().loadFont(UI_FONT);
        BitmapFont titleFont = GuiGlobals.getInstance().loadFont(TITLE_FONT);

        styles.getSelector(STYLE).set("font", uiFont);
        styles.getSelector(STYLE).set("fontSize", 22);

        var container = styles.getSelector(Container.ELEMENT_ID, STYLE);
        container.set("background", new QuadBackgroundComponent(PANEL_BG));
        container.set("insets", new Insets3f(18, 22, 18, 22));

        var dialog = styles.getSelector(DIALOG.getId(), STYLE);
        dialog.set("background", new QuadBackgroundComponent(DIALOG_BG));
        dialog.set("insets", new Insets3f(18, 22, 18, 22));

        var label = styles.getSelector(Label.ELEMENT_ID, STYLE);
        label.set("color", TEXT);
        label.set("insets", new Insets3f(4, 4, 8, 4));

        var title = styles.getSelector(TITLE.getId(), STYLE);
        title.set("font", titleFont);
        title.set("color", TITLE_COLOR);
        title.set("fontSize", 72);
        title.set("textHAlignment", HAlignment.Center);
        title.set("insets", new Insets3f(0, 4, 40, 4));

        var sidePanel = styles.getSelector(SIDE_PANEL.getId(), STYLE);
        sidePanel.set("background", new QuadBackgroundComponent(PANEL_BG));
        sidePanel.set("insets", new Insets3f(80, 30, 30, 30));

        menuButton(styles, MENU_BUTTON, BUTTON_TEXT);
        menuButton(styles, MENU_EXIT, TITLE_COLOR);

        button(styles, STYLE, BUTTON_BG);
        button(styles, DANGER, DANGER_BG);

        styles.setDefaultStyle(STYLE);
    }

    private static void button(Styles styles, String style, ColorRGBA bg) {
        var s = styles.getSelector(Button.ELEMENT_ID, style);
        s.set("color", BUTTON_TEXT);
        s.set("highlightColor", HIGHLIGHT);
        s.set("focusColor", HIGHLIGHT);
        s.set("background", new QuadBackgroundComponent(bg));
        s.set("insets", new Insets3f(8, 16, 8, 16));
        s.set("preferredSize", new Vector3f(220, 42, 0));
    }

    /** Main menu entries: text only, no frame, highlighted on hover. */
    private static void menuButton(Styles styles, ElementId id, ColorRGBA color) {
        var s = styles.getSelector(id.getId(), STYLE);
        s.set("color", color);
        s.set("highlightColor", HIGHLIGHT);
        s.set("focusColor", HIGHLIGHT);
        s.set("fontSize", 28);
        s.set("textHAlignment", HAlignment.Center);
        // Invisible but present: Lemur only clicks on geometry, without it only the letters react.
        s.set("background", new QuadBackgroundComponent(CLICK_AREA));
        s.set("insets", new Insets3f(6, 8, 6, 8));
    }

    /** Converts "#RRGGBB" from the palette into a jME color. */
    private static ColorRGBA hex(String rgb, float alpha) {
        int value = Integer.parseInt(rgb.substring(1), 16);
        return new ColorRGBA(
                ((value >> 16) & 0xFF) / 255f,
                ((value >> 8) & 0xFF) / 255f,
                (value & 0xFF) / 255f,
                alpha);
    }
}
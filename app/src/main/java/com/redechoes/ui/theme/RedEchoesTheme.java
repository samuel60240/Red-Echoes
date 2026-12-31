package com.redechoes.ui.theme;

import com.jme3.math.ColorRGBA;
import com.jme3.font.BitmapFont;
import com.jme3.math.Vector3f;
import com.simsilica.lemur.HAlignment;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.GuiGlobals;
import com.simsilica.lemur.Insets3f;
import com.simsilica.lemur.Checkbox;
import com.simsilica.lemur.Label;
import com.simsilica.lemur.Slider;
import com.simsilica.lemur.TabbedPanel;
import com.simsilica.lemur.TextField;
import com.simsilica.lemur.VAlignment;
import com.simsilica.lemur.component.IconComponent;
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
    public static final ElementId WINDOW_TITLE = new ElementId("windowTitle");
    public static final ElementId SETTING_ROW = new ElementId("settingRow");
    public static final ElementId SETTING_LABEL = new ElementId("settingLabel");
    public static final ElementId SETTING_VALUE = new ElementId("settingValue");
    public static final ElementId BUTTON_ROW = new ElementId("buttonRow");
    public static final String PRIMARY = "primary";
    public static final ElementId TAB_PAGE = new ElementId("tabPage");
    public static final ElementId SELECTOR_LEFT = new ElementId("selectorLeft");
    public static final ElementId SELECTOR_RIGHT = new ElementId("selectorRight");
    public static final ElementId SELECTOR_VALUE = new ElementId("selectorValue");
    public static final ElementId KEY_BIND = new ElementId("keyBind");
    /** Fixed width of the main menu side panel, wide enough for the title. */
    public static final float SIDE_PANEL_WIDTH = 360f;

    // Grid of the options rows: [label][control ............][value]
    // Every control starts at the same x and the whole control part has the same width.
    public static final float LABEL_WIDTH = 160f;
    public static final float CONTROL_WIDTH = 364f;
    private static final float VALUE_WIDTH = 64f;
    private static final float ARROW_WIDTH = 44f;
    private static final float ROW_HEIGHT = 34f;

    // Checkbox icons drawn white, colored by the theme
    private static final String CHECK_ON = "Interface/Widgets/check-on.png";
    private static final String CHECK_OFF = "Interface/Widgets/check-off.png";
    private static final String SLIDER_MINUS = "Interface/Widgets/slider-minus.png";
    private static final String SLIDER_PLUS = "Interface/Widgets/slider-plus.png";
    private static final String ARROW_LEFT = "Interface/Widgets/arrow-left.png";
    private static final String ARROW_RIGHT = "Interface/Widgets/arrow-right.png";

    // Bitmap fonts generated from OFL fonts (Bebas Neue, Oswald), see Interface/Fonts/licenses
    private static final String TITLE_FONT = "Interface/Fonts/RedEchoesTitle.fnt";
    private static final String UI_FONT = "Interface/Fonts/RedEchoesUI.fnt";

    // Palette principale / Cielo e atmosfera / Dettagli e accenti
    private static final ColorRGBA PANEL_BG    = hex("#4E2D6F", 0.92f);
    private static final ColorRGBA DIALOG_BG   = hex("#6A1B6D", 1.00f);
    private static final ColorRGBA BUTTON_BG   = hex("#8B0F3C", 0.95f);
    private static final ColorRGBA DANGER_BG   = hex("#D4143A", 0.95f);
    private static final ColorRGBA TEXT        = hex("#F1B7B7", 1.00f);
    private static final ColorRGBA BUTTON_TEXT = hex("#FFF0F3", 1.00f);
    private static final ColorRGBA HIGHLIGHT   = hex("#5FD3FF", 1.00f);
    private static final ColorRGBA TITLE_COLOR = hex("#F75C7E", 1.00f);
    private static final ColorRGBA CLICK_AREA  = new ColorRGBA(0, 0, 0, 0);
    private static final ColorRGBA TRACK_BG    = hex("#3F4F7A", 0.95f);
    private static final ColorRGBA FIELD_BG    = hex("#1F4A5A", 0.95f);
    private static final ColorRGBA THUMB       = hex("#F75C7E", 1.00f);
    private static final ColorRGBA PRIMARY_BG  = hex("#B2186B", 0.95f);
    private static final ColorRGBA TAB_BG      = hex("#6A1B6D", 0.95f);

    private RedEchoesTheme() {}

    /** Call once, right after GuiGlobals.initialize. */
    public static void initialize() {
        BaseStyles.loadGlassStyle();
        Styles styles = GuiGlobals.getInstance().getStyles();

        BitmapFont uiFont = GuiGlobals.getInstance().loadFont(UI_FONT);
        BitmapFont titleFont = GuiGlobals.getInstance().loadFont(TITLE_FONT);

        // "danger" and "primary" are separate Lemur styles: they need the font too
        for (String style : new String[] {STYLE, DANGER, PRIMARY}) {
            styles.getSelector(style).set("font", uiFont);
            styles.getSelector(style).set("fontSize", 22);
        }

        var container = styles.getSelector(Container.ELEMENT_ID, STYLE);
        container.set("background", padded(PANEL_BG, 22, 18));
        container.set("insets", new Insets3f(18, 22, 18, 22));

        var dialog = styles.getSelector(DIALOG.getId(), STYLE);
        dialog.set("background", padded(DIALOG_BG, 22, 18));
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
        sidePanel.set("background", padded(PANEL_BG, 30, 60));
        sidePanel.set("insets", new Insets3f(0, 0, 0, 0));

        menuButton(styles, MENU_BUTTON, BUTTON_TEXT);
        menuButton(styles, MENU_EXIT, TITLE_COLOR);

        button(styles, STYLE, BUTTON_BG);
        button(styles, DANGER, DANGER_BG);
        button(styles, PRIMARY, PRIMARY_BG);

        windows(styles, titleFont);
        settings(styles);
        tabs(styles);
        selectors(styles);

        styles.setDefaultStyle(STYLE);
    }

    private static void button(Styles styles, String style, ColorRGBA bg) {
        var s = styles.getSelector(Button.ELEMENT_ID, style);
        s.set("color", BUTTON_TEXT);
        s.set("highlightColor", HIGHLIGHT);
        s.set("focusColor", HIGHLIGHT);
        s.set("background", new QuadBackgroundComponent(bg));
        s.set("insets", new Insets3f(8, 16, 8, 16));
        s.set("textHAlignment", HAlignment.Center);
        s.set("textVAlignment", VAlignment.Center);
    }

    /** Titles and button rows of the windows opened from the menu (options, dialogs). */
    private static void windows(Styles styles, BitmapFont titleFont) {
        var title = styles.getSelector(WINDOW_TITLE.getId(), STYLE);
        title.set("font", titleFont);
        title.set("fontSize", 44);
        title.set("color", TITLE_COLOR);
        title.set("textHAlignment", HAlignment.Center);
        title.set("insets", new Insets3f(0, 4, 16, 4));

        var row = styles.getSelector(BUTTON_ROW.getId(), STYLE);
        row.set("background", null);
        row.set("insets", new Insets3f(16, 0, 0, 0));
    }

    /** Rows of the options window: label, control, value. */
    private static void settings(Styles styles) {
        var row = styles.getSelector(SETTING_ROW.getId(), STYLE);
        row.set("background", null);
        row.set("insets", new Insets3f(4, 0, 4, 0));

        var label = styles.getSelector(SETTING_LABEL.getId(), STYLE);
        label.set("color", TEXT);
        label.set("textVAlignment", VAlignment.Center);
        label.set("preferredSize", new Vector3f(LABEL_WIDTH, ROW_HEIGHT, 0));
        label.set("insets", new Insets3f(0, 0, 0, 0));

        var value = styles.getSelector(SETTING_VALUE.getId(), STYLE);
        value.set("color", BUTTON_TEXT);
        value.set("textHAlignment", HAlignment.Right);
        value.set("textVAlignment", VAlignment.Center);
        value.set("preferredSize", new Vector3f(VALUE_WIDTH, ROW_HEIGHT, 0));

        // Slider: dark track, round-ish pink thumb, small +/- buttons
        var slider = styles.getSelector(Slider.ELEMENT_ID, STYLE);
        slider.set("background", new QuadBackgroundComponent(TRACK_BG));
        // Insets sit outside the background in Lemur: keep them 0 so the track starts on the grid line
        slider.set("insets", new Insets3f(0, 0, 0, 0));
        slider.set("preferredSize", new Vector3f(CONTROL_WIDTH - VALUE_WIDTH, ROW_HEIGHT, 0));

        var thumb = styles.getSelector(Slider.ELEMENT_ID + "." + Slider.THUMB_ID, STYLE);
        thumb.set("text", "");
        thumb.set("background", new QuadBackgroundComponent(THUMB));
        thumb.set("preferredSize", new Vector3f(14, 22, 0));
        thumb.set("insets", new Insets3f(0, 0, 0, 0));

        String[][] sides = {{Slider.LEFT_ID, SLIDER_MINUS}, {Slider.RIGHT_ID, SLIDER_PLUS}};
        for (String[] pair : sides) {
            var side = styles.getSelector(Slider.ELEMENT_ID + "." + pair[0], STYLE);
            // Drawn icons instead of "-"/"+" text: the font puts the signs below the middle
            side.set("text", "");
            side.set("icon", centeredIcon(pair[1], BUTTON_TEXT));
            side.set("background", padded(BUTTON_BG, 8, 2));
            side.set("color", BUTTON_TEXT);
            side.set("highlightColor", HIGHLIGHT);
            side.set("fontSize", 20);
            side.set("insets", new Insets3f(0, 8, 0, 8));
            side.set("textHAlignment", HAlignment.Center);
            side.set("textVAlignment", VAlignment.Center);
        }

        // Checkbox: own square icons in the palette colors
        var checkbox = styles.getSelector(Checkbox.ELEMENT_ID, STYLE);
        checkbox.set("color", TEXT);
        checkbox.set("highlightColor", HIGHLIGHT);
        checkbox.set("onView", checkIcon(CHECK_ON, THUMB));
        checkbox.set("offView", checkIcon(CHECK_OFF, TEXT));
        checkbox.set("textVAlignment", VAlignment.Center);
        checkbox.set("textHAlignment", HAlignment.Left);
        checkbox.set("preferredSize", new Vector3f(CONTROL_WIDTH, ROW_HEIGHT, 0));

        var field = styles.getSelector(TextField.ELEMENT_ID, STYLE);
        field.set("background", padded(FIELD_BG, 8, 6));
        field.set("color", BUTTON_TEXT);
        field.set("insets", new Insets3f(0, 0, 0, 0));
    }

    /** Tabs of the options window: the selected tab text is highlighted. */
    private static void tabs(Styles styles) {
        styles.getSelector(TabbedPanel.ELEMENT_ID.getId(), STYLE).set("activationColor", HIGHLIGHT);

        var buttons = styles.getSelector(TabbedPanel.ELEMENT_ID.getId() + ".tabButtons", STYLE);
        buttons.set("background", null);

        var content = styles.getSelector(TabbedPanel.ELEMENT_ID.getId() + ".container", STYLE);
        content.set("background", padded(TAB_BG, 16, 12));

        var tab = styles.getSelector("tab.button", STYLE);
        tab.set("background", padded(TAB_BG, 14, 4));
        tab.set("color", TEXT);
        tab.set("highlightColor", HIGHLIGHT);
        tab.set("insets", new Insets3f(0, 0, 0, 4));
        tab.set("textHAlignment", HAlignment.Center);
        tab.set("textVAlignment", VAlignment.Center);

        var page = styles.getSelector(TAB_PAGE.getId(), STYLE);
        page.set("background", null);
    }

    /** "< value >" selectors and key binding buttons. */
    private static void selectors(Styles styles) {
        String[][] arrows = {{SELECTOR_LEFT.getId(), ARROW_LEFT}, {SELECTOR_RIGHT.getId(), ARROW_RIGHT}};
        for (String[] pair : arrows) {
            var arrow = styles.getSelector(pair[0], STYLE);
            arrow.set("icon", centeredIcon(pair[1], BUTTON_TEXT));
            arrow.set("background", new QuadBackgroundComponent(BUTTON_BG));
            arrow.set("preferredSize", new Vector3f(ARROW_WIDTH, ROW_HEIGHT, 0));
            arrow.set("highlightColor", HIGHLIGHT);
        }

        var value = styles.getSelector(SELECTOR_VALUE.getId(), STYLE);
        value.set("color", BUTTON_TEXT);
        value.set("textHAlignment", HAlignment.Center);
        value.set("textVAlignment", VAlignment.Center);
        value.set("preferredSize", new Vector3f(CONTROL_WIDTH - 2 * ARROW_WIDTH, ROW_HEIGHT, 0));

        var key = styles.getSelector(KEY_BIND.getId(), STYLE);
        key.set("background", padded(FIELD_BG, 10, 4));
        key.set("color", BUTTON_TEXT);
        key.set("highlightColor", HIGHLIGHT);
        key.set("textHAlignment", HAlignment.Center);
        key.set("textVAlignment", VAlignment.Center);
        key.set("preferredSize", new Vector3f(CONTROL_WIDTH, ROW_HEIGHT, 0));
    }

    /** Background with inner padding (margin) on the left/right and top/bottom. */
    private static QuadBackgroundComponent padded(ColorRGBA color, float x, float y) {
        QuadBackgroundComponent background = new QuadBackgroundComponent(color);
        background.setMargin(x, y);
        return background;
    }

    private static IconComponent centeredIcon(String path, ColorRGBA color) {
        IconComponent icon = new IconComponent(path, 1f, 0, 0, 1f, false);
        icon.setColor(color);
        icon.setHAlignment(HAlignment.Center);
        icon.setVAlignment(VAlignment.Center);
        return icon;
    }

    private static IconComponent checkIcon(String path, ColorRGBA color) {
        IconComponent icon = new IconComponent(path, 1f, 0, 0, 1f, false);
        icon.setColor(color);
        icon.setMargin(0, 0);
        icon.setHAlignment(HAlignment.Left);
        icon.setVAlignment(VAlignment.Center);
        return icon;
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

    /**
     * Converts "#RRGGBB" from the palette into a jME color.
     * jME renders with gamma correction, so palette (sRGB) values are converted to linear;
     * without it every color looks paler than in the palette.
     */
    private static ColorRGBA hex(String rgb, float alpha) {
        int value = Integer.parseInt(rgb.substring(1), 16);
        return new ColorRGBA().setAsSrgb(
                ((value >> 16) & 0xFF) / 255f,
                ((value >> 8) & 0xFF) / 255f,
                (value & 0xFF) / 255f,
                alpha);
    }
}

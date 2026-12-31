package com.redechoes.ui.widget;

import com.jme3.input.KeyNames;
import com.redechoes.ui.theme.RedEchoesTheme;
import com.simsilica.lemur.Axis;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.FillMode;
import com.simsilica.lemur.Label;
import com.simsilica.lemur.component.SpringGridLayout;
import java.util.function.IntConsumer;

/**
 * Row "action   [KEY]": click the key, then press a new one. Escape cancels.
 * Listening to the keyboard is done by {@link KeyCapture}, not by the widget.
 */
public class KeyBindWidget extends Container {
    private static final String WAITING = "PRESS A KEY";

    private final KeyCapture capture;
    private final Button keyButton;
    private IntConsumer listener = k -> { };
    private int keyCode;

    public KeyBindWidget(String action, int initialKey, KeyCapture capture) {
        super(new SpringGridLayout(Axis.X, Axis.Y, FillMode.None, FillMode.Even), RedEchoesTheme.SETTING_ROW);
        this.capture = capture;
        this.keyCode = initialKey;

        addChild(new Label(action, RedEchoesTheme.SETTING_LABEL));
        keyButton = addChild(new Button(keyName(initialKey), RedEchoesTheme.KEY_BIND));
        keyButton.addClickCommands(source -> startWaiting());
    }

    private void startWaiting() {
        keyButton.setText(WAITING);
        capture.captureNextKey(this::bind, () -> keyButton.setText(keyName(keyCode)));
    }

    private void bind(int code) {
        keyCode = code;
        keyButton.setText(keyName(code));
        listener.accept(code);
    }

    private static String keyName(int code) {
        String name = KeyNames.getName(code);
        return name == null ? "KEY " + code : name.toUpperCase();
    }

    public int getKeyCode() { return keyCode; }
    public void setListener(IntConsumer l) { this.listener = l; }
}

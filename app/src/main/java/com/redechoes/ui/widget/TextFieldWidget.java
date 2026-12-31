// TextFieldWidget.java
package com.redechoes.ui.widget;

import com.redechoes.ui.theme.RedEchoesTheme;
import com.jme3.math.Vector3f;
import com.simsilica.lemur.*;
import com.simsilica.lemur.component.SpringGridLayout;
import java.util.function.Consumer;

public class TextFieldWidget extends Container {
    private final TextField field;
    private Consumer<String> listener = s -> { };
    private String value;

    public TextFieldWidget(String title, String initial, float width) {
        super(new SpringGridLayout(Axis.X, Axis.Y, FillMode.None, FillMode.Even), RedEchoesTheme.SETTING_ROW);
        addChild(new Label(title, RedEchoesTheme.SETTING_LABEL));
        field = addChild(new TextField(initial));
        Vector3f s = field.getPreferredSize();
        field.setPreferredSize(new Vector3f(width, s.y, s.z));
        value = initial;
        addControl(new PollControl(this::poll));
    }

    private void poll() {
        String v = field.getText();
        if (!v.equals(value)) { value = v; listener.accept(v); }
    }

    public String getValue() { return value; }
    public void setValue(String s) { field.setText(s); }
    public void setListener(Consumer<String> l) { this.listener = l; }
}
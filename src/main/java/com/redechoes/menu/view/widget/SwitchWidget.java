// SwitchWidget.java
package com.redechoes.menu.view.widget;

import com.simsilica.lemur.*;
import com.simsilica.lemur.component.SpringGridLayout;
import java.util.function.Consumer;

public class SwitchWidget extends Container {
    private final Checkbox checkbox;
    private Consumer<Boolean> listener = v -> { };
    private boolean value;

    public SwitchWidget(String title, boolean initial) {
        super(new SpringGridLayout(Axis.X, Axis.Y));
        checkbox = addChild(new Checkbox(title));
        checkbox.setChecked(initial);
        value = initial;
        addControl(new PollControl(this::poll));
    }

    private void poll() {
        boolean v = checkbox.isChecked();
        if (v != value) { value = v; listener.accept(v); }
    }

    public boolean getValue() { return value; }
    public void setValue(boolean v) { checkbox.setChecked(v); }
    public void setListener(Consumer<Boolean> l) { this.listener = l; }
}
// IntSliderWidget.java
package com.redechoes.menu.view.widget;

import com.jme3.math.Vector3f;
import com.simsilica.lemur.*;
import com.simsilica.lemur.component.SpringGridLayout;
import java.util.function.IntConsumer;

public class IntSliderWidget extends Container {
    private final int min, max;
    private final DefaultRangedValueModel model;
    private final Label valueLabel;
    private IntConsumer listener = v -> { };
    private int value;

    public IntSliderWidget(String title, int min, int max, int initial) {
        super(new SpringGridLayout(Axis.X, Axis.Y));
        this.min = min;
        this.max = max;
        this.value = clamp(initial);
        addChild(new Label(title));
        model = new DefaultRangedValueModel(min, max, value);
        Slider slider = new Slider(model);
        Vector3f s = slider.getPreferredSize();          // размер из стиля
        slider.setPreferredSize(new Vector3f(s.x, s.y * 0.5f, s.z));   // ширину не трогаем
        addChild(slider);
        valueLabel = addChild(new Label(String.valueOf(value)));
        addControl(new PollControl(this::poll));
    }

    private void poll() {
        int v = clamp((int) Math.round(model.getValue()));
        if (v != model.getValue()) model.setValue(v);   // примагничиваем к целому
        if (v != value) {
            value = v;
            valueLabel.setText(String.valueOf(v));
            listener.accept(v);
        }
    }

    private int clamp(int v) { return Math.max(min, Math.min(max, v)); }

    public int getValue() { return value; }
    public void setValue(int v) { model.setValue(clamp(v)); }
    public void setListener(IntConsumer l) { this.listener = l; }
}
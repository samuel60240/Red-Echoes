package com.redechoes.ui.widget;

import com.redechoes.ui.theme.RedEchoesTheme;
import com.simsilica.lemur.Axis;
import com.simsilica.lemur.Button;
import com.simsilica.lemur.Container;
import com.simsilica.lemur.FillMode;
import com.simsilica.lemur.Label;
import com.simsilica.lemur.component.SpringGridLayout;
import java.util.List;
import java.util.function.Consumer;

/**
 * Row "title   < value >": the arrows step through a fixed list of choices (wraps around).
 */
public class SelectorWidget extends Container {
    private final List<String> choices;
    private final Label valueLabel;
    private Consumer<String> listener = v -> { };
    private int index;

    public SelectorWidget(String title, List<String> choices, int initialIndex) {
        super(new SpringGridLayout(Axis.X, Axis.Y, FillMode.None, FillMode.Even), RedEchoesTheme.SETTING_ROW);
        this.choices = List.copyOf(choices);
        this.index = Math.floorMod(initialIndex, this.choices.size());

        addChild(new Label(title, RedEchoesTheme.SETTING_LABEL));
        Button previous = addChild(new Button("", RedEchoesTheme.SELECTOR_LEFT));
        valueLabel = addChild(new Label(this.choices.get(index), RedEchoesTheme.SELECTOR_VALUE));
        Button next = addChild(new Button("", RedEchoesTheme.SELECTOR_RIGHT));

        previous.addClickCommands(source -> step(-1));
        next.addClickCommands(source -> step(1));
    }

    private void step(int delta) {
        index = Math.floorMod(index + delta, choices.size());
        valueLabel.setText(choices.get(index));
        listener.accept(choices.get(index));
    }

    public String getValue() { return choices.get(index); }
    public int getIndex() { return index; }
    public void setListener(Consumer<String> l) { this.listener = l; }
}

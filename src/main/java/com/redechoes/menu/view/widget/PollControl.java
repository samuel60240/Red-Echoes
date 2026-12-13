// PollControl.java
package com.redechoes.menu.view.widget;

import com.jme3.renderer.RenderManager;
import com.jme3.renderer.ViewPort;
import com.jme3.scene.control.AbstractControl;

class PollControl extends AbstractControl {
    private final Runnable action;
    PollControl(Runnable action) { this.action = action; }
    @Override protected void controlUpdate(float tpf) { action.run(); }
    @Override protected void controlRender(RenderManager rm, ViewPort vp) { }
}
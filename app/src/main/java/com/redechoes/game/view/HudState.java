package com.redechoes.game.view;

import com.jme3.app.Application;
import com.jme3.app.state.BaseAppState;
import com.jme3.font.BitmapFont;
import com.jme3.font.BitmapText;
import com.jme3.material.Material;
import com.jme3.math.ColorRGBA;
import com.jme3.renderer.Camera;
import com.jme3.scene.Geometry;
import com.jme3.scene.Node;
import com.jme3.scene.shape.Quad;

/** Crosshair, prompt and short messages. Nothing is shown while it is disabled: in pause and in the menu. */
public class HudState extends BaseAppState {

    private static final float MESSAGE_SECONDS = 3f;

    // Sizes in pixels, heights as a fraction of the screen
    private static final float CROSSHAIR_SIZE = 4f;
    private static final float PROMPT_HEIGHT = 0.42f;
    private static final float MESSAGE_HEIGHT = 0.2f;

    private final Node guiNode;
    private final Node hud = new Node("Hud");
    private Geometry crosshair;
    private BitmapText prompt;
    private BitmapText message;
    private float messageTime;

    public HudState(Node guiNode) {
        this.guiNode = guiNode;
        setEnabled(false);
    }

    public void showPrompt(String text) {
        setText(prompt, text);
    }

    public void hidePrompt() {
        showPrompt("");
    }

    /** Shows the text for a few seconds, in place of the previous message. */
    public void showMessage(String text) {
        setText(message, text);
        messageTime = MESSAGE_SECONDS;
    }

    public void clear() {
        hidePrompt();
        showMessage("");
    }

    @Override
    public void update(float tpf) {
        if (messageTime > 0f) {
            messageTime -= tpf;
            if (messageTime <= 0f) {
                showMessage("");
            }
        }
        layout(); // the size of the window can change at any time
    }

    @Override
    protected void initialize(Application app) {
        BitmapFont font = app.getAssetManager().loadFont("Interface/Fonts/Default.fnt");
        prompt = new BitmapText(font);
        message = new BitmapText(font);
        hud.attachChild(prompt);
        hud.attachChild(message);

        crosshair = new Geometry("Crosshair", new Quad(CROSSHAIR_SIZE, CROSSHAIR_SIZE));
        Material material = new Material(app.getAssetManager(), "Common/MatDefs/Misc/Unshaded.j3md");
        material.setColor("Color", ColorRGBA.White);
        crosshair.setMaterial(material);
        hud.attachChild(crosshair);
        layout();
    }

    @Override
    protected void cleanup(Application app) {
        hud.detachAllChildren();
    }

    @Override
    protected void onEnable() {
        guiNode.attachChild(hud);
    }

    @Override
    protected void onDisable() {
        hud.removeFromParent();
    }

    private void setText(BitmapText target, String text) {
        if (!text.equals(target.getText())) { // the prompt is set at every frame
            target.setText(text);
            layout();
        }
    }

    /** Places everything according to the current size of the window. */
    private void layout() {
        Camera camera = getApplication().getCamera();
        float width = camera.getWidth();
        float height = camera.getHeight();
        crosshair.setLocalTranslation((width - CROSSHAIR_SIZE) / 2f, (height - CROSSHAIR_SIZE) / 2f, 0f);
        prompt.setLocalTranslation((width - prompt.getLineWidth()) / 2f, height * PROMPT_HEIGHT, 0f);
        message.setLocalTranslation((width - message.getLineWidth()) / 2f, height * MESSAGE_HEIGHT, 0f);
    }
}

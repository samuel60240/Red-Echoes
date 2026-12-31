package com.redechoes.ui.menu.view;

import com.jme3.asset.AssetManager;
import com.jme3.scene.Node;
import com.jme3.texture.Texture;
import com.jme3.texture.Texture2D;
import com.jme3.ui.Picture;

/**
 * Full-screen picture behind the menu windows. Covers the screen and crops the extra part.
 */
public class MenuBackground {

    private static final float BEHIND_WINDOWS = -10f;

    private final Node guiNode;
    private final Picture picture = new Picture("MenuBackground");

    public MenuBackground(AssetManager assets, String imagePath, Node guiNode,
                          float screenWidth, float screenHeight) {
        this.guiNode = guiNode;

        Texture texture = assets.loadTexture(imagePath);
        picture.setTexture(assets, (Texture2D) texture, false);

        float imageWidth = texture.getImage().getWidth();
        float imageHeight = texture.getImage().getHeight();
        float scale = Math.max(screenWidth / imageWidth, screenHeight / imageHeight);
        float width = imageWidth * scale;
        float height = imageHeight * scale;

        picture.setWidth(width);
        picture.setHeight(height);
        picture.setLocalTranslation((screenWidth - width) / 2f, (screenHeight - height) / 2f, BEHIND_WINDOWS);
    }

    public void show() {
        guiNode.attachChild(picture);
    }

    public void close() {
        picture.removeFromParent();
    }
}

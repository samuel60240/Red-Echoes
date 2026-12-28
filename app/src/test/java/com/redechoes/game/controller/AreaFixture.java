package com.redechoes.game.controller;

import com.jme3.asset.DesktopAssetManager;
import com.jme3.bullet.BulletAppState;
import com.jme3.font.BitmapText;
import com.jme3.scene.Node;
import com.redechoes.game.model.MarkerType;
import com.redechoes.game.view.HudState;
import com.redechoes.game.view.WorldView;

import java.util.List;

/** Builds the area classes for the tests, connected as in the real game. */
final class AreaFixture {

    static final PlaceholderMarkerParser PARSER = new PlaceholderMarkerParser();

    private AreaFixture() {
    }

    static WorldView newWorldView(Node rootNode) {
        return new WorldView(rootNode, new DesktopAssetManager(true), PARSER::toUserData);
    }

    static AreaController newAreaController(WorldView worldView, BulletAppState physics) {
        return newAreaController(worldView, physics, new HudState(new Node("gui")));
    }

    static AreaController newAreaController(WorldView worldView, BulletAppState physics, HudState hud) {
        MarkerBehaviourFactory behaviours = new MarkerBehaviourFactory();
        AreaController areas = new AreaController(worldView, physics, new MapScanner(PARSER), behaviours);
        behaviours.register(MarkerType.DOOR, marker -> new DoorControl(marker, areas::changeArea));
        behaviours.register(MarkerType.EQUIPMENT, marker -> new CollectibleControl(marker, worldView, hud));
        behaviours.register(MarkerType.CLUE, marker -> new CollectibleControl(marker, worldView, hud));
        return areas;
    }

    /** Texts of the HUD that are on the screen. */
    static List<String> shownTexts(Node guiNode) {
        return guiNode.descendantMatches(BitmapText.class).stream()
                .map(BitmapText::getText)
                .filter(text -> !text.isEmpty())
                .toList();
    }
}

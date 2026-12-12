package com.redechoes.menu.controller;

public interface MenuActionTarget {
    void onNewGame();
    void onLoadGame();
    void onContinueGame();
    void onOption();
    void onExit();
}
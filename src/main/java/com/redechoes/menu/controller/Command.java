package com.redechoes.menu.controller;

/**
 * Azione eseguita da un bottone del menu principale (pattern Command).
 * Vedi docs/uml/menu/architetture.puml.
 */
public interface Command {

    void execute();
}

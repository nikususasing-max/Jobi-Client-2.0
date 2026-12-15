package com.jobi.client.module;

public enum Category {
    COMBAT("Combat"),
    PLAYER("Player"),
    MOVEMENT("Movement"),
    RENDER("Render"),
    WORLD("World"),
    MISC("Misc"),
    MACRO("Macros");

    public final String title;

    Category(String title) {
        this.title = title;
    }
}

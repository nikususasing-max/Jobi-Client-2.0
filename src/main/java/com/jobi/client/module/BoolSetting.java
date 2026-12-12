package com.jobi.client.module;

public final class BoolSetting {
    public final String name;
    private boolean value;

    public BoolSetting(String name, boolean value) {
        this.name = name;
        this.value = value;
    }

    public boolean get() {
        return value;
    }

    public void set(boolean value) {
        this.value = value;
    }

    public void toggle() {
        value = !value;
    }
}

package com.jobi.client.module;

public final class IntSetting {
    public final String name;
    public final int min;
    public final int max;
    public final int step;
    private int value;

    public IntSetting(String name, int value, int min, int max, int step) {
        this.name = name;
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = value;
    }

    public int get() {
        return value;
    }

    public void set(int value) {
        this.value = Math.max(min, Math.min(max, value));
    }

    public void increase() {
        set(value + step);
    }

    public void decrease() {
        set(value - step);
    }
}

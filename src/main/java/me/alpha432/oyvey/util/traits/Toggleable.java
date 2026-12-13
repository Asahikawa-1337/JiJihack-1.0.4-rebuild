/*
 * Decompiled with CFR 0.152.
 */
package me.alpha432.oyvey.util.traits;

public interface Toggleable {
    public boolean isToggled();

    public void enable();

    public void disable();

    default public void toggle() {
        if (this.isToggled()) {
            this.disable();
        } else {
            this.enable();
        }
    }

    default public void setToggled(boolean toggled) {
        if (this.isToggled() != toggled) {
            this.toggle();
        }
    }
}


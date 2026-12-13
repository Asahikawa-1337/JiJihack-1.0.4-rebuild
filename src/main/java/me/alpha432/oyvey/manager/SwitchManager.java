/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1713
 *  net.minecraft.class_1799
 *  net.minecraft.class_2596
 *  net.minecraft.class_2868
 */
package me.alpha432.oyvey.manager;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Predicate;
import me.alpha432.oyvey.features.modules.client.AntiCheatModule;
import me.alpha432.oyvey.util.traits.Util;
import net.minecraft.class_1657;
import net.minecraft.class_1713;
import net.minecraft.class_1799;
import net.minecraft.class_2596;
import net.minecraft.class_2868;

public final class SwitchManager
implements Util {
    private static final int HOTBAR_SIZE = 9;
    private static final int MAIN_INVENTORY_SIZE = 27;
    private static final int HOTBAR_CONTAINER_OFFSET = 36;
    private final Deque<SwitchState> switchStack = new ArrayDeque<SwitchState>();

    public boolean isSwitched() {
        return !this.switchStack.isEmpty();
    }

    public boolean switchTo(Predicate<class_1799> matcher) {
        return this.switchTo(matcher, AntiCheatModule.globalSwitchMode());
    }

    public boolean switchTo(Predicate<class_1799> matcher, AntiCheatModule.SwitchMode mode) {
        if (SwitchManager.mc.field_1724 == null || matcher == null) {
            return false;
        }
        if (matcher.test(SwitchManager.mc.field_1724.method_31548().method_5438(SwitchManager.mc.field_1724.method_31548().method_67532()))) {
            return true;
        }
        return this.switchToInternal(matcher, mode, null) != null;
    }

    public Lease switchToOwned(Predicate<class_1799> matcher, AntiCheatModule.SwitchMode mode, Object owner) {
        Lease lease;
        if (owner == null || SwitchManager.mc.field_1724 == null || matcher == null) {
            return Lease.UNAVAILABLE;
        }
        if (matcher.test(SwitchManager.mc.field_1724.method_31548().method_5438(SwitchManager.mc.field_1724.method_31548().method_67532()))) {
            return Lease.HELD;
        }
        for (SwitchState state : this.switchStack) {
            if (state.owner != owner) continue;
            if (matcher.test(SwitchManager.mc.field_1724.method_31548().method_5438(SwitchManager.mc.field_1724.method_31548().method_67532()))) {
                return Lease.HELD;
            }
            this.revertOwned(owner);
            break;
        }
        return (lease = this.switchToInternal(matcher, mode, owner)) == null ? Lease.UNAVAILABLE : lease;
    }

    private Lease switchToInternal(Predicate<class_1799> matcher, AntiCheatModule.SwitchMode mode, Object owner) {
        if (SwitchManager.mc.field_1724 == null || SwitchManager.mc.field_1761 == null || matcher == null) {
            return null;
        }
        int selected = SwitchManager.mc.field_1724.method_31548().method_67532();
        if (matcher.test(SwitchManager.mc.field_1724.method_31548().method_5438(selected))) {
            return Lease.HELD;
        }
        if (mode == AntiCheatModule.SwitchMode.NONE) {
            return null;
        }
        if (mode == AntiCheatModule.SwitchMode.INVENTORY) {
            int slot = this.findSlot(matcher, 0, 36);
            if (slot == -1) {
                return null;
            }
            int swappedContainerSlot = this.toContainerSlot(slot);
            SwitchManager.mc.field_1761.method_2906(SwitchManager.mc.field_1724.field_7498.field_7763, swappedContainerSlot, selected, class_1713.field_7791, (class_1657)SwitchManager.mc.field_1724);
            this.switchStack.push(new SwitchState(selected, swappedContainerSlot, true, mode, owner));
            return new Lease(owner, true);
        }
        int hotbarSlot = this.findSlot(matcher, 0, 9);
        if (hotbarSlot == -1) {
            return null;
        }
        if (mode == AntiCheatModule.SwitchMode.NORMAL) {
            boolean alreadyHasState = false;
            if (owner != null) {
                for (SwitchState state : this.switchStack) {
                    if (state.owner != owner) continue;
                    alreadyHasState = true;
                    break;
                }
            }
            if (!alreadyHasState) {
                this.switchStack.push(new SwitchState(selected, -1, false, mode, owner));
            }
            SwitchManager.mc.field_1724.method_31548().method_61496(hotbarSlot);
            SwitchManager.mc.field_1724.field_3944.method_52787((class_2596)new class_2868(hotbarSlot));
            return new Lease(owner, owner == null);
        }
        this.switchStack.push(new SwitchState(selected, -1, false, mode, owner));
        SwitchManager.mc.field_1724.method_31548().method_61496(hotbarSlot);
        SwitchManager.mc.field_1724.field_3944.method_52787((class_2596)new class_2868(hotbarSlot));
        return new Lease(owner, true);
    }

    public void revert() {
        if (!this.isSwitched()) {
            return;
        }
        if (!this.switchStack.isEmpty() && this.switchStack.peek().owner != null) {
            return;
        }
        this.revertInternal();
    }

    private void revertInternal() {
        if (this.switchStack.isEmpty()) {
            return;
        }
        SwitchState state = this.switchStack.pop();
        this.revertState(state);
    }

    private void revertState(SwitchState state) {
        if (SwitchManager.mc.field_1724 == null || SwitchManager.mc.field_1724.field_3944 == null) {
            return;
        }
        if (state.containerSwap) {
            int hotbarSlot = SwitchManager.mc.field_1724.method_31548().method_67532();
            SwitchManager.mc.field_1761.method_2906(SwitchManager.mc.field_1724.field_7498.field_7763, state.swappedContainerSlot, hotbarSlot, class_1713.field_7791, (class_1657)SwitchManager.mc.field_1724);
        } else {
            SwitchManager.mc.field_1724.method_31548().method_61496(state.originalSlot);
            SwitchManager.mc.field_1724.field_3944.method_52787((class_2596)new class_2868(state.originalSlot));
        }
    }

    public void revertOwned(Object owner) {
        if (owner == null) {
            return;
        }
        this.switchStack.removeIf(state -> {
            if (state.owner == owner) {
                this.revertState((SwitchState)state);
                return true;
            }
            return false;
        });
    }

    public void revert(Lease lease) {
        if (lease == null || !lease.ownsSwitch) {
            return;
        }
        this.switchStack.removeIf(state -> {
            if (state.owner == lease.owner) {
                this.revertState((SwitchState)state);
                return true;
            }
            return false;
        });
    }

    private int toContainerSlot(int rawIndex) {
        return rawIndex < 9 ? rawIndex + 36 : rawIndex;
    }

    private int findSlot(Predicate<class_1799> matcher, int from, int to) {
        for (int slot = from; slot < to; ++slot) {
            if (!matcher.test(SwitchManager.mc.field_1724.method_31548().method_5438(slot))) continue;
            return slot;
        }
        return -1;
    }

    public static final class Lease {
        private static final Lease UNAVAILABLE = new Lease(null, false);
        private static final Lease HELD = new Lease(null, false);
        private final Object owner;
        private final boolean ownsSwitch;

        private Lease(Object owner, boolean ownsSwitch) {
            this.owner = owner;
            this.ownsSwitch = ownsSwitch;
        }

        public boolean isUsable() {
            return this != UNAVAILABLE;
        }
    }

    private static class SwitchState {
        final int originalSlot;
        final int swappedContainerSlot;
        final boolean containerSwap;
        final AntiCheatModule.SwitchMode mode;
        final Object owner;

        SwitchState(int originalSlot, int swappedContainerSlot, boolean containerSwap, AntiCheatModule.SwitchMode mode, Object owner) {
            this.originalSlot = originalSlot;
            this.swappedContainerSlot = swappedContainerSlot;
            this.containerSwap = containerSwap;
            this.mode = mode;
            this.owner = owner;
        }
    }
}


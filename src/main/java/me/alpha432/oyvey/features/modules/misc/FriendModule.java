/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_239
 *  net.minecraft.class_3966
 */
package me.alpha432.oyvey.features.modules.misc;

import bichi.event.system.Subscribe;
import me.alpha432.oyvey.OyVey;
import me.alpha432.oyvey.event.impl.input.MouseInputEvent;
import me.alpha432.oyvey.features.commands.Command;
import me.alpha432.oyvey.features.commands.MessageSignatures;
import me.alpha432.oyvey.features.modules.Module;
import me.alpha432.oyvey.features.settings.Setting;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_239;
import net.minecraft.class_3966;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hExclude;
import tech.Oa7hTeam.obfuscate.nativeobf.Oa7hInclude;

@Oa7hInclude
public class FriendModule
extends Module {
    public static FriendModule INSTANCE;
    public final Setting<Boolean> sendMessage = this.bool("SendMessage", false);
    public final Setting<Boolean> mcf = this.bool("MCF", true);

    public FriendModule() {
        super("Friend", "Manage friends with mouse targeting.", Module.Category.MISC);
        INSTANCE = this;
    }

    @Override
    public int getEventPriority(Class<?> eventType) {
        return eventType == MouseInputEvent.class ? 100 : 0;
    }

    public static boolean isTabFriend(String name) {
        return OyVey.friendManager != null && OyVey.friendManager.isFriend(name);
    }

    public static boolean isFriendFeatureEnabled() {
        return INSTANCE != null && (Boolean)FriendModule.INSTANCE.enabled.getValue() != false;
    }

    @Subscribe
    @Oa7hExclude
    private void onMouseInput(MouseInputEvent event) {
        if (!this.mcf.getValue().booleanValue() || FriendModule.nullCheck() || FriendModule.mc.field_1755 != null || event.getAction() != 1) {
            return;
        }
        if (event.getButton() != 2) {
            return;
        }
        class_1657 player = this.getTargetedPlayer();
        if (player == null) {
            return;
        }
        String name = player.method_7334().name();
        boolean friend = OyVey.friendManager.isManualFriend(name);
        if (!friend && OyVey.friendManager.addFriend(name)) {
            Command.sendMessage("{aqua} %s has been friended.", MessageSignatures.GENERAL, name);
            FriendModule.sendAddedFriendMessage(name);
            event.cancel();
        } else if (event.getButton() == 2 && friend) {
            OyVey.friendManager.removeFriend(name);
            Command.sendMessage("{red} %s has been unfriended.", MessageSignatures.GENERAL, name);
            event.cancel();
        }
    }

    private class_1657 getTargetedPlayer() {
        class_1657 player;
        class_239 class_2392;
        class_1297 entity = FriendModule.mc.field_1692;
        if (!(entity instanceof class_1657) && (class_2392 = FriendModule.mc.field_1765) instanceof class_3966) {
            class_3966 hit = (class_3966)class_2392;
            entity = hit.method_17782();
        }
        return entity instanceof class_1657 && (player = (class_1657)entity) != FriendModule.mc.field_1724 ? player : null;
    }

    @Oa7hExclude
    public static void sendAddedFriendMessage(String name) {
        if (INSTANCE == null || !INSTANCE.isEnabled() || !FriendModule.INSTANCE.sendMessage.getValue().booleanValue() || name == null || name.isBlank() || mc.method_1562() == null) {
            return;
        }
        mc.method_1562().method_45730("msg " + name + " I Just Added You As Friend On JiJihack\uff01");
    }
}


/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.class_1291
 *  net.minecraft.class_1293
 *  net.minecraft.class_1297
 *  net.minecraft.class_1297$class_5799
 *  net.minecraft.class_1304
 *  net.minecraft.class_1313
 *  net.minecraft.class_1320
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_1937
 *  net.minecraft.class_243
 *  net.minecraft.class_5134
 *  net.minecraft.class_638
 *  net.minecraft.class_6880
 *  net.minecraft.class_745
 */
package me.alpha432.oyvey.features.modules.combat.AutoCrystal.prediction;

import com.mojang.authlib.GameProfile;
import net.minecraft.class_1291;
import net.minecraft.class_1293;
import net.minecraft.class_1297;
import net.minecraft.class_1304;
import net.minecraft.class_1313;
import net.minecraft.class_1320;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_5134;
import net.minecraft.class_638;
import net.minecraft.class_6880;
import net.minecraft.class_745;

final class PredictionPlayer
extends class_745 {
    private final class_1657 source;

    PredictionPlayer(class_638 level, GameProfile profile, class_1657 source) {
        super(level, profile);
        this.source = source;
    }

    static PredictionPlayer create(class_1657 source) {
        class_1937 class_19372;
        if (source == null || !((class_19372 = source.method_73183()) instanceof class_638)) {
            return null;
        }
        class_638 level = (class_638)class_19372;
        PredictionPlayer prediction = new PredictionPlayer(level, source.method_7334(), source);
        prediction.copyStateFrom(source);
        return prediction;
    }

    void copyStateFrom(class_1657 source) {
        this.method_5719((class_1297)source);
        this.method_18380(source.method_18376());
        this.method_5847(source.method_5791());
        this.method_5636(source.field_6283);
        this.method_24830(source.method_24828());
        this.method_5660(source.method_5715());
        this.method_5728(source.method_5624());
        this.method_5796(source.method_5681());
        this.method_5875(source.method_5740());
        this.method_18799(source.method_18798());
        this.method_31549().field_7479 = source.method_31549().field_7479;
        this.method_31549().field_7478 = source.method_31549().field_7478;
        this.method_31549().field_7477 = source.method_31549().field_7477;
        this.method_31549().field_7480 = source.method_31549().field_7480;
    }

    void copyStateFrom(PredictionPlayer source) {
        this.method_5719((class_1297)source);
        this.method_18380(source.method_18376());
        this.method_5847(source.method_5791());
        this.method_5636(source.field_6283);
        this.method_24830(source.method_24828());
        this.method_5660(source.method_5715());
        this.method_5728(source.method_5624());
        this.method_5796(source.method_5681());
        this.method_5875(source.method_5740());
        this.method_18799(source.method_18798());
        this.method_31549().field_7479 = source.method_31549().field_7479;
        this.method_31549().field_7478 = source.method_31549().field_7478;
        this.method_31549().field_7477 = source.method_31549().field_7477;
        this.method_31549().field_7480 = source.method_31549().field_7480;
    }

    void moveTo(class_243 position) {
        this.method_33574(position);
    }

    void syncPose(class_1657 source) {
        if (this.method_18376() != source.method_18376()) {
            this.method_18380(source.method_18376());
            this.method_18382();
        }
    }

    void travelWithInput(class_243 input) {
        this.method_6091(input);
    }

    void moveOneTick(class_243 velocity) {
        this.method_5784(class_1313.field_6308, velocity);
        this.method_71965();
    }

    protected boolean method_66248() {
        return true;
    }

    public boolean method_66249() {
        return true;
    }

    protected class_1297.class_5799 method_33570() {
        return class_1297.class_5799.field_28630;
    }

    public float method_6029() {
        return this.source == null ? super.method_6029() : (float)this.source.method_45325(class_5134.field_23719);
    }

    public double method_45325(class_6880<class_1320> attribute) {
        return this.source == null ? super.method_45325(attribute) : this.source.method_45325(attribute);
    }

    public int method_6096() {
        return this.source == null ? super.method_6096() : this.source.method_6096();
    }

    public class_1293 method_6112(class_6880<class_1291> effect) {
        return this.source == null ? super.method_6112(effect) : this.source.method_6112(effect);
    }

    public class_1799 method_6118(class_1304 slot) {
        return this.source == null ? super.method_6118(slot) : this.source.method_6118(slot);
    }

    public boolean method_7325() {
        return false;
    }

    public boolean method_68878() {
        return false;
    }
}


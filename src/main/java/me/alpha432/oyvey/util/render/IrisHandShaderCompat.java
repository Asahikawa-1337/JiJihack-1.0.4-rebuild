/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 */
package me.alpha432.oyvey.util.render;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;

public final class IrisHandShaderCompat {
    private static final Scope NOOP = () -> {};
    private static Access access;

    private IrisHandShaderCompat() {
    }

    public static boolean isShaderPackActive() throws ReflectiveOperationException {
        if (!FabricLoader.getInstance().isModLoaded("iris")) {
            return false;
        }
        if (access == null) {
            access = new Access();
        }
        return (Boolean)IrisHandShaderCompat.access.isPackInUse.invoke(null, new Object[0]);
    }

    public static boolean isShadowPass() throws ReflectiveOperationException {
        if (!FabricLoader.getInstance().isModLoaded("iris")) {
            return false;
        }
        if (access == null) {
            access = new Access();
        }
        return (Boolean)IrisHandShaderCompat.access.isShadowPass.invoke(null, new Object[0]);
    }

    public static Scope pauseShaderOverrides() throws ReflectiveOperationException {
        Object manager;
        Object pipeline;
        if (!FabricLoader.getInstance().isModLoaded("iris")) {
            return NOOP;
        }
        if (access == null) {
            access = new Access();
        }
        if (!IrisHandShaderCompat.access.pipelineClass.isInstance(pipeline = ((Optional)IrisHandShaderCompat.access.getPipeline.invoke(manager = IrisHandShaderCompat.access.getManager.invoke(null, new Object[0]), new Object[0])).orElse(null))) {
            return NOOP;
        }
        boolean previous = IrisHandShaderCompat.access.mainBound.getBoolean(pipeline);
        IrisHandShaderCompat.access.setMainBound.invoke(pipeline, false);
        return () -> IrisHandShaderCompat.access.setMainBound.invoke(pipeline, previous);
    }

    public static boolean bindWorldTarget() throws ReflectiveOperationException {
        if (!IrisHandShaderCompat.isShaderPackActive() || IrisHandShaderCompat.isShadowPass()) {
            return false;
        }
        Object manager = IrisHandShaderCompat.access.getManager.invoke(null, new Object[0]);
        Object pipeline = ((Optional)IrisHandShaderCompat.access.getPipeline.invoke(manager, new Object[0])).orElse(null);
        if (!IrisHandShaderCompat.access.pipelineClass.isInstance(pipeline)) {
            return false;
        }
        IrisHandShaderCompat.access.bindDefault.invoke(pipeline, new Object[0]);
        return true;
    }

    private static final class Access {
        private final Method isPackInUse = Class.forName("net.irisshaders.iris.Iris").getMethod("isPackInUseQuick", new Class[0]);
        private final Method isShadowPass = Class.forName("net.irisshaders.iris.shadows.ShadowRenderingState").getMethod("areShadowsCurrentlyBeingRendered", new Class[0]);
        private final Class<?> pipelineClass = Class.forName("net.irisshaders.iris.pipeline.IrisRenderingPipeline");
        private final Method getManager = Class.forName("net.irisshaders.iris.Iris").getMethod("getPipelineManager", new Class[0]);
        private final Method getPipeline = Class.forName("net.irisshaders.iris.pipeline.PipelineManager").getMethod("getPipeline", new Class[0]);
        private final Method setMainBound = this.pipelineClass.getMethod("setIsMainBound", Boolean.TYPE);
        private final Method bindDefault = this.pipelineClass.getMethod("bindDefault", new Class[0]);
        private final Field mainBound = this.pipelineClass.getDeclaredField("isMainBound");

        private Access() throws ReflectiveOperationException {
            this.mainBound.setAccessible(true);
        }
    }

    public static interface Scope
    extends AutoCloseable {
        @Override
        public void close() throws ReflectiveOperationException;
    }
}


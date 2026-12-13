/*
 * Decompiled with CFR 0.152.
 */
package bichi.event.system;

import bichi.event.system.Listener;
import bichi.event.system.Subscribe;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import me.alpha432.oyvey.event.Event;
import me.alpha432.oyvey.features.modules.Module;

public class EventBus {
    private final Map<Class<?>, CopyOnWriteArrayList<Listener>> listeners = new ConcurrentHashMap();

    public void register(Object host) {
        this.register(host, host.getClass());
    }

    public void unregister(Object host) {
        for (CopyOnWriteArrayList<Listener> list : this.listeners.values()) {
            list.removeIf(listener -> listener.getHost().equals(host));
        }
    }

    public boolean post(Event event) {
        List<Listener> list = this.listeners.get(event.getClass());
        if (list == null) {
            return false;
        }
        for (Listener listener : list) {
            listener.invoke(event);
            if (!event.isCancelled()) continue;
            return true;
        }
        return false;
    }

    private void register(Object host, Class<?> klass) {
        for (Method method : klass.getDeclaredMethods()) {
            Class<?>[] params;
            Subscribe subscribe = method.getAnnotation(Subscribe.class);
            if (subscribe == null || (params = method.getParameterTypes()).length != 1) continue;
            Class<?> eventType = params[0];
            method.setAccessible(true);
            Listener listener = Listener.of(host, this.resolvePriority(host, eventType), method);
            List registry = this.listeners.computeIfAbsent(eventType, k -> new CopyOnWriteArrayList());
            this.register(registry, listener);
        }
        if (klass.getSuperclass() != null) {
            this.register(host, klass.getSuperclass());
        }
    }

    private void register(List<Listener> registry, Listener target) {
        int i = 0;
        for (Listener listener : registry) {
            if (target.priority() > listener.priority()) break;
            ++i;
        }
        registry.add(i, target);
    }

    private int resolvePriority(Object host, Class<?> eventType) {
        if (host instanceof Module) {
            Module module = (Module)host;
            return module.getEventPriority(eventType);
        }
        return 0;
    }
}


package com.fibermc.essentialcommands.events;

/**
 * NeoForge port: replaces Fabric API's {@code net.fabricmc.fabric.api.event.Event}.
 * Same usage: {@code EVENT.register(listener)}, {@code EVENT.invoker()}.
 */
public abstract class Event<T> {
    protected volatile T invoker;

    public final T invoker() {
        return invoker;
    }

    public abstract void register(T listener);
}

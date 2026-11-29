package com.fibermc.essentialcommands.events;

import java.lang.reflect.Array;
import java.util.Arrays;
import java.util.function.Function;

/** NeoForge port: replaces Fabric API's {@code EventFactory.createArrayBacked}. */
public final class EventFactory {
    private EventFactory() {}

    public static <T> Event<T> createArrayBacked(Class<? super T> type, Function<T[], T> invokerFactory) {
        return new ArrayBackedEvent<>(type, invokerFactory);
    }

    private static final class ArrayBackedEvent<T> extends Event<T> {
        private final Function<T[], T> invokerFactory;
        private final Object lock = new Object();
        private T[] handlers;

        @SuppressWarnings("unchecked")
        ArrayBackedEvent(Class<? super T> type, Function<T[], T> invokerFactory) {
            this.invokerFactory = invokerFactory;
            this.handlers = (T[]) Array.newInstance(type, 0);
            this.invoker = invokerFactory.apply(this.handlers);
        }

        @Override
        public void register(T listener) {
            synchronized (lock) {
                handlers = Arrays.copyOf(handlers, handlers.length + 1);
                handlers[handlers.length - 1] = listener;
                invoker = invokerFactory.apply(handlers);
            }
        }
    }
}

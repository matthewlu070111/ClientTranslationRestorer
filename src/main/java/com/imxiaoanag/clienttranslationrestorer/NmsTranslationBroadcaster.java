package com.imxiaoanag.clienttranslationrestorer;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.lang.reflect.Array;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

final class NmsTranslationBroadcaster {
    private static final String VERSION = "v1_8_R3";

    private final Constructor<?> chatMessageConstructor;
    private final Method craftFromString;
    private final Constructor<?> packetConstructor;
    private final Method getHandle;
    private final Field playerConnection;
    private final Method sendPacket;

    NmsTranslationBroadcaster() throws ReflectiveOperationException {
        Class<?> componentClass = nms("IChatBaseComponent");
        Class<?> chatMessageClass = nms("ChatMessage");
        Class<?> packetClass = nms("Packet");
        Class<?> chatPacketClass = nms("PacketPlayOutChat");
        Class<?> craftPlayerClass = craft("entity.CraftPlayer");
        Class<?> entityPlayerClass = nms("EntityPlayer");
        Class<?> playerConnectionClass = nms("PlayerConnection");

        chatMessageConstructor = chatMessageClass.getConstructor(String.class, Object[].class);
        craftFromString = craft("util.CraftChatMessage").getMethod("fromString", String.class);
        packetConstructor = findPacketConstructor(chatPacketClass, componentClass);
        getHandle = craftPlayerClass.getMethod("getHandle");
        playerConnection = entityPlayerClass.getField("playerConnection");
        sendPacket = playerConnectionClass.getMethod("sendPacket", packetClass);
    }

    void broadcast(String translationKey, Player subject, String... additionalArguments)
            throws ReflectiveOperationException {
        Object[] arguments = new Object[additionalArguments.length + 1];
        arguments[0] = firstComponent(subject.getDisplayName());
        for (int index = 0; index < additionalArguments.length; index++) {
            arguments[index + 1] = firstComponent(additionalArguments[index]);
        }

        Object component = chatMessageConstructor.newInstance(
                translationKey,
                arguments
        );
        Object packet = newChatPacket(component);

        for (Player recipient : Bukkit.getOnlinePlayers()) {
            Object handle = getHandle.invoke(recipient);
            Object connection = playerConnection.get(handle);
            sendPacket.invoke(connection, packet);
        }
    }

    private Object firstComponent(String legacyText) throws ReflectiveOperationException {
        Object components = craftFromString.invoke(null, legacyText);
        if (Array.getLength(components) == 0) {
            throw new IllegalStateException("CraftChatMessage returned no components");
        }
        return Array.get(components, 0);
    }

    private Object newChatPacket(Object component) throws ReflectiveOperationException {
        if (packetConstructor.getParameterTypes().length == 1) {
            return packetConstructor.newInstance(component);
        }
        return packetConstructor.newInstance(component, (byte) 0);
    }

    private static Constructor<?> findPacketConstructor(Class<?> packetClass, Class<?> componentClass)
            throws NoSuchMethodException {
        try {
            return packetClass.getConstructor(componentClass);
        } catch (NoSuchMethodException ignored) {
            return packetClass.getConstructor(componentClass, byte.class);
        }
    }

    private static Class<?> nms(String simpleName) throws ClassNotFoundException {
        return Class.forName("net.minecraft.server." + VERSION + "." + simpleName);
    }

    private static Class<?> craft(String relativeName) throws ClassNotFoundException {
        return Class.forName("org.bukkit.craftbukkit." + VERSION + "." + relativeName);
    }
}

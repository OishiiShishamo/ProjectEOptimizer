package com.shishamo.projecteoptimizer;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.math.BigInteger;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import moze_intel.projecte.api.ItemInfo;
import moze_intel.projecte.api.capabilities.IKnowledgeProvider;
import net.minecraft.Util;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.items.ItemStackHandler;

/** Reflective bridge to the optional TeamProjectE classes (never on our compile classpath). */
public final class TEOpt {
    private static final String TEAM = "cn.leomc.teamprojecte.TPTeam";
    private static final String TEAM_PROJECT_E = "cn.leomc.teamprojecte.TeamProjectE";
    private static final String EXPANSION_UTIL = "cool.furry.mc.forge.projectexpansion.util.Util";
    private static final String EXPANSION_CONFIG = "cool.furry.mc.forge.projectexpansion.config.Config";
    private static final Map<String, Class<?>> CLASSES = new ConcurrentHashMap<>();
    private static final Map<String, Field> FIELDS = new ConcurrentHashMap<>();
    private static final Map<String, Method> METHODS = new ConcurrentHashMap<>();

    private TEOpt() {}

    private static Class<?> cls(String name) {
        Class<?> c = CLASSES.get(name);
        if (c == null) {
            try {
                c = Class.forName(name);
            } catch (ClassNotFoundException e) {
                throw new IllegalStateException("Missing TeamProjectE class: " + name, e);
            }
            CLASSES.put(name, c);
        }
        return c;
    }

    private static Field field(Class<?> owner, String name) {
        String key = owner.getName() + "#" + name;
        Field f = FIELDS.get(key);
        if (f == null) {
            try {
                f = owner.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                throw new IllegalStateException("Missing field " + key, e);
            }
            f.setAccessible(true);
            FIELDS.put(key, f);
        }
        return f;
    }

    private static Method method(Class<?> owner, String name, Class<?>... params) {
        StringBuilder key = new StringBuilder(owner.getName()).append('#').append(name).append('(');
        for (Class<?> p : params) {
            key.append(p.getName()).append(';');
        }
        String k = key.append(')').toString();
        Method m = METHODS.get(k);
        if (m == null) {
            try {
                m = owner.getDeclaredMethod(name, params);
            } catch (NoSuchMethodException e) {
                throw new IllegalStateException("Missing method " + k, e);
            }
            m.setAccessible(true);
            METHODS.put(k, m);
        }
        return m;
    }

    private static Object call(Object target, Class<?> owner, String name, Class<?>[] params, Object... args) {
        try {
            return method(owner, name, params).invoke(target, args);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new IllegalStateException("TeamProjectE call failed: " + name, e);
        }
    }

    public static Object get(Object target, String name) {
        try {
            return field(target.getClass(), name).get(target);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("TeamProjectE field read failed: " + name, e);
        }
    }

    public static void set(Object target, String name, Object value) {
        try {
            field(target.getClass(), name).set(target, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("TeamProjectE field write failed: " + name, e);
        }
    }

    public static Object team(UUID player) {
        return call(null, cls(TEAM), "getOrCreateTeam", new Class<?>[] { UUID.class }, player);
    }

    public static UUID teamId(Object team) {
        return (UUID) get(team, "teamUUID");
    }

    public static UUID owner(Object team) {
        return (UUID) get(team, "owner");
    }

    public static boolean hasFullKnowledge(Object team, UUID player) {
        return (Boolean) call(team, cls(TEAM), "hasFullKnowledge", new Class<?>[] { UUID.class }, player);
    }

    @SuppressWarnings("unchecked")
    public static Set<ItemInfo> knowledge(Object team, UUID player) {
        return (Set<ItemInfo>) call(team, cls(TEAM), "getKnowledge", new Class<?>[] { UUID.class }, player);
    }

    public static BigInteger emc(Object team, UUID player) {
        return (BigInteger) call(team, cls(TEAM), "getEmc", new Class<?>[] { UUID.class }, player);
    }

    public static boolean sharing(Object team, String method) {
        return (Boolean) call(team, cls(TEAM), method, new Class<?>[] {});
    }

    @SuppressWarnings("unchecked")
    public static List<ServerPlayer> onlineMembers(UUID player) {
        return (List<ServerPlayer>) call(null, cls(TEAM_PROJECT_E), "getOnlineTeamMembers", new Class<?>[] { UUID.class }, player);
    }

    public static boolean isNotSharing(Object data) {
        return data != null && data.getClass().getSimpleName().equals("NotSharing");
    }

    public static Object convert(Object data) {
        return call(data, data.getClass(), "convert", new Class<?>[] { UUID.class }, Util.NIL_UUID);
    }

    public static CompoundTag serializeForClient(Object team, UUID player, ItemStackHandler locks) {
        CompoundTag tag = new CompoundTag();
        tag.putString("transmutationEmc", emc(team, player).toString());
        ListTag list = new ListTag();
        for (ItemInfo info : knowledge(team, player)) {
            list.add(info.write(new CompoundTag()));
        }
        tag.put("knowledge", list);
        tag.put("inputlock", locks.serializeNBT());
        tag.putBoolean("fullknowledge", hasFullKnowledge(team, player));
        return tag;
    }
    /** Reads a field declared on a superclass (e.g. BlockEntityOwnable.owner). */
    public static Object getInherited(Object target, String name) {
        for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
                // walk up
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Field read failed: " + name, e);
            }
        }
        throw new IllegalStateException("Field not found: " + name);
    }

    /** Invokes a no-arg boolean method declared on a superclass (e.g. BlockEntityNBTFilterable.getFilterStatus). */
    public static boolean invokeInheritedBoolean(Object target, String name) {
        for (Class<?> c = target.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return (Boolean) m.invoke(target);
            } catch (NoSuchMethodException ignored) {
                // walk up
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Method invocation failed: " + name, e);
            }
        }
        throw new IllegalStateException("Method not found: " + name);
    }

    public static IKnowledgeProvider knowledgeProvider(UUID owner) {
        return (IKnowledgeProvider) call(null, cls(EXPANSION_UTIL), "getKnowledgeProvider", new Class<?>[] { UUID.class }, owner);
    }

    public static ServerPlayer player(UUID owner) {
        return (ServerPlayer) call(null, cls(EXPANSION_UTIL), "getPlayer", new Class<?>[] { UUID.class }, owner);
    }

    @SuppressWarnings("unchecked")
    public static int interfaceItemCount() {
        // Config field is a ForgeConfigSpec.ConfigValue; resolve it reflectively as well.
        try {
            Object field = cls(EXPANSION_CONFIG).getField("transmutationInterfaceItemCount").get(null);
            Class<?> configValue = Class.forName("net.minecraftforge.common.ForgeConfigSpec$ConfigValue");
            return (Integer) configValue.getMethod("get").invoke(field);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read transmutationInterfaceItemCount", e);
        }
    }

}

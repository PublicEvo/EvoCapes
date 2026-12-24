package evocapes;

import java.awt.image.BufferedImage;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The game through its runtime (SRG) names, which stayed the same or are listed here for every version. */
final class Game {
    private static final Map<String, Object> members = new HashMap<String, Object>();
    private static final Object NONE = new Object();
    /** Forge for 1.4.7 runs the game with the names of its own jar: owner, name and, where only that tells methods apart, the first argument. */
    private static final Map<String, String[]> names147 = new HashMap<String, String[]>();
    static {
        String game = "net.minecraft.client.Minecraft";
        for (String line : new String[] {
            "func_71410_x " + game + " x", "func_71391_r " + game + " r", "field_71439_g " + game + " g", "field_71441_e " + game + " e",
            "field_71462_r " + game + " r", "field_71443_c " + game + " c", "field_71440_d " + game + " d", "field_71446_o " + game + " o",
            "field_73010_i yc h", "func_70005_c_ qx c_", "field_70119_cs qx cz", "field_73880_f aul g", "field_73881_g aul h",
            "field_82320_o avf p", "func_75211_c sr c", "func_74184_a avf a ur", "field_78368_i bba i",
            "func_78353_a bba a java.awt.image.BufferedImage", "field_78462_a bar a", "field_78460_b bar b", "field_78461_c bar c", "field_78459_d bar d"}) {
            String[] parts = line.split(" ");
            names147.put(parts[0], parts);
        }
    }
    private static boolean is(Class<?> owner, String actual, Class<?>[] arguments, String wanted) {
        if (actual.equals(wanted)) return true;
        String[] old = names147.get(wanted);
        return old != null && old[1].equals(owner.getName()) && old[2].equals(actual) && (old.length == 3 || old[3].equals(arguments[0].getName()));
    }

    /** 0: fields of the player (1.6.4 to 1.7.10), 1: field of the player list entry (1.8), 2: its map of textures (1.9 to 1.12.2), 3: an address (1.4.7 to 1.5.2). */
    private static int kind = -1;
    private static Object capeType;

    static Class<?> type(String... names) throws ClassNotFoundException {
        for (String n : names) try { return Class.forName(n); } catch (ClassNotFoundException e) { /* another version */ }
        throw new ClassNotFoundException(names[0]);
    }

    /** The field or method of `owner` or one of its parents; null if this version has none of the names. */
    private static Object find(Class<?> owner, boolean method, int arguments, String... names) {
        String key = owner.getName() + method + names[0];
        Object found = members.get(key);
        if (found == null) {
            found = NONE;
            search:
            for (Class<?> c = owner; c != null; c = c.getSuperclass()) for (String n : names) {
                if (method) { for (Method m : c.getDeclaredMethods()) if (m.getParameterTypes().length == arguments && is(c, m.getName(), m.getParameterTypes(), n)) { m.setAccessible(true); found = m; break search; } }
                else for (Field f : c.getDeclaredFields()) if (is(c, f.getName(), null, n)) { f.setAccessible(true); found = f; break search; }
            }
            members.put(key, found);
        }
        return found == NONE ? null : found;
    }

    static Field field(Class<?> owner, String... names) { return (Field) find(owner, false, 0, names); }
    static Method method(Class<?> owner, int arguments, String... names) { return (Method) find(owner, true, arguments, names); }
    static Object get(Object from, String... names) throws Exception {
        Field f = field(from.getClass(), names);
        if (f == null) throw new NoSuchFieldException(from.getClass().getName() + "." + names[0]);
        return f.get(from);
    }
    static Object call(Object on, String[] names, Object... arguments) throws Exception {
        Method m = method(on.getClass(), arguments.length, names);
        if (m == null) throw new NoSuchMethodException(on.getClass().getName() + "." + names[0]);
        return m.invoke(on, arguments);
    }

    private static Object minecraft;
    static Object minecraft() throws Exception {
        if (minecraft == null) minecraft = method(type("net.minecraft.client.Minecraft"), 0, "func_71410_x", "getMinecraft").invoke(null);
        return minecraft;
    }

    static Object connection() throws Exception {
        if (get(minecraft(), "field_71439_g", "thePlayer", "player") == null) return null;
        return call(minecraft(), new String[] {"func_147114_u", "func_71391_r", "getConnection", "getNetHandler"});
    }

    static List<?> players() throws Exception {
        Object world = get(minecraft(), "field_71441_e", "theWorld", "world");
        return world == null ? Collections.emptyList() : new ArrayList<Object>((List<?>) get(world, "field_73010_i", "playerEntities"));
    }

    static String name(Object player) throws Exception { return (String) call(player, new String[] {"func_70005_c_", "getName", "getCommandSenderName"}); }

    /** What the cape of this player hangs on; null while the client does not know him yet. */
    static Object capeHolder(Object player) throws Exception {
        if (kind < 0) {
            if (field(player.getClass(), "field_110313_e", "locationCape") != null) kind = 0;
            else if (field(player.getClass(), "field_70119_cs", "cloakUrl") != null) kind = 3;
            else {
                Class<?> info = type("net.minecraft.client.network.NetworkPlayerInfo");
                kind = field(info, "field_187107_a", "playerTextures") != null ? 2 : 1;
                if (kind == 2) for (Object t : type("com.mojang.authlib.minecraft.MinecraftProfileTexture$Type").getEnumConstants()) if (t.toString().equals("CAPE")) capeType = t;
            }
        }
        return kind == 0 || kind == 3 ? player : call(player, new String[] {"func_175155_b", "getPlayerInfo"});
    }

    static Object[] cape(Object holder) throws Exception {
        if (kind == 3) return new Object[] {get(holder, "field_70119_cs", "cloakUrl"), null};
        if (kind == 2) return new Object[] {((Map<?, ?>) get(holder, "field_187107_a", "playerTextures")).get(capeType), null};
        if (kind == 1) return new Object[] {get(holder, "field_178862_f", "locationCape"), null};
        Field image = field(holder.getClass(), "field_110315_c", "downloadImageCape");
        return new Object[] {get(holder, "field_110313_e", "locationCape"), image == null ? null : image.get(holder)};
    }

    @SuppressWarnings("unchecked")
    static void setCape(Object holder, Object location, Object image) throws Exception {
        if (kind == 3) field(holder.getClass(), "field_70119_cs", "cloakUrl").set(holder, location);
        else if (kind == 2) {
            Map<Object, Object> textures = (Map<Object, Object>) get(holder, "field_187107_a", "playerTextures");
            if (location == null) textures.remove(capeType); else if (textures.get(capeType) != location) textures.put(capeType, location);
        } else if (kind == 1) field(holder.getClass(), "field_178862_f", "locationCape").set(holder, location);
        else {
            field(holder.getClass(), "field_110313_e", "locationCape").set(holder, location);
            Field f = field(holder.getClass(), "field_110315_c", "downloadImageCape");
            if (f != null) f.set(holder, image);
        }
    }

    /** As the resource pack shows a locked cape. */
    private static BufferedImage grey(BufferedImage picture) {
        BufferedImage out = new BufferedImage(picture.getWidth(), picture.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < out.getHeight(); y++) for (int x = 0; x < out.getWidth(); x++) {
            int p = picture.getRGB(x, y), g = ((p >> 16 & 255) * 30 + (p >> 8 & 255) * 59 + (p & 255) * 11) / 100;
            out.setRGB(x, y, p & 0xff000000 | (45 + g * 45 / 100) * 0x10101);
        }
        return out;
    }

    private static int load(Object location, BufferedImage picture) throws Exception {
        Object dynamic = type("net.minecraft.client.renderer.texture.DynamicTexture").getConstructor(BufferedImage.class).newInstance(picture);
        Object manager = call(minecraft(), new String[] {"func_110434_K", "getTextureManager", "renderEngine"});
        call(manager, new String[] {"func_110579_a", "loadTexture"}, location, dynamic);
        return ((Integer) call(dynamic, new String[] {"func_110552_b", "getGlTextureId"})).intValue();
    }

    /** 1.4.7 to 1.5.2 keep downloaded pictures by their address: this one is there already. */
    @SuppressWarnings("unchecked")
    private static void texture152(EvoCapes.Texture t, long id, BufferedImage picture, Class<?> download) throws Exception {
        Object engine = get(minecraft(), "field_71446_o", "renderEngine");
        String[] load = {"func_78353_a", "allocateAndSetupTexture"};
        t.location = "evocapes:" + Long.toHexString(id);
        t.id = ((Integer) call(engine, load, picture)).intValue();
        t.grey = ((Integer) call(engine, load, grey(picture))).intValue();
        // Its constructor would start a download.
        Field f = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        f.setAccessible(true);
        Object made = f.getType().getMethod("allocateInstance", Class.class).invoke(f.get(null), download);
        field(download, "field_78462_a", "image").set(made, picture);
        field(download, "field_78460_b", "referenceCount").setInt(made, 1 << 30);
        field(download, "field_78461_c", "textureName").setInt(made, t.id);
        field(download, "field_78459_d", "textureSetupComplete").setBoolean(made, true);
        ((Map<Object, Object>) get(engine, "field_78368_i", "urlToImageDataMap")).put(t.location, made);
    }

    static EvoCapes.Texture texture(long id, BufferedImage picture) throws Exception {
        EvoCapes.Texture t = new EvoCapes.Texture();
        Class<?> download = type("net.minecraft.client.renderer.ThreadDownloadImageData", "bar");
        if (field(download, "field_78462_a") != null) { texture152(t, id, picture, download); return t; }
        Class<?> location = type("net.minecraft.util.ResourceLocation", "net.minecraft.util.math.ResourceLocation");
        t.location = location.getConstructor(String.class, String.class).newInstance("evocapes", Long.toHexString(id));
        t.id = load(t.location, picture);
        t.grey = load(location.getConstructor(String.class, String.class).newInstance("evocapes", Long.toHexString(id) + "_grey"), grey(picture));
        // 1.6.4 and 1.7.2 ask the download whether it is there.
        if (field(type("net.minecraft.client.entity.AbstractClientPlayer"), "field_110315_c", "downloadImageCape") != null) {
            for (Constructor<?> c : download.getDeclaredConstructors()) {
                c.setAccessible(true);
                Object[] arguments = new Object[c.getParameterTypes().length];
                for (int i = 0; i < arguments.length; i++) if (c.getParameterTypes()[i] == String.class) arguments[i] = "";
                t.image = c.newInstance(arguments);
                break;
            }
            // "Uploaded", and with OptiFine also "enabled".
            for (Field f : download.getDeclaredFields()) if (f.getType() == boolean.class && !Modifier.isStatic(f.getModifiers())) { f.setAccessible(true); f.setBoolean(t.image, true); }
        }
        return t;
    }

    /** The open chest screen, or null. */
    static Object chest() throws Exception {
        Object screen = get(minecraft(), "field_71462_r", "currentScreen");
        return screen != null && type("net.minecraft.client.gui.inventory.GuiChest", "avp").isInstance(screen) ? screen : null;
    }
    static int width(Object screen) throws Exception { return ((Integer) get(screen, "field_146294_l", "field_73880_f", "width")).intValue(); }
    static int height(Object screen) throws Exception { return ((Integer) get(screen, "field_146295_m", "field_73881_g", "height")).intValue(); }

    /** Once more, over the capes. */
    static void tooltip(Object screen) throws Exception {
        Object slot = get(screen, "field_147006_u", "field_82320_o", "theSlot", "hoveredSlot");
        Object stack = slot == null ? null : call(slot, new String[] {"func_75211_c", "getStack"});
        if (stack == null) return;
        Method empty = method(stack.getClass(), 0, "func_190926_b", "isEmpty");
        if (empty != null && ((Boolean) empty.invoke(stack)).booleanValue()) return;
        Class<?> mouse = type("org.lwjgl.input.Mouse");
        int w = width(screen), h = height(screen);
        int x = ((Integer) mouse.getMethod("getX").invoke(null)).intValue() * w / ((Integer) get(minecraft(), "field_71443_c", "displayWidth")).intValue();
        int y = h - ((Integer) mouse.getMethod("getY").invoke(null)).intValue() * h / ((Integer) get(minecraft(), "field_71440_d", "displayHeight")).intValue() - 1;
        call(screen, new String[] {"func_146285_a", "func_74184_a", "renderToolTip", "drawItemStackTooltip"}, stack, x, y);
        Gl.after();
    }
}

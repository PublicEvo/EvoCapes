package evocapes;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import javax.imageio.ImageIO;

/**
 * Shows the capes of an EvoCore server, Minecraft 1.6.4 to 1.12.2. The list and the pictures come through the connection to the server
 * itself, so neither an address nor a file belongs to this mod. The game draws and swings the cape: only its texture is set.
 */
public final class EvoCapes {
    public static final String ID = "evocapes", VERSION = "1.1", CHANNEL = "evocapes:main";

    interface Sender { void send(byte[] data) throws Exception; }

    static Sender sender;
    /** Filled by the network threads, read by the game. */
    static final Queue<byte[]> received = new ConcurrentLinkedQueue<byte[]>();

    private static final Map<String, Long> worn = new HashMap<String, Long>();
    private static final Map<Long, Texture> textures = new HashMap<Long, Texture>();
    private static final Set<Long> asked = new HashSet<Long>();
    private static final Map<Object, Object[]> before = new WeakHashMap<Object, Object[]>();
    /** Slot, 1 if locked, texture. */
    private static long[][] menu = new long[0][];
    private static byte[] part;
    private static Object connection;
    private static int errors;

    static final class Texture { Object location, image; int id, grey; }

    private EvoCapes() {}

    static void error(String what, Throwable e) {
        if (errors++ < 10) { System.err.println("[EvoCapes] " + what); e.printStackTrace(); }
    }

    static void tick() {
        try {
            Object now = Game.connection();
            if (now != connection) {
                connection = now;
                received.clear(); worn.clear(); asked.clear(); menu = new long[0][]; part = null;
                if (now != null) sender.send(new byte[] {0, 1});
            }
            if (now == null) return;
            for (byte[] data; (data = received.poll()) != null;) read(data);
            for (Object player : Game.players()) wear(player);
        } catch (Throwable e) { error("tick", e); }
    }

    private static void read(byte[] data) throws Exception {
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(data));
        switch (in.readByte()) {
            case 1:
                worn.clear();
                for (int n = in.readUnsignedShort(); n > 0; n--) { String name = in.readUTF(); worn.put(name, in.readLong()); }
                break;
            case 2:
                long id = in.readLong();
                int size = in.readInt(), at = in.readInt();
                if (size < 0 || size > 1 << 22 || at < 0 || at > size) return;
                if (at == 0) part = new byte[size];
                if (part == null || part.length != size) return;
                int n = Math.min(in.available(), size - at);
                in.readFully(part, at, n);
                if (at + n == size) { BufferedImage image = ImageIO.read(new ByteArrayInputStream(part)); part = null; if (image != null) textures.put(id, Game.texture(id, image)); }
                break;
            case 3:
                menu = new long[in.readUnsignedByte()][];
                for (int i = 0; i < menu.length; i++) menu[i] = new long[] {in.readUnsignedByte(), in.readUnsignedByte(), in.readLong()};
                break;
            default:
        }
    }

    /** The texture, or null while it is on its way. */
    private static Texture texture(long id) throws Exception {
        Texture t = textures.get(id);
        if (t == null && asked.add(id)) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(bytes);
            out.writeByte(1);
            out.writeLong(id);
            sender.send(bytes.toByteArray());
        }
        return t;
    }

    private static void wear(Object player) throws Exception {
        Object holder = Game.capeHolder(player);
        if (holder == null) return;
        Long id = worn.get(Game.name(player));
        Texture t = id == null ? null : texture(id);
        Object[] old = before.get(holder);
        if (t != null) {
            if (old == null) before.put(holder, Game.cape(holder));
            Game.setCape(holder, t.location, t.image);
        } else if (old != null && id == null) {
            Game.setCape(holder, old[0], old[1]);
            before.remove(holder);
        }
    }

    /** After the screen was drawn: the capes on their slots of the server's menu. */
    static void drawn() {
        if (menu.length == 0) return;
        try {
            Object screen = Game.chest();
            if (screen == null) return;
            int left = (Game.width(screen) - 176) / 2, top = (Game.height(screen) - 222) / 2;
            Gl.begin();
            try {
                for (long[] m : menu) {
                    Texture t = texture(m[2]);
                    if (t != null) Gl.cape(m[1] != 0 ? t.grey : t.id, left + 8 + (int) (m[0] % 9) * 18, top + 18 + (int) (m[0] / 9) * 18);
                }
            } finally { Gl.end(); }
            Game.tooltip(screen);
        } catch (Throwable e) { error("menu", e); }
    }
}

package evocapes;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.EnumSet;

/** Forge for 1.4.7 to 1.6.4: its interfaces are filled in at run time, because they name classes that later versions do not have. */
final class Fml164 implements InvocationHandler, EvoCapes.Sender {
    private final EnumSet<?> ticks;
    private final Class<?> packet = Game.type("net.minecraft.network.packet.Packet250CustomPayload", "di");
    private final Method send;

    @SuppressWarnings({"unchecked", "rawtypes"})
    Fml164() throws Exception {
        ClassLoader loader = Fml164.class.getClassLoader();
        Class side = Class.forName("cpw.mods.fml.relauncher.Side"), type = Class.forName("cpw.mods.fml.common.TickType");
        Object client = Enum.valueOf(side, "CLIENT");
        ticks = EnumSet.of(Enum.valueOf(type, "CLIENT"), Enum.valueOf(type, "RENDER"));
        Class<?> ticker = Class.forName("cpw.mods.fml.common.ITickHandler"), handler = Class.forName("cpw.mods.fml.common.network.IPacketHandler");
        Class.forName("cpw.mods.fml.common.registry.TickRegistry").getMethod("registerTickHandler", ticker, side)
            .invoke(null, Proxy.newProxyInstance(loader, new Class<?>[] {ticker}, this), client);
        Class<?> network = Class.forName("cpw.mods.fml.common.network.NetworkRegistry");
        network.getMethod("registerChannel", handler, String.class, side)
            .invoke(network.getMethod("instance").invoke(null), Proxy.newProxyInstance(loader, new Class<?>[] {handler}, this), EvoCapes.CHANNEL, client);
        Method found = null;
        for (Method m : Class.forName("cpw.mods.fml.common.network.PacketDispatcher").getMethods()) if (m.getName().equals("sendPacketToServer")) found = m;
        send = found;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] arguments) throws Throwable {
        String name = method.getName();
        if (name.equals("ticks")) return ticks;
        if (name.equals("getLabel") || name.equals("toString")) return EvoCapes.ID;
        if (name.equals("hashCode")) return System.identityHashCode(proxy);
        if (name.equals("equals")) return proxy == arguments[0];
        if (name.equals("tickEnd")) {
            String now = arguments[0].toString();
            if (now.contains("CLIENT")) EvoCapes.tick();
            if (now.contains("RENDER")) EvoCapes.drawn();
        } else if (name.equals("onPacketData")) {
            for (Field f : packet.getFields()) if (f.getType() == byte[].class) EvoCapes.received.add((byte[]) f.get(arguments[1]));
        }
        return null;
    }

    @Override
    public void send(byte[] data) throws Exception { send.invoke(null, packet.getConstructor(String.class, byte[].class).newInstance(EvoCapes.CHANNEL, data)); }
}

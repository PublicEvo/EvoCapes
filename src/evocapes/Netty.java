package evocapes;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.util.AttributeKey;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/** The plugin channel of Forge from 1.7.2 on. `fml` is the package of Forge's loader, which moved in 1.8. */
@ChannelHandler.Sharable
final class Netty extends ChannelInboundHandlerAdapter implements EvoCapes.Sender {
    private final EmbeddedChannel out;
    private final Constructor<?> packet, buffer;

    @SuppressWarnings("unchecked")
    Netty(String fml) throws Exception {
        String net = fml + ".common.network.";
        Object registry = Class.forName(net + "NetworkRegistry").getField("INSTANCE").get(null);
        Method create = null;
        for (Method m : registry.getClass().getMethods()) if (m.getName().equals("newChannel") && m.getParameterTypes().length == 2) create = m;
        Map<Object, Object> channels = (Map<Object, Object>) create.invoke(registry, EvoCapes.CHANNEL, new ChannelHandler[] {this});
        EmbeddedChannel client = null;
        for (Map.Entry<Object, Object> e : channels.entrySet()) if (e.getKey().toString().equals("CLIENT")) client = (EmbeddedChannel) e.getValue();
        out = client;
        Class<?> handler = Class.forName(net + "FMLOutboundHandler");
        Field target = handler.getField("FML_MESSAGETARGET");
        Object toServer = null;
        for (Object o : Class.forName(net + "FMLOutboundHandler$OutboundTarget").getEnumConstants()) if (o.toString().equals("TOSERVER")) toServer = o;
        out.attr((AttributeKey<Object>) target.get(null)).set(toServer);
        Constructor<?> found = null;
        for (Constructor<?> c : Class.forName(net + "internal.FMLProxyPacket").getConstructors()) if (c.getParameterTypes().length == 2 && c.getParameterTypes()[1] == String.class) found = c;
        packet = found;
        buffer = packet.getParameterTypes()[0] == ByteBuf.class ? null : packet.getParameterTypes()[0].getConstructor(ByteBuf.class);
    }

    @Override
    public void channelRead(ChannelHandlerContext context, Object message) throws Exception {
        ByteBuf data = (ByteBuf) message.getClass().getMethod("payload").invoke(message);
        byte[] bytes = new byte[data.readableBytes()];
        data.getBytes(data.readerIndex(), bytes);
        EvoCapes.received.add(bytes);
    }

    @Override
    public void send(byte[] data) throws Exception {
        ByteBuf bytes = Unpooled.wrappedBuffer(data);
        out.writeAndFlush(packet.newInstance(buffer == null ? bytes : buffer.newInstance(bytes), EvoCapes.CHANNEL));
    }
}

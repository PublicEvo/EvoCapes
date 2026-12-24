package evocapes;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

/** Forge 1.8 to 1.12.2. */
@Mod(modid = EvoCapes.ID, name = "EvoCapes", version = EvoCapes.VERSION, acceptedMinecraftVersions = "[1.8,1.13)", acceptableRemoteVersions = "*")
public class NewForge {
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) throws Exception {
        if (!event.getSide().toString().equals("CLIENT")) return;
        EvoCapes.sender = new Netty("net.minecraftforge.fml");
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new NewTicks());
    }
}

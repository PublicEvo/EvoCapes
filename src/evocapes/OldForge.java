package evocapes;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;

/** Forge 1.4.7 to 1.7.10. Later versions do not look at this annotation. */
@Mod(modid = EvoCapes.ID, name = "EvoCapes", version = EvoCapes.VERSION, acceptedMinecraftVersions = "[1.4.7,1.8)", acceptableRemoteVersions = "*")
public class OldForge {
    @Mod.Init  // before 1.6
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) throws Exception {
        if (!event.getSide().toString().equals("CLIENT") || EvoCapes.sender != null) return;
        boolean first;
        try { Class.forName("cpw.mods.fml.common.gameevent.TickEvent"); first = false; } catch (ClassNotFoundException e) { first = true; }
        if (first) { EvoCapes.sender = new Fml164(); return; }
        EvoCapes.sender = new Netty("cpw.mods.fml");
        OldTicks.register();
    }
}

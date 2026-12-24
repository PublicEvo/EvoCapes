package evocapes;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

public class OldTicks {
    static void register() { FMLCommonHandler.instance().bus().register(new OldTicks()); }
    @SubscribeEvent public void client(TickEvent.ClientTickEvent e) { if (e.phase == TickEvent.Phase.END) EvoCapes.tick(); }
    @SubscribeEvent public void render(TickEvent.RenderTickEvent e) { if (e.phase == TickEvent.Phase.END) EvoCapes.drawn(); }
}

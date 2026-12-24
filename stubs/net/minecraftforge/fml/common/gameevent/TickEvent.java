package net.minecraftforge.fml.common.gameevent; public class TickEvent { public enum Phase { START, END } public final Phase phase = null;
 public static class ClientTickEvent extends TickEvent {} public static class RenderTickEvent extends TickEvent {} }

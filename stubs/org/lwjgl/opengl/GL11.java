package org.lwjgl.opengl;
/** Signatures only; the game brings the real one. */
public class GL11 {
    public static final int GL_ALL_ATTRIB_BITS = 0xFFFFF, GL_LIGHTING = 0xB50, GL_DEPTH_TEST = 0xB71, GL_TEXTURE_2D = 0xDE1, GL_BLEND = 0xBE2, GL_ALPHA_TEST = 0xBC0, GL_QUADS = 7;
    public static void glPushAttrib(int a) {} public static void glPopAttrib() {} public static void glPushMatrix() {} public static void glPopMatrix() {}
    public static void glEnable(int a) {} public static void glDisable(int a) {} public static void glTranslatef(float x, float y, float z) {}
    public static void glBindTexture(int a, int b) {} public static void glColor4f(float r, float g, float b, float a) {}
    public static void glBegin(int a) {} public static void glEnd() {} public static void glTexCoord2f(float u, float v) {} public static void glVertex3f(float x, float y, float z) {}
}

package evocapes;

import org.lwjgl.opengl.GL11;

/** Plain OpenGL, put back as it was: the game keeps its own notes of the state. */
final class Gl {
    static void begin() {
        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glTranslatef(0, 0, 250);
    }

    /** The outer side of the cape in the middle of a slot, over the item the server put there for clients without the mod. */
    static void cape(int texture, int x, int y) {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(0.545f, 0.545f, 0.545f, 1);
        quad(x, y, 16, 16, 0, 0, 0, 0);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1, 1, 1, 1);
        quad(x + 3, y, 10, 16, 1 / 64f, 1 / 32f, 11 / 64f, 17 / 32f);
    }

    private static void quad(float x, float y, float w, float h, float u0, float v0, float u1, float v1) {
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(u0, v1); GL11.glVertex3f(x, y + h, 0);
        GL11.glTexCoord2f(u1, v1); GL11.glVertex3f(x + w, y + h, 0);
        GL11.glTexCoord2f(u1, v0); GL11.glVertex3f(x + w, y, 0);
        GL11.glTexCoord2f(u0, v0); GL11.glVertex3f(x, y, 0);
        GL11.glEnd();
    }

    static void end() { GL11.glPopMatrix(); GL11.glPopAttrib(); }

    /** The game's own tooltip leaves the light on. */
    static void after() { GL11.glDisable(GL11.GL_LIGHTING); GL11.glColor4f(1, 1, 1, 1); }
}

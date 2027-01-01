package com.example.bossrush.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

/** База мини-игры. Координаты внутри панели W x H. */
abstract class MiniGame {
    static final int W = 240, H = 104;
    Boolean result; // null = ещё играем
    float time;

    abstract String title();
    abstract void update(float dt);
    abstract void draw(GuiGraphics g, Font font);
    void key(int key) { }
    void click(double x, double y) { }

    static boolean down(int key) {
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow().getWindow(), key);
    }

    /** 0 вверх, 1 вправо, 2 вниз, 3 влево; -1 другая клавиша */
    static int direction(int key) {
        return switch (key) {
            case GLFW.GLFW_KEY_UP, GLFW.GLFW_KEY_W -> 0;
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_D -> 1;
            case GLFW.GLFW_KEY_DOWN, GLFW.GLFW_KEY_S -> 2;
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_A -> 3;
            default -> -1;
        };
    }

    static final String[] ARROWS = {"↑", "→", "↓", "←"};

    static void box(GuiGraphics g, float x, float y, float w, float h, int color) {
        g.fill((int) x, (int) y, (int) (x + w), (int) (y + h), color);
    }

    static void bar(GuiGraphics g, float value, int y, int color) {
        box(g, 10, y, W - 20, 5, 0xFF303040);
        box(g, 10, y, (W - 20) * Math.max(0, Math.min(1, value)), 5, color);
    }
}

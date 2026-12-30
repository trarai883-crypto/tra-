package pvp;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class PvpClient implements ClientModInitializer {
    static final MinecraftClient MC = MinecraftClient.getInstance();
    static final Deque<Long> CLICKS = new ArrayDeque<>();
    static boolean wasDown;
    static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvpclient.properties");

    static final List<Module> MODULES = List.of(
        new Module("FPS", 5, 5, () -> "FPS: " + MC.getCurrentFps()),
        new Module("CPS", 5, 20, () -> "CPS: " + CLICKS.size()),
        new Module("Ping", 5, 35, PvpClient::ping),
        new Module("XYZ", 5, 50, () -> "XYZ: " + MC.player.getBlockPos().toShortString()),
        new Module("Keys", 5, 65, PvpClient::keys));

    static String ping() {
        var net = MC.getNetworkHandler();
        var entry = net == null ? null : net.getPlayerListEntry(MC.player.getUuid());
        return "Ping: " + (entry == null ? 0 : entry.getLatency()) + " ms";
    }

    static String keys() {
        var o = MC.options;
        String s = "";
        if (o.forwardKey.isPressed()) s += "W ";
        if (o.leftKey.isPressed()) s += "A ";
        if (o.backKey.isPressed()) s += "S ";
        if (o.rightKey.isPressed()) s += "D ";
        if (o.jumpKey.isPressed()) s += "SPACE";
        return "Keys: " + s;
    }

    static void draw(DrawContext ctx, Module m) {
        String s = m.text.get();
        int w = MC.textRenderer.getWidth(s);
        ctx.fill(m.x - 2, m.y - 2, m.x + w + 2, m.y + 11, 0x90000000);
        ctx.drawTextWithShadow(MC.textRenderer, s, m.x, m.y, 0xFFFFFF);
    }

    static void load() {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) { p.load(r); } catch (IOException e) { return; }
        for (Module m : MODULES) {
            String[] v = p.getProperty(m.name, "").split(",");
            if (v.length != 3) continue;
            m.x = Integer.parseInt(v[0]);
            m.y = Integer.parseInt(v[1]);
            m.on = Boolean.parseBoolean(v[2]);
        }
    }

    static void save() {
        Properties p = new Properties();
        for (Module m : MODULES) p.setProperty(m.name, m.x + "," + m.y + "," + m.on);
        try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, null); } catch (IOException e) { e.printStackTrace(); }
    }

    @Override
    public void onInitializeClient() {
        load();
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "Open Mod Menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, "PvP Client"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new ModMenuScreen());
        });

        HudRenderCallback.EVENT.register((ctx, tick) -> {
            long now = System.currentTimeMillis();
            boolean down = GLFW.glfwGetMouseButton(MC.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            if (down && !wasDown && MC.currentScreen == null) CLICKS.add(now);
            wasDown = down;
            while (!CLICKS.isEmpty() && now - CLICKS.peek() > 1000) CLICKS.poll();

            if (MC.player == null || MC.options.hudHidden || MC.currentScreen instanceof HudEditScreen) return;
            for (Module m : MODULES) if (m.on) draw(ctx, m);
        });
    }
}

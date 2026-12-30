package pvp;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.*;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class ModMenuScreen extends Screen {
    public ModMenuScreen() { super(Text.literal("> PVP CLIENT_")); }

    static int rainbow(int i) {
        float hue = (System.currentTimeMillis() % 3000) / 3000f + i * 0.08f;
        return MathHelper.hsvToRgb(hue % 1f, 0.8f, 1f);
    }

    static void drawList(DrawContext ctx) {
        var tr = PvpClient.MC.textRenderer;
        int y = 5, i = 0;
        for (Module m : PvpClient.MODULES) {
            if (!m.on) continue;
            int x = ctx.getScaledWindowWidth() - tr.getWidth(m.name) - 5;
            ctx.drawTextWithShadow(tr, m.name, x, y, rainbow(i++));
            y += 11;
        }
    }

    private String row(int i) {
        int n = PvpClient.MODULES.size();
        if (i == n) return "Edit HUD";
        if (i == n + 1) return "Boost FPS";
        Module m = PvpClient.MODULES.get(i);
        return m.name + (m.on ? " [ON]" : " [OFF]");
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        int x = width / 2 - 75;
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, rainbow(0));
        for (int i = 0; i < PvpClient.MODULES.size() + 2; i++) {
            int y = 40 + i * 22;
            boolean hover = mx >= x && mx < x + 150 && my >= y && my < y + 20;
            ctx.fill(x, y, x + 150, y + 20, hover ? 0xFF003300 : 0xE0000000);
            ctx.drawBorder(x, y, 150, 20, 0xFF00FF00);
            ctx.drawCenteredTextWithShadow(textRenderer, row(i), width / 2, y + 6, 0x00FF00);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int x = width / 2 - 75, n = PvpClient.MODULES.size();
        for (int i = 0; i < n + 2; i++) {
            int y = 40 + i * 22;
            if (button != 0 || mx < x || mx >= x + 150 || my < y || my >= y + 20) continue;
            if (i < n) {
                Module m = PvpClient.MODULES.get(i);
                m.on = !m.on;
            } else if (i == n) {
                client.setScreen(new HudEditScreen());
            } else {
                boost();
            }
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    private void boost() {
        GameOptions o = client.options;
        o.getGraphicsMode().setValue(GraphicsMode.FAST);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getParticles().setValue(ParticlesMode.MINIMAL);
        o.getEntityShadows().setValue(false);
        o.getAo().setValue(false);
        o.getBiomeBlendRadius().setValue(0);
        o.getViewDistance().setValue(8);
        o.getEnableVsync().setValue(false);
        o.write();
    }

    @Override
    public void close() {
        PvpClient.save();
        super.close();
    }
}

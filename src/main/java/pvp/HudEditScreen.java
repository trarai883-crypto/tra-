package pvp;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditScreen extends Screen {
    private Module held;
    private int dx, dy;

    public HudEditScreen() { super(Text.literal("Edit HUD")); }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "Drag to move. ESC to save.", width / 2, height / 2, 0xFFFF55);
        for (Module m : PvpClient.MODULES) if (m.on) PvpClient.draw(ctx, m);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (Module m : PvpClient.MODULES) {
            int w = textRenderer.getWidth(m.text.get());
            if (m.on && mx >= m.x - 2 && mx <= m.x + w + 2 && my >= m.y - 2 && my <= m.y + 11) {
                held = m;
                dx = (int) mx - m.x;
                dy = (int) my - m.y;
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double ddx, double ddy) {
        if (held == null) return false;
        held.x = Math.max(2, Math.min(width - 20, (int) mx - dx));
        held.y = Math.max(2, Math.min(height - 11, (int) my - dy));
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        held = null;
        return true;
    }

    @Override
    public void close() {
        PvpClient.save();
        super.close();
    }
}

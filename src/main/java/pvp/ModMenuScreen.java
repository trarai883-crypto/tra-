package pvp;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.option.*;
import net.minecraft.text.Text;

public class ModMenuScreen extends Screen {
    public ModMenuScreen() { super(Text.literal("PvP Client")); }

    @Override
    protected void init() {
        int x = width / 2 - 75, y = 40;
        for (Module m : PvpClient.MODULES) {
            addDrawableChild(ButtonWidget.builder(label(m), b -> {
                m.on = !m.on;
                b.setMessage(label(m));
            }).dimensions(x, y, 150, 20).build());
            y += 22;
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Edit HUD"),
            b -> client.setScreen(new HudEditScreen())).dimensions(x, y + 6, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Boost FPS"),
            b -> { boost(); b.setMessage(Text.literal("Boosted!")); }).dimensions(x, y + 28, 150, 20).build());
    }

    private Text label(Module m) { return Text.literal(m.name + ": " + (m.on ? "ON" : "OFF")); }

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
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 20, 0xFF5555);
    }

    @Override
    public void close() {
        PvpClient.save();
        super.close();
    }
}

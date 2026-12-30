package pvp;

import java.util.function.Supplier;

public class Module {
    public final String name;
    public final Supplier<String> text;
    public boolean on = true;
    public int x, y;

    public Module(String name, int x, int y, Supplier<String> text) {
        this.name = name; this.x = x; this.y = y; this.text = text;
    }
}

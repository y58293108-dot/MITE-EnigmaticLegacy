package shims.java.net.minecraft.text;

public interface Text {
    static MutableText translatable(String key) { return null; }
    static MutableText literal(String text) { return null; }
}

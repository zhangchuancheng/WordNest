package wordnest;

import java.awt.*;

/** Mode transitions with a fake window host: no native window or personal data. */
public final class LookupWindowModeTest {
    private static int assertions;

    public static void main(String[] args) {
        Host host = new Host();
        LookupWindowMode mode = new LookupWindowMode(host);
        Rectangle full = new Rectangle(host.bounds);
        check(mode.toggle() && mode.isCompact(), "enter compact mode");
        check(host.bounds.equals(new Rectangle(100, 80, 360, 420)), "compact initial size");
        check(host.minimum.equals(new Dimension(300, 260)), "compact minimum fits controls");
        host.bounds = new Rectangle(280, 130, 390, 450);
        check(mode.toggle() && !mode.isCompact(), "return to full mode");
        check(host.bounds.equals(full), "restore full size and position");
        check(host.minimum.equals(new Dimension(440, 570)), "restore full minimum");
        mode.toggle();
        check(host.bounds.equals(new Rectangle(280, 130, 390, 450)), "remember resized compact window");
        int applied = host.applied;
        host.saved = false;
        check(!mode.toggle() && mode.isCompact(), "failed note save blocks mode switch");
        check(host.applied == applied, "failed note save leaves view and bounds alone");
        host.saved = true;
        mode.toggle();
        host.state = Frame.MAXIMIZED_BOTH;
        host.bounds = new Rectangle(host.area);
        mode.rememberBounds(host.bounds, host.state);
        mode.toggle();
        check(host.state == Frame.NORMAL, "compact opens restored even from maximized full mode");
        mode.toggle();
        check(host.state == Frame.MAXIMIZED_BOTH && host.bounds.equals(full), "restore maximized state and normal bounds");

        host.area = new Rectangle(-1280, 40, 1280, 680);
        mode.toggle();
        check(host.area.contains(host.bounds), "moving between monitors keeps compact window visible");
        host.area = new Rectangle(0, 0, 280, 230);
        mode.toggle();
        check(host.area.contains(host.bounds) && host.minimum.equals(new Dimension(280, 230)),
                "small work area clamps full minimum and size");
        check(Window.getWindows().length == 0, "no native windows");
        System.out.println("PASS: " + assertions + " headless mode-transition assertions");
    }

    private static final class Host implements LookupWindowMode.Host {
        Rectangle bounds = new Rectangle(100, 80, 520, 740);
        Rectangle area = new Rectangle(0, 0, 1920, 1040);
        Dimension minimum;
        int state = Frame.NORMAL;
        int applied;
        boolean saved = true;
        public boolean flushNote() { return saved; }
        public Rectangle bounds() { return new Rectangle(bounds); }
        public Rectangle workArea() { return new Rectangle(area); }
        public int windowState() { return state; }
        public void apply(boolean compact, Rectangle bounds, Dimension minimum, int state) {
            this.bounds = new Rectangle(bounds); this.minimum = minimum; this.state = state; applied++;
        }
    }

    private static void check(boolean value, String message) {
        assertions++; if (!value) throw new AssertionError(message);
    }
}

package wordnest;

import java.awt.Dimension;
import java.awt.Frame;
import java.awt.Rectangle;

/** Keeps the two window sizes independent and saves notes before changing the view. */
final class LookupWindowMode {
    interface Host {
        boolean flushNote();
        Rectangle bounds();
        Rectangle workArea();
        int windowState();
        void apply(boolean compact, Rectangle bounds, Dimension minimum, int state);
    }

    private final Host host;
    private Rectangle fullBounds;
    private Rectangle compactBounds;
    private int fullState = Frame.NORMAL;
    private boolean compact;
    private boolean changing;

    LookupWindowMode(Host host) {
        this.host = host;
        fullBounds = new Rectangle(host.bounds());
    }

    boolean isCompact() { return compact; }

    void rememberBounds(Rectangle bounds, int state) {
        if (changing || state != Frame.NORMAL || bounds.width <= 0 || bounds.height <= 0) return;
        if (compact) compactBounds = new Rectangle(bounds);
        else fullBounds = new Rectangle(bounds);
    }

    boolean toggle() {
        if (changing || !host.flushNote()) return false;
        rememberBounds(host.bounds(), host.windowState());
        if (!compact) fullState = host.windowState() & ~Frame.ICONIFIED;
        boolean next = !compact;
        Rectangle requested = next ? compactBounds : fullBounds;
        if (requested == null) {
            Rectangle current = host.bounds();
            requested = new Rectangle(current.x, current.y, 360, 420);
        }
        Rectangle area = host.workArea();
        Dimension minimum = new Dimension(Math.min(next ? 300 : 440, area.width),
                Math.min(next ? 260 : 570, area.height));
        Rectangle target = fit(requested, minimum, area);
        changing = true;
        try {
            host.apply(next, target, minimum, next ? Frame.NORMAL : fullState);
            compact = next;
        } finally { changing = false; }
        return true;
    }

    private static Rectangle fit(Rectangle requested, Dimension minimum, Rectangle area) {
        int width = Math.min(area.width, Math.max(minimum.width, requested.width));
        int height = Math.min(area.height, Math.max(minimum.height, requested.height));
        return new Rectangle(Math.max(area.x, Math.min(requested.x, area.x + area.width - width)),
                Math.max(area.y, Math.min(requested.y, area.y + area.height - height)), width, height);
    }
}

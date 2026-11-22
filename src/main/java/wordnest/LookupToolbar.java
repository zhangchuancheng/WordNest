package wordnest;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Compact, window-independent navigation shared with headless layout previews. */
final class LookupToolbar extends JPanel {
    private JPanel navigationRow;
    private JPanel utilityRow;
    private JButton mode;
    private JButton help;

    LookupToolbar(JToggleButton lookup, JToggleButton library, JToggleButton pin,
                  JToggleButton watch, JButton help) {
        this(lookup, library, pin, watch, help, null);
    }

    LookupToolbar(JToggleButton lookup, JToggleButton library, JToggleButton pin,
                  JToggleButton watch, JButton help, JButton mode) {
        super(new BorderLayout(5, 0)); setOpaque(false); Theme.pad(this, 12, 18, 12, 18);
        ButtonGroup pages = new ButtonGroup(); pages.add(lookup); pages.add(library); lookup.setSelected(true);
        JPanel tabs = Theme.panel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        tabs.add(lookup); tabs.add(library);
        JPanel modes = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        modes.add(pin); modes.add(watch); modes.add(help);
        for (AbstractButton button : new AbstractButton[]{lookup, library, pin, watch, help}) {
            button.setFont(Theme.font(Font.PLAIN, 12)); button.setBorder(new EmptyBorder(8, 9, 8, 9));
        }
        if (mode == null) {
            add(tabs, BorderLayout.WEST); add(modes, BorderLayout.EAST);
        } else {
            this.mode = mode; this.help = help;
            mode.setFont(Theme.font(Font.PLAIN, 12)); mode.setBorder(new EmptyBorder(8, 9, 8, 9));
            navigationRow = Theme.panel(new BorderLayout());
            navigationRow.add(tabs, BorderLayout.WEST); navigationRow.add(mode, BorderLayout.EAST);
            utilityRow = Theme.panel(new BorderLayout()); utilityRow.add(modes, BorderLayout.EAST);
            setLayout(new BorderLayout(0, 7));
            add(navigationRow, BorderLayout.NORTH); add(utilityRow, BorderLayout.SOUTH);
        }
    }

    void setCompact(boolean compact) {
        if (mode == null) return;
        mode.getParent().remove(mode);
        if (compact) utilityRow.add(mode, BorderLayout.WEST);
        else navigationRow.add(mode, BorderLayout.EAST);
        navigationRow.setVisible(!compact);
        help.setVisible(!compact);
        mode.setText(compact ? "完整模式" : "简洁模式");
        Theme.pad(this, compact ? 10 : 12, compact ? 12 : 18, compact ? 10 : 12, compact ? 12 : 18);
        revalidate(); repaint();
    }
}

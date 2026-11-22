package wordnest;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/** Exercises complete translations, narrow layouts, scrolling and both toolbar modes headlessly. */
public final class CompactDefinitionPanelTest {
    private static int assertions;

    public static void main(String[] args) throws Exception {
        Path output = Files.createDirectories(Path.of(args[0]));
        DictionaryRepository dictionary = DictionaryTestResources.load();
        Theme.install();
        SwingUtilities.invokeAndWait(() -> {
            try {
                CompactDefinitionPanel panel = new CompactDefinitionPanel();
                for (String word : new String[]{"release", "get", "set", "tokenization", "take into account"}) {
                    WordEntry entry = dictionary.lookup(word).orElseThrow();
                    panel.showWord(entry);
                    verifyContent(panel, entry);
                    for (int width : new int[]{260, 334, 480, 260}) verifyLayout(panel, width, 180);
                }
                WordEntry longEntry = new WordEntry("long-unbroken-headword-" + "abcdefghij".repeat(12), "not shown",
                        "n. 完整保留原文（含标点）；<原样文本>\n[计算机] 未标词性的补充行\n"
                                + "vt. 这是一条需要换行显示的中文释义，末尾内容也应可以完整阅读。\n".repeat(80)
                                + "最后一条释义：不能被截断。", "ENGLISH_MUST_NOT_APPEAR", "ielts", "");
                panel.showWord(longEntry);
                verifyContent(panel, longEntry);
                for (int width : new int[]{260, 334, 480, 260}) verifyLayout(panel, width, 130);
                check(!content(panel).contains(longEntry.definition()), "no English definitions in compact view");
                WordEntry empty = new WordEntry("empty", "", "", "English only", "", "");
                panel.showWord(empty);
                check(content(panel).equals("empty\n该词条暂无中文释义。"), "missing Chinese is explicit");
                panel.showText("没有找到这个词或短语", "请检查拼写或缩短短语。");
                check(content(panel).contains("请检查拼写"), "missing result replaces stale definitions");

                JButton mode = Theme.button("简洁模式", false);
                JToggleButton lookup = Theme.toggle("查词");
                JToggleButton library = Theme.toggle("生词本  10000");
                JToggleButton pin = Theme.toggle("置顶"); pin.setSelected(true);
                JToggleButton watch = Theme.toggle("复制查词"); watch.setSelected(true);
                JButton help = Theme.button("设置", false);
                LookupToolbar toolbar = new LookupToolbar(lookup, library, pin, watch, help, mode);
                for (boolean compact : new boolean[]{false, true, false, true}) {
                    toolbar.setCompact(compact);
                    check(mode.getText().equals(compact ? "完整模式" : "简洁模式"), "toggle names destination mode");
                    check(help.isVisible() != compact, "settings hidden only in compact mode");
                    check(pin.isSelected() && watch.isSelected(), "pin and clipboard selection preserved");
                    for (int width : compact ? new int[]{284, 300, 360} : new int[]{424, 440, 520}) {
                        toolbar.setSize(width, toolbar.getPreferredSize().height); layout(toolbar);
                        verifyButtons(toolbar);
                    }
                }

                JPanel preview = new JPanel(new BorderLayout(0, 8)); preview.setBackground(Theme.PAPER);
                preview.add(toolbar, BorderLayout.NORTH);
                JPanel center = Theme.panel(new BorderLayout(0, 12)); Theme.pad(center, 0, 12, 0, 12);
                JPanel search = Theme.panel(new BorderLayout(8, 0));
                JTextField query = new JTextField("release"); query.setFont(Theme.font(Font.PLAIN, 14));
                Theme.pad(query, 10, 11, 10, 11);
                search.add(query, BorderLayout.CENTER); search.add(Theme.button("查询", true), BorderLayout.EAST);
                center.add(search, BorderLayout.NORTH);
                panel.showWord(dictionary.lookup("release").orElseThrow()); center.add(panel, BorderLayout.CENTER);
                preview.add(center, BorderLayout.CENTER);
                JLabel status = Theme.label("查询完成 · release", 11, Theme.MUTED); Theme.pad(status, 6, 14, 10, 14);
                preview.add(status, BorderLayout.SOUTH);
                preview.setSize(360, 388); layout(preview); layout(preview);
                BufferedImage image = new BufferedImage(360, 388, BufferedImage.TYPE_INT_RGB);
                Graphics2D graphics = image.createGraphics(); preview.printAll(graphics); graphics.dispose();
                ImageIO.write(image, "png", output.resolve("compact-query-preview.png").toFile());
                check(Window.getWindows().length == 0, "no Window created");
                System.out.println("PASS: " + assertions + " headless compact-view assertions");
            } catch (Exception failure) { throw new RuntimeException(failure); }
        });
    }

    private static void verifyContent(CompactDefinitionPanel panel, WordEntry entry) {
        check(content(panel).equals(entry.word() + "\n" + entry.translation()), "complete source translation: " + entry.word());
        check(!text(panel).isEditable(), "definition is read-only and selectable");
        check(text(panel).getCaretPosition() == 0, "new lookup starts at top");
        check(((JScrollPane) panel.getComponent(0)).getViewport().getViewPosition().y == 0,
                "new lookup resets a previously scrolled viewport");
        var paragraphs = text(panel).getDocument().getDefaultRootElement();
        for (int i = 1; i < paragraphs.getElementCount(); i++)
            check(javax.swing.text.StyleConstants.getSpaceBelow(paragraphs.getElement(i).getAttributes()) == 0,
                    "new entry does not inherit headword paragraph spacing in its meanings");
    }

    private static void verifyLayout(CompactDefinitionPanel panel, int width, int height) throws Exception {
        panel.setSize(width, height);
        for (int i = 0; i < 4; i++) layout(panel);
        JTextPane text = text(panel);
        JScrollPane scroll = (JScrollPane) panel.getComponent(0);
        check(text.getWidth() <= scroll.getViewport().getExtentSize().width, "wrap at viewport width");
        Rectangle2D last = text.modelToView2D(text.getDocument().getLength());
        check(last != null && last.getMaxY() <= text.getHeight(), "last meaning has layout space");
        for (int i = 0; i < text.getDocument().getLength(); i += 17) {
            Rectangle2D character = text.modelToView2D(i);
            check(character != null && character.getMaxX() <= text.getWidth(), "long text remains inside viewport width");
        }
        text.scrollRectToVisible(last.getBounds());
        Rectangle visible = scroll.getViewport().getViewRect();
        check(last.getMaxY() <= visible.getMaxY() + 1, "last meaning reachable by vertical scrolling");
    }

    private static JTextPane text(CompactDefinitionPanel panel) {
        return (JTextPane) ((JScrollPane) panel.getComponent(0)).getViewport().getView();
    }

    private static String content(CompactDefinitionPanel panel) {
        // Inspect displayed document text; EditorKit serialization uses Windows CRLF.
        try { return text(panel).getDocument().getText(0, text(panel).getDocument().getLength()); }
        catch (javax.swing.text.BadLocationException failure) { throw new AssertionError(failure); }
    }

    private static void verifyButtons(Container toolbar) {
        List<AbstractButton> buttons = new ArrayList<>(); collect(toolbar, buttons);
        List<Rectangle> occupied = new ArrayList<>();
        for (AbstractButton button : buttons) {
            boolean visible = true;
            for (Component node = button; node != toolbar; node = node.getParent()) visible &= node.isVisible();
            if (!visible) continue;
            Rectangle bounds = SwingUtilities.convertRectangle(button.getParent(), button.getBounds(), toolbar);
            check(bounds.x >= 0 && bounds.getMaxX() <= toolbar.getWidth(), "button fits toolbar: " + button.getText());
            check(button.getWidth() >= button.getPreferredSize().width, "button text is not clipped: " + button.getText());
            for (Rectangle prior : occupied) check(!prior.intersects(bounds), "toolbar controls do not overlap");
            occupied.add(bounds);
        }
    }

    private static void collect(Container parent, List<AbstractButton> buttons) {
        for (Component child : parent.getComponents()) {
            if (child instanceof AbstractButton button) buttons.add(button);
            if (child instanceof Container container) collect(container, buttons);
        }
    }

    private static void layout(Container parent) {
        parent.doLayout();
        for (Component child : parent.getComponents()) if (child instanceof Container nested) layout(nested);
    }

    private static void check(boolean value, String message) {
        assertions++; if (!value) throw new AssertionError(message);
    }
}

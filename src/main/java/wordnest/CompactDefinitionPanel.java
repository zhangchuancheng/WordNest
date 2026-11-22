package wordnest;

import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;

/** A scrollable, selectable headword and the entire original Chinese translation. */
final class CompactDefinitionPanel extends JPanel {
    private final JTextPane text = new JTextPane() {
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
    };
    private final JScrollPane scroll = new JScrollPane(text);

    CompactDefinitionPanel() {
        super(new BorderLayout());
        setOpaque(false);
        setName("compact-definitions");
        text.setEditorKit(new StyledEditorKit() {
            @Override public ViewFactory getViewFactory() {
                ViewFactory defaults = super.getViewFactory();
                return element -> AbstractDocument.ContentElementName.equals(element.getName())
                        ? new LabelView(element) {
                            @Override public float getMinimumSpan(int axis) {
                                return axis == View.X_AXIS ? 0 : super.getMinimumSpan(axis);
                            }
                        } : defaults.create(element);
            }
        });
        text.setName("compact-definition-text");
        text.setEditable(false);
        text.setBackground(Theme.WHITE);
        text.setForeground(Theme.INK);
        text.setFont(Theme.font(Font.PLAIN, 16));
        text.setMargin(new Insets(14, 14, 16, 14));
        text.getAccessibleContext().setAccessibleName("单词与完整中文释义");
        scroll.setBorder(BorderFactory.createLineBorder(Theme.LINE));
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(20);
        add(scroll, BorderLayout.CENTER);
    }

    void showWord(WordEntry entry) {
        showText(entry.word(), entry.translation().isBlank() ? "该词条暂无中文释义。" : entry.translation());
    }

    void showText(String heading, String translation) {
        StyledDocument document = text.getStyledDocument();
        SimpleAttributeSet titleStyle = new SimpleAttributeSet();
        StyleConstants.setFontFamily(titleStyle, Theme.font(Font.BOLD, 23).getFamily());
        StyleConstants.setFontSize(titleStyle, 23);
        StyleConstants.setBold(titleStyle, true);
        StyleConstants.setForeground(titleStyle, Theme.GREEN);
        SimpleAttributeSet meaningStyle = new SimpleAttributeSet();
        StyleConstants.setFontFamily(meaningStyle, Theme.font(Font.PLAIN, 16).getFamily());
        StyleConstants.setFontSize(meaningStyle, 16);
        StyleConstants.setForeground(meaningStyle, Theme.INK);
        try {
            document.remove(0, document.getLength());
            document.insertString(0, heading + "\n", titleStyle);
            document.insertString(document.getLength(), translation, meaningStyle);
            SimpleAttributeSet paragraphs = new SimpleAttributeSet();
            StyleConstants.setLineSpacing(paragraphs, 0.18f);
            StyleConstants.setSpaceAbove(paragraphs, 2);
            document.setParagraphAttributes(0, document.getLength(), paragraphs, true);
            SimpleAttributeSet titleParagraph = new SimpleAttributeSet();
            StyleConstants.setSpaceBelow(titleParagraph, 10);
            document.setParagraphAttributes(0, heading.length(), titleParagraph, false);
        } catch (BadLocationException impossible) {
            throw new IllegalStateException("Could not display the dictionary entry", impossible);
        }
        text.setCaretPosition(0);
        scroll.getViewport().setViewPosition(new Point(0, 0));
        scroll.getVerticalScrollBar().setValue(0);
    }
}

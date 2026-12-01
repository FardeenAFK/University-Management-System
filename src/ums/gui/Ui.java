/*
 * University Management System
 * BIC1224 Object-Oriented Programming - Java Team Project
 * Course Lecturer: Prof. Dr. Syed Akhter Hossain
 *
 * Team:
 *   Md Fardeen Islam - 1702600414
 *   MD Zahirul Islam - 1702600421
 *   Km TARIFUL ISLAM SHOCCHO - 1702500411
 *
 * Written by: Md Fardeen Islam (1702600414) - interface and storage
 */
package ums.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.IntConsumer;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicTextFieldUI;
import javax.swing.table.TableCellRenderer;

/**
 * Look of the window, in the style of Apple's interface guidelines: light grey background,
 * white cards, system blue for actions, and soft tints for status tags (green = passed / seats
 * free, orange = filling up, red = failed / full, indigo = postgraduate). Every colour comes
 * with a word, never colour alone.
 */
final class Ui {

    private Ui() { }

    // ---------- neutral palette (Apple system greys) ----------
    static final Color BG = new Color(0xF5F5F7);
    static final Color CARD = Color.WHITE;
    static final Color INSET = new Color(0xFAFAFC);       // card inside a card
    static final Color TEXT = new Color(0x1D1D1F);        // label
    static final Color MUTED = new Color(0x6E6E73);       // secondary label
    static final Color FAINT = new Color(0x86868B);       // tertiary label
    static final Color LINE = new Color(0xE5E5EA);        // separator
    static final Color FIELD_LINE = new Color(0xD2D2D7);
    static final Color FILL = new Color(0xEEEEF0);        // grey button, segmented track
    static final Color FILL_HOVER = new Color(0xE4E4E8);

    // ---------- accents ----------
    static final Color BLUE = new Color(0x0071E3);        // filled button
    static final Color BLUE_HOVER = new Color(0x0062C4);
    static final Color BLUE_TEXT = new Color(0x0066CC);   // blue text on white (5.6:1)
    static final Color BLUE_TINT = new Color(0xE8F1FD);
    static final Color RED = new Color(0xFF3B30);
    static final Color RED_FILL = new Color(0xE0352B);    // white text passes on this
    static final Color RED_HOVER = new Color(0xC92D24);
    static final Color RED_TEXT = new Color(0xD70015);
    static final Color GREEN_TEXT = new Color(0x1F7A35);
    static final Color GREEN_TINT = new Color(0xE8F7EC);
    static final Color GREEN = new Color(0x34C759);
    static final Color INDIGO_TEXT = new Color(0x5856D6);
    static final Color ORANGE_TEXT = new Color(0xB25000);

    /** Tag colours: [dot, soft tint, readable text]. */
    static final Color[] T_BLUE = {new Color(0x0A84FF), new Color(0xE8F1FD), new Color(0x0B57B0)};
    static final Color[] T_INDIGO = {new Color(0x5856D6), new Color(0xEEEEFB), new Color(0x3C3AB0)};
    static final Color[] T_GREEN = {new Color(0x34C759), new Color(0xE8F7EC), new Color(0x1F7A35)};
    static final Color[] T_ORANGE = {new Color(0xFF9500), new Color(0xFFF3E3), new Color(0xA34F00)};
    static final Color[] T_RED = {new Color(0xFF3B30), new Color(0xFFECEB), new Color(0xD70015)};
    static final Color[] T_GRAY = {new Color(0xAEAEB2), new Color(0xF2F2F4), new Color(0x6E6E73)};
    static final Color[] T_TEAL = {new Color(0x30B0C7), new Color(0xE6F6F9), new Color(0x0E6E80)};

    // ---------- type: Apple's system font (SF) on a Mac, Segoe UI on Windows ----------
    private static final String FAMILY = pickFamily();

    static Font font(int style, float size) {
        Font f = new Font(FAMILY, style, 1).deriveFont(style, size);
        // Apple tightens letter spacing as text gets bigger; Java does not, so do it here.
        float tracking = size >= 20 ? -0.026f : size >= 15 ? -0.018f : -0.012f;
        return f.deriveFont(java.util.Collections.singletonMap(java.awt.font.TextAttribute.TRACKING, tracking));
    }

    private static String pickFamily() {
        String[] wanted = {".AppleSystemUIFont", "SF Pro Text", "Segoe UI", "Inter", "Helvetica Neue", "Arial"};
        String[] have = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String w : wanted) for (String h : have) if (h.equalsIgnoreCase(w)) return h;
        return Font.SANS_SERIF;
    }

    static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    // =====================================================================
    /** Rounded card. White cards get a very soft shadow, like a macOS panel. */
    static class Card extends JPanel {
        private Color fill;
        private Color edge;
        private final int radius;
        private final boolean shadow;

        Card(LayoutManager layout) { this(layout, CARD, null, 14, true); }

        Card(LayoutManager layout, Color fill, Color edge, int radius, boolean shadow) {
            super(layout);
            this.fill = fill;
            this.edge = edge;
            this.radius = radius;
            this.shadow = shadow;
            setOpaque(false);
        }

        void setColors(Color fill, Color edge) {
            this.fill = fill;
            this.edge = edge;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int w = getWidth(), h = getHeight() - (shadow ? 2 : 0);
            if (shadow) {
                g2.setColor(new Color(0, 0, 0, 9));
                g2.fillRoundRect(0, 2, w - 1, h, radius, radius);
                g2.setColor(new Color(0, 0, 0, 14));
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
            }
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w - 1, h - 1, radius, radius);
            if (edge != null) {
                g2.setColor(edge);
                g2.drawRoundRect(0, 0, w - 1, h - 1, radius, radius);
            }
            g2.dispose();
        }
    }

    // =====================================================================
    /**
     * Button styles after Apple's: FILLED (blue), DANGER (red, the emergency action),
     * GRAY (light grey with blue text, for everything secondary).
     */
    static class Btn extends JButton {
        enum Kind { FILLED, DANGER, GRAY }

        private Color fill, hoverFill, edge, ink;
        private boolean hover, spotlight;

        Btn(String text, Kind kind) {
            super(text);
            setUI(new BasicButtonUI());
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setFont(font(Font.BOLD, 13f));
            setBorder(new EmptyBorder(8, 16, 8, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setKind(kind);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setKind(Kind kind) {
            switch (kind) {
                case FILLED: setColors(BLUE, BLUE_HOVER, null, Color.WHITE); break;
                case DANGER: setColors(RED_FILL, RED_HOVER, null, Color.WHITE); break;
                default: setColors(FILL, FILL_HOVER, null, BLUE_TEXT); break;
            }
        }

        void setColors(Color fill, Color hoverFill, Color edge, Color ink) {
            this.fill = fill; this.hoverFill = hoverFill; this.edge = edge; this.ink = ink;
            setForeground(ink);
            repaint();
        }

        /** Highlights the button during the guided demo. */
        void setSpotlight(boolean on) {
            spotlight = on;
            repaint();
        }

        @Override
        public void setEnabled(boolean b) {
            super.setEnabled(b);
            setCursor(Cursor.getPredefinedCursor(b ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int w = getWidth(), h = getHeight();
            Color f = !isEnabled() ? FILL : hover ? hoverFill : fill;
            if (isEnabled() && getModel().isPressed()) f = f.darker();
            g2.setColor(f);
            g2.fillRoundRect(0, 0, w - 1, h - 1, 10, 10);
            if (edge != null && isEnabled()) {
                g2.setColor(edge);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 9, 9);
            }
            if (spotlight) {
                g2.setColor(new Color(255, 149, 0, 230));
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 10, 10);
            } else if (isFocusOwner()) {
                g2.setColor(new Color(0, 113, 227, 110));
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, 10, 10);
            }
            g2.dispose();
            setForeground(isEnabled() ? ink : FAINT);
            super.paintComponent(g);
        }
    }

    // =====================================================================
    /** Text field: white, hairline edge, soft blue focus ring, grey hint while empty. */
    static class TextBox extends JTextField {
        private final String hint;

        TextBox(String hint) {
            this.hint = hint;
            setUI(new BasicTextFieldUI());
            setOpaque(false);
            setFont(font(Font.PLAIN, 14f));
            setForeground(TEXT);
            setCaretColor(TEXT);
            setSelectionColor(new Color(0xB3D7FF));
            setSelectedTextColor(TEXT);
            setBorder(new RoundEdge());
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) { repaint(); }
                @Override public void focusLost(FocusEvent e) { repaint(); }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width, Math.max(d.height, 36));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            g2.dispose();
            super.paintComponent(g);
            if (getText().isEmpty() && hint != null && !hint.isEmpty()) {
                Graphics2D h = smooth(g);
                h.setColor(FAINT);
                h.setFont(getFont());
                Insets in = getInsets();
                FontMetrics fm = h.getFontMetrics();
                h.drawString(hint, in.left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                h.dispose();
            }
        }
    }

    private static class RoundEdge extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = smooth(g);
            if (c.hasFocus()) {
                g2.setColor(new Color(0, 113, 227, 70));
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(x + 1, y + 1, w - 3, h - 3, 10, 10);
                g2.setColor(BLUE);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(x, y, w - 1, h - 1, 10, 10);
            } else {
                g2.setColor(FIELD_LINE);
                g2.drawRoundRect(x, y, w - 1, h - 1, 10, 10);
            }
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) { return new Insets(7, 12, 7, 12); }

        @Override
        public Insets getBorderInsets(Component c, Insets i) {
            i.set(7, 12, 7, 12);
            return i;
        }
    }

    // =====================================================================
    /** Small rounded tag with a dot and a word, e.g. "Critical" or "Available". */
    static class Pill extends JComponent {
        private String text;
        private Color bg, fg, dot;

        Pill(String text, Color bg, Color fg, Color dot) {
            setFont(font(Font.BOLD, 12f));
            set(text, bg, fg, dot);
        }

        void set(String text, Color bg, Color fg, Color dot) {
            this.text = text; this.bg = bg; this.fg = fg; this.dot = dot;
            revalidate();
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            return new Dimension(fm.stringWidth(text) + 28, 24);
        }

        @Override public Dimension getMaximumSize() { return getPreferredSize(); }
        @Override public Dimension getMinimumSize() { return getPreferredSize(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            paintPill(g2, text, bg, fg, dot, 0, (getHeight() - 24) / 2, getFont());
            g2.dispose();
        }
    }

    static int paintPill(Graphics2D g2, String text, Color bg, Color fg, Color dot, int x, int y, Font f) {
        g2.setFont(f);
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(text) + 28;
        g2.setColor(bg);
        g2.fillRoundRect(x, y, w, 24, 24, 24);
        g2.setColor(dot);
        g2.fillOval(x + 10, y + 9, 7, 7);
        g2.setColor(fg);
        g2.drawString(text, x + 21, y + (24 + fm.getAscent() - fm.getDescent()) / 2);
        return w;
    }

    /** Table cell that shows a tag. The function turns the cell value into [dot, tint, text] colours (or null for plain text). */
    static class PillCell extends JComponent implements TableCellRenderer {
        private final java.util.function.Function<String, Color[]> tone;
        private String text = "";
        private Color[] colours;
        private Color rowBg = Color.WHITE;

        /** The words drawn in the tag; subclasses may reword the value. */
        protected String display(String value) { return value; }

        PillCell(java.util.function.Function<String, Color[]> tone) {
            this.tone = tone;
            setFont(font(Font.BOLD, 12f));
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
            String raw = v == null ? "" : v.toString();
            colours = raw.isEmpty() ? null : tone.apply(raw);
            text = display(raw);
            rowBg = sel ? t.getSelectionBackground() : t.getBackground();
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(rowBg);
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.setColor(new Color(0xF0F0F3));
            g2.fillRect(0, getHeight() - 1, getWidth(), 1);
            if (colours != null) paintPill(g2, text, colours[1], colours[2], colours[0], 12, (getHeight() - 24) / 2, getFont());
            else if (!text.isEmpty()) {
                g2.setColor(MUTED);
                g2.setFont(font(Font.PLAIN, 13f));
                g2.drawString(text, 12, (getHeight() + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2);
            }
            g2.dispose();
        }
    }

    // =====================================================================
    /** macOS-style segmented control: grey track, chosen option on a raised white pill. */
    static class Segmented extends JComponent {
        private final String[] options;
        private int selected;
        private final IntConsumer onChange;
        private float pos;                      // animated position of the white pill, in segments
        private javax.swing.Timer slide;

        Segmented(String[] options, int selected, IntConsumer onChange) {
            this.options = options;
            this.selected = selected;
            this.pos = selected;
            this.onChange = onChange;
            setFont(font(Font.BOLD, 13f));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    int seg = Math.max(1, (getWidth() - 4) / options.length);
                    select(Math.min(options.length - 1, Math.max(0, (e.getX() - 2) / seg)));
                }
            });
        }

        void select(int i) {
            if (i == selected) return;
            selected = i;
            animateTo(i);
            onChange.accept(i);
        }

        private void animateTo(int target) {
            if (slide != null) slide.stop();
            final float from = pos;
            final long start = System.currentTimeMillis();
            slide = new javax.swing.Timer(12, e -> {
                float t = Math.min(1f, (System.currentTimeMillis() - start) / 160f);
                float eased = 1f - (1f - t) * (1f - t) * (1f - t);      // ease-out
                pos = from + (target - from) * eased;
                repaint();
                if (t >= 1f) ((javax.swing.Timer) e.getSource()).stop();
            });
            slide.start();
        }

        int getSelected() { return selected; }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(getFont());
            int max = 0;
            for (String o : options) max = Math.max(max, fm.stringWidth(o));
            return new Dimension((max + 34) * options.length + 4, 34);
        }

        @Override public Dimension getMaximumSize() { return getPreferredSize(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            int w = getWidth(), h = getHeight();
            g2.setColor(FILL);
            g2.fillRoundRect(0, 0, w, h, 10, 10);
            int seg = (w - 4) / options.length;
            int x = 2 + Math.round(pos * seg);
            g2.setColor(new Color(0, 0, 0, 16));
            g2.fillRoundRect(x, 3, seg, h - 4, 8, 8);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(x, 2, seg, h - 4, 8, 8);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            for (int i = 0; i < options.length; i++) {
                if (i > 0 && i != selected && i - 1 != selected) {
                    g2.setColor(new Color(0xD1D1D6));
                    g2.fillRect(2 + i * seg, 9, 1, h - 18);
                }
                g2.setColor(i == selected ? TEXT : MUTED);
                int tx = 2 + i * seg + (seg - fm.stringWidth(options[i])) / 2;
                g2.drawString(options[i], tx, (h + fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.dispose();
        }
    }

    // =====================================================================
    /** One horizontal bar: label, rounded coloured bar, count. */
    static class Bar extends JComponent {
        private final String label;
        private final int value, max;
        private final Color colour;

        Bar(String label, int value, int max, Color colour) {
            this.label = label; this.value = value; this.max = max; this.colour = colour;
            setFont(font(Font.PLAIN, 13f));
        }

        @Override public Dimension getPreferredSize() { return new Dimension(300, 30); }
        @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 30); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int base = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
            g2.setColor(TEXT);
            g2.drawString(label, 0, base);
            int x0 = 88, x1 = getWidth() - 36, bw = Math.max(0, x1 - x0);
            g2.setColor(FILL);
            g2.fillRoundRect(x0, getHeight() / 2 - 4, bw, 8, 8, 8);
            if (value > 0 && max > 0) {
                g2.setColor(colour);
                g2.fillRoundRect(x0, getHeight() / 2 - 4, Math.max(8, bw * value / max), 8, 8, 8);
            }
            g2.setColor(TEXT);
            g2.setFont(font(Font.BOLD, 13f));
            String v = String.valueOf(value);
            g2.drawString(v, getWidth() - g2.getFontMetrics().stringWidth(v), base);
            g2.dispose();
        }
    }

    // =====================================================================
    /** App icon: indigo-to-blue rounded square with a white graduation cap. */
    static class Logo extends JComponent {
        private final int size;

        Logo(int size) { this.size = size; }

        @Override public Dimension getPreferredSize() { return new Dimension(size, size); }
        @Override public Dimension getMaximumSize() { return getPreferredSize(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            paintLogo(g2, size);
            g2.dispose();
        }
    }

    static void paintLogo(Graphics2D g2, int size) {
        g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(0x5E5CE6), size, size, new Color(0x0A84FF)));
        g2.fillRoundRect(0, 0, size, size, size * 9 / 20, size * 9 / 20);
        g2.setColor(Color.WHITE);
        float s = size / 100f;
        java.awt.geom.Path2D cap = new java.awt.geom.Path2D.Float();
        cap.moveTo(50 * s, 24 * s); cap.lineTo(88 * s, 42 * s); cap.lineTo(50 * s, 60 * s); cap.lineTo(12 * s, 42 * s); cap.closePath();
        g2.fill(cap);
        java.awt.geom.Path2D base = new java.awt.geom.Path2D.Float();
        base.moveTo(28 * s, 51 * s); base.lineTo(28 * s, 66 * s);
        base.curveTo(38 * s, 76 * s, 62 * s, 76 * s, 72 * s, 66 * s); base.lineTo(72 * s, 51 * s); base.lineTo(50 * s, 62 * s); base.closePath();
        g2.fill(base);
        g2.setStroke(new BasicStroke(Math.max(1.5f, 3.2f * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new java.awt.geom.Line2D.Float(82 * s, 45 * s, 82 * s, 66 * s));
        g2.fill(new java.awt.geom.Ellipse2D.Float(78.5f * s, 64 * s, 7 * s, 7 * s));
    }

    /** Small coloured dot. */
    static class Dot extends JComponent {
        private Color colour;

        Dot(Color colour) { this.colour = colour; }

        void setColour(Color c) { colour = c; repaint(); }

        @Override public Dimension getPreferredSize() { return new Dimension(10, 16); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(colour);
            g2.fillOval(1, (getHeight() - 8) / 2, 8, 8);
            g2.dispose();
        }
    }
}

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

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import ums.exception.UmsException;
import ums.model.Course;
import ums.model.Department;
import ums.model.Enrollment;
import ums.model.PostgraduateStudent;
import ums.model.Student;
import ums.service.FileManager;
import ums.service.SampleData;
import ums.service.UniversityManager;

/**
 * Main window. A sidebar with six pages (Overview, Students, Courses, Enrollment, Results,
 * Reports). Every button calls UniversityManager; any rule it breaks comes back as a custom
 * exception whose message is shown in the banner at the top. After every change the pages
 * refresh and the data is saved to text files on a background thread.
 */
public class UmsApp extends JFrame {
    private static final long serialVersionUID = 1L;
    static final String APP = "University Management System";

    // pages, in sidebar order
    static final String OVERVIEW = "Overview", STUDENTS = "Students", COURSES = "Courses",
            ENROLL = "Enrollment", RESULTS = "Results", REPORTS = "Reports";
    private static final String[] PAGES = {OVERVIEW, STUDENTS, COURSES, ENROLL, RESULTS, REPORTS};
    private static final String[] SUBTITLES = {
        "The semester at a glance",
        "Register, update and find students",
        "Create courses and set their seats",
        "Enroll students in courses",
        "Record marks; grades are worked out for you",
        "Transcripts, class lists and the university summary",
    };
    private static final Color[] PAGE_COLOURS = {Ui.T_BLUE[0], Ui.T_INDIGO[0], Ui.T_TEAL[0], Ui.T_ORANGE[0], Ui.T_GREEN[0], new Color(0xAF52DE)};

    private UniversityManager m;
    private final FileManager files;
    private boolean demoMode;

    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final Map<String, NavItem> nav = new LinkedHashMap<>();
    private String page = OVERVIEW;
    private final JLabel pageTitle = Ui.label(OVERVIEW, Font.BOLD, 26f, Ui.TEXT);
    private final JLabel pageSub = Ui.label(SUBTITLES[0], Font.PLAIN, 14f, Ui.MUTED);
    private final Banner banner = new Banner();
    private final JLabel saveStatus = Ui.label("Not saved yet", Font.PLAIN, 12f, Ui.FAINT);
    private final Ui.Dot saveDot = new Ui.Dot(Ui.FAINT);
    final Ui.TextBox search = new Ui.TextBox("Find a student by ID");
    final Ui.Btn demoBtn = new Ui.Btn("▶  Play demo", Ui.Btn.Kind.GRAY);

    final OverviewPage overview;
    final StudentsPage students;
    final CoursesPage courses;
    final EnrollPage enroll;
    final ResultsPage results;
    final ReportsPage reports;
    private final Demo demo;

    public UmsApp(UniversityManager manager, FileManager files) {
        super(APP);
        this.files = files;
        overview = new OverviewPage();
        students = new StudentsPage();
        courses = new CoursesPage();
        enroll = new EnrollPage();
        results = new ResultsPage();
        reports = new ReportsPage();
        demo = new Demo();
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(1120, 720));
        setSize(1320, 840);
        setLocationRelativeTo(null);
        setIconImage(appIcon());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.BG);
        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setOpaque(false);
        main.add(buildTopBar(), BorderLayout.NORTH);
        content.setOpaque(false);
        content.add(overview, OVERVIEW);
        content.add(students, STUDENTS);
        content.add(courses, COURSES);
        content.add(enroll, ENROLL);
        content.add(results, RESULTS);
        content.add(reports, REPORTS);
        main.add(content, BorderLayout.CENTER);
        main.add(demo.bar, BorderLayout.SOUTH);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);
        setJMenuBar(buildMenu());
        installShortcuts(root);

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { quit(); }
        });
        useManager(manager);
        showPage(OVERVIEW);
    }

    // =====================================================================
    // data
    // =====================================================================
    UniversityManager m() { return m; }

    boolean isDemoMode() { return demoMode; }

    private void useManager(UniversityManager manager) {
        m = manager;
        m.addChangeListener(this::onChanged);
        refreshAll();
    }

    private void onChanged() {
        if (m == null) return;
        refreshAll();
        if (!demoMode) save();
    }

    private void save() {
        saveDot.setColour(Ui.T_ORANGE[0]);
        saveStatus.setText("Saving…");
        files.saveInBackground(m, err -> SwingUtilities.invokeLater(() -> {
            if (err == null) {
                saveDot.setColour(Ui.GREEN);
                saveStatus.setText("Saved " + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
            } else {
                saveDot.setColour(Ui.RED);
                saveStatus.setText("Couldn't save");
                fail("Couldn't save to " + files.getFolder() + ": " + err.getMessage());
            }
        }));
    }

    void refreshAll() {
        overview.refresh();
        students.refresh();
        courses.refresh();
        enroll.refresh();
        results.refresh();
        reports.refresh();
        nav.get(STUDENTS).setCount(m.getStudents().size());
        nav.get(COURSES).setCount(m.getCourses().size());
        nav.get(ENROLL).setCount(m.getEnrollments().size());
    }

    /** Runs a user action; a broken rule (custom exception) becomes a red banner instead of a crash. */
    boolean act(Action a) {
        try {
            a.run();
            return true;
        } catch (UmsException ex) {
            fail(ex.getMessage());
        } catch (RuntimeException ex) {
            fail("Something went wrong: " + ex.getMessage());
        }
        return false;
    }

    interface Action { void run() throws UmsException; }

    void ok(String msg) { banner.show(msg, false); }
    void fail(String msg) { banner.show(msg, true); Toolkit.getDefaultToolkit().beep(); }
    String bannerText() { return banner.isVisible() ? banner.text.getText() : ""; }
    boolean bannerIsError() { return banner.error; }

    // =====================================================================
    // frame pieces
    // =====================================================================
    private JComponent buildSidebar() {
        JPanel side = new JPanel() {
            private static final long serialVersionUID = 1L;
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(0xFBFBFD));
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(Ui.LINE);
                g.fillRect(getWidth() - 1, 0, 1, getHeight());
            }
        };
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(232, 10));
        side.setBorder(new EmptyBorder(22, 14, 18, 14));

        JPanel brand = row(10);
        brand.add(new Ui.Logo(38));
        JPanel names = new JPanel(new GridLayout(2, 1));
        names.setOpaque(false);
        names.add(Ui.label("University", Font.BOLD, 15f, Ui.TEXT));
        names.add(Ui.label("Management System", Font.PLAIN, 12f, Ui.MUTED));
        brand.add(names);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        side.add(brand);
        side.add(Box.createVerticalStrut(26));

        JLabel menu = Ui.label("MENU", Font.BOLD, 11f, Ui.FAINT);
        menu.setBorder(new EmptyBorder(0, 10, 6, 0));
        menu.setAlignmentX(LEFT_ALIGNMENT);
        side.add(menu);
        for (int i = 0; i < PAGES.length; i++) {
            NavItem item = new NavItem(PAGES[i], PAGE_COLOURS[i], i + 1);
            nav.put(PAGES[i], item);
            side.add(item);
            side.add(Box.createVerticalStrut(2));
        }
        side.add(Box.createVerticalGlue());

        Ui.Card status = new Ui.Card(new BorderLayout(0, 4), Color.WHITE, Ui.LINE, 12, false);
        status.setBorder(new EmptyBorder(10, 12, 10, 12));
        JPanel line = row(6);
        line.add(saveDot);
        line.add(saveStatus);
        status.add(line, BorderLayout.NORTH);
        JLabel where = Ui.label("<html>Text files in<br>" + shortPath(files.getFolder()) + "</html>", Font.PLAIN, 11f, Ui.FAINT);
        where.setToolTipText(files.getFolder().toString());
        status.add(where, BorderLayout.CENTER);
        status.setAlignmentX(LEFT_ALIGNMENT);
        status.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        side.add(status);
        return side;
    }

    private JComponent buildTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.setBorder(new EmptyBorder(22, 28, 6, 28));
        JPanel titles = new JPanel(new GridLayout(2, 1, 0, 2));
        titles.setOpaque(false);
        titles.add(pageTitle);
        titles.add(pageSub);
        top.add(titles, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        right.setOpaque(false);
        search.setPreferredSize(new Dimension(220, 36));
        search.setToolTipText("Type a student ID and press Enter (" + mod() + "F)");
        search.addActionListener(e -> findFromSearch());
        right.add(search);
        demoBtn.setToolTipText("Plays a guided tour on sample data. Your own data is not touched.");
        demoBtn.addActionListener(e -> { if (demo.running) demo.stop(); else demo.start(); });
        right.add(demoBtn);
        top.add(right, BorderLayout.EAST);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(top, BorderLayout.NORTH);
        JPanel b = new JPanel(new BorderLayout());
        b.setOpaque(false);
        b.setBorder(new EmptyBorder(6, 28, 0, 28));
        b.add(banner, BorderLayout.CENTER);
        wrap.add(b, BorderLayout.CENTER);
        return wrap;
    }

    private JMenuBar buildMenu() {
        JMenuBar bar = new JMenuBar();
        JMenu file = new JMenu("File");
        file.add(item("Save now", KeyEvent.VK_S, e -> { if (demoMode) ok("The demo never writes to your files."); else { save(); ok("Saved to " + files.getFolder()); } }));
        file.add(item("Reload from files", 0, e -> reloadFromFiles(true)));
        file.add(item("Open data folder", 0, e -> openDataFolder()));
        file.addSeparator();
        file.add(item("Load sample data…", 0, e -> loadSampleAsked()));
        file.add(item("Clear all data…", 0, e -> clearAllAsked()));
        bar.add(file);
        JMenu go = new JMenu("Go");
        for (int i = 0; i < PAGES.length; i++) {
            final String p = PAGES[i];
            go.add(item(p, KeyEvent.VK_1 + i, e -> showPage(p)));
        }
        bar.add(go);
        JMenu help = new JMenu("Help");
        help.add(item("Play guided demo", 0, e -> demo.start()));
        help.add(item("About", 0, e -> JOptionPane.showMessageDialog(this,
                APP + "\nStudents, courses, enrollment, marks, GPA and reports.\nData is kept in plain text files in:\n" + files.getFolder(),
                "About", JOptionPane.INFORMATION_MESSAGE)));
        bar.add(help);
        return bar;
    }

    private JMenuItem item(String text, int key, java.awt.event.ActionListener l) {
        JMenuItem it = new JMenuItem(text);
        if (key != 0) it.setAccelerator(KeyStroke.getKeyStroke(key, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()));
        it.addActionListener(l);
        return it;
    }

    private void installShortcuts(JComponent root) {
        int mask = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F, mask), "find");
        root.getActionMap().put("find", new AbstractAction() {
            private static final long serialVersionUID = 1L;
            @Override public void actionPerformed(ActionEvent e) { search.requestFocusInWindow(); search.selectAll(); }
        });
    }

    void showPage(String p) {
        page = p;
        cards.show(content, p);
        for (Map.Entry<String, NavItem> e : nav.entrySet()) e.getValue().setSelected(e.getKey().equals(p));
        int i = java.util.Arrays.asList(PAGES).indexOf(p);
        pageTitle.setText(p);
        pageSub.setText(SUBTITLES[i]);
    }

    String currentPage() { return page; }

    void findFromSearch() {
        String id = search.getText();
        act(() -> {
            Student s = m.findStudent(id);
            reports.showStudent(s);
            showPage(REPORTS);
            ok("Found " + s.getName() + " (" + s.getId() + ").");
        });
    }

    private void reloadFromFiles(boolean announce) {
        if (demoMode) { ok("Stop the demo first; it runs on sample data."); return; }
        try {
            int bad = files.load(m);
            if (announce) {
                if (bad == 0) ok("Reloaded " + m.getStudents().size() + " students and " + m.getCourses().size() + " courses from the text files.");
                else fail("Reloaded, but " + bad + " line(s) in the files couldn't be read and were skipped.");
            }
        } catch (java.io.IOException ex) {
            fail("Couldn't read the files: " + ex.getMessage());
        }
    }

    private void openDataFolder() {
        try {
            java.nio.file.Files.createDirectories(files.getFolder());
            Desktop.getDesktop().open(files.getFolder().toFile());
        } catch (Exception ex) {
            ok("Your data is in " + files.getFolder());
        }
    }

    void loadSampleAsked() {
        if (demoMode) { ok("The demo already uses sample data."); return; }
        if (!m.getStudents().isEmpty() && JOptionPane.showConfirmDialog(this,
                "Replace your current data with the sample university?\nThis can't be undone.", "Load sample data",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION) return;
        SampleData.load(m);
        ok("Sample university loaded: 8 students, 7 courses.");
    }

    private void clearAllAsked() {
        if (demoMode) { ok("Stop the demo first."); return; }
        if (JOptionPane.showConfirmDialog(this, "Delete every student, course and mark?\nThis can't be undone.", "Clear all data",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION) return;
        m.clearAll();
        ok("All data cleared.");
    }

    private void quit() {
        if (demo.running) demo.stop();
        files.flush();
        dispose();
        System.exit(0);
    }

    public void startDemo() { demo.start(); }
    void stopDemo() { demo.stop(); }
    boolean demoRunning() { return demo.running; }
    void demoNext() { demo.next(); }
    void demoFinishStep() { demo.finishStep(); }
    int demoStep() { return demo.step; }
    int demoStepCount() { return demo.steps.size(); }

    // =====================================================================
    // small helpers
    // =====================================================================
    static String mod() { return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("mac") ? "⌘" : "Ctrl+"; }

    static String shortPath(Path p) {
        String s = p.toString(), home = System.getProperty("user.home");
        if (s.startsWith(home)) return "~" + s.substring(home.length());
        return s.length() <= 34 || p.getFileName() == null ? s : "…/" + p.getFileName();
    }

    static java.awt.Image appIcon() {
        java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(256, 256, java.awt.image.BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = Ui.smooth(img.getGraphics());
        Ui.paintLogo(g2, 256);
        g2.dispose();
        return img;
    }

    static JPanel row(int gap) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, gap, 0));
        p.setOpaque(false);
        return p;
    }

    static JPanel column() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    static String money(double v) { return String.format(Locale.US, "BDT %,.0f", v); }
    static String gpa(double v) { return String.format(Locale.US, "%.2f", v); }
    static String marks(double v) { return v == Math.rint(v) ? String.valueOf((long) v) : String.format(Locale.US, "%.1f", v); }

    static Color[] gradeTone(String g) {
        if (g.equals("-")) return null;
        if (g.equals("F")) return Ui.T_RED;
        if (g.startsWith("A")) return Ui.T_GREEN;
        if (g.startsWith("B")) return Ui.T_BLUE;
        return Ui.T_ORANGE;
    }

    static Color[] typeTone(String t) { return t.startsWith("PG") ? Ui.T_INDIGO : Ui.T_TEAL; }

    /** A white card with a heading. */
    static Ui.Card card(String title, String sub) {
        Ui.Card c = new Ui.Card(new BorderLayout(0, 12));
        c.setBorder(new EmptyBorder(18, 20, 18, 20));
        if (title != null) {
            JPanel h = new JPanel(new GridLayout(sub == null ? 1 : 2, 1, 0, 2));
            h.setOpaque(false);
            h.add(Ui.label(title, Font.BOLD, 17f, Ui.TEXT));
            if (sub != null) h.add(Ui.label(sub, Font.PLAIN, 13f, Ui.MUTED));
            c.add(h, BorderLayout.NORTH);
        }
        return c;
    }

    /** Label above a field. */
    static JPanel field(String label, JComponent input) {
        JPanel p = new JPanel(new BorderLayout(0, 5));
        p.setOpaque(false);
        p.add(Ui.label(label, Font.BOLD, 12f, Ui.MUTED), BorderLayout.NORTH);
        p.add(input, BorderLayout.CENTER);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        return p;
    }

    static <T> JComboBox<T> combo(boolean editable) {
        JComboBox<T> c = new JComboBox<>();
        c.setEditable(editable);
        c.setFont(Ui.font(Font.PLAIN, 14f));
        c.setPreferredSize(new Dimension(200, 36));
        c.setMaximumRowCount(14);
        return c;
    }

    static JSpinner spinner(int value, int min, int max) {
        JSpinner s = new JSpinner(new SpinnerNumberModel(value, min, max, 1));
        s.setFont(Ui.font(Font.PLAIN, 14f));
        s.setPreferredSize(new Dimension(90, 36));
        return s;
    }

    /** Read-only table model. */
    static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            private static final long serialVersionUID = 1L;
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(38);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setFont(Ui.font(Font.PLAIN, 13.5f));
        t.setForeground(Ui.TEXT);
        t.setBackground(Color.WHITE);
        t.setSelectionBackground(Ui.BLUE_TINT);
        t.setSelectionForeground(Ui.TEXT);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(false);
        t.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, sel, false, r, c);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(new Color(0xF0F0F3));
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };
        t.setDefaultRenderer(Object.class, cell);
        JTableHeader h = t.getTableHeader();
        h.setPreferredSize(new Dimension(10, 34));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean f, int r, int c) {
                super.getTableCellRendererComponent(tb, v, false, false, r, c);
                setFont(Ui.font(Font.BOLD, 12f));
                setForeground(Ui.MUTED);
                setBackground(Color.WHITE);
                setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.LINE), new EmptyBorder(0, 12, 0, 12)));
                return this;
            }
        });
        return t;
    }

    static JScrollPane scroll(JComponent c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    static void widths(JTable t, int... w) {
        for (int i = 0; i < w.length && i < t.getColumnCount(); i++) {
            if (w[i] > 0) t.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }
    }

    /** Keeps the same item selected (by its text) after the list is rebuilt. */
    static <T> void fill(JComboBox<T> box, List<T> items) {
        Object sel = box.getSelectedItem();
        String key = sel == null ? null : sel.toString();
        DefaultComboBoxModel<T> mdl = new DefaultComboBoxModel<>();
        for (T t : items) mdl.addElement(t);
        box.setModel(mdl);
        if (key != null) for (T t : items) if (t.toString().equals(key)) { box.setSelectedItem(t); return; }
        if (!items.isEmpty() && !box.isEditable()) box.setSelectedIndex(0);
    }

    static String text(JComboBox<?> box) {
        Object v = box.isEditable() ? box.getEditor().getItem() : box.getSelectedItem();
        return v == null ? "" : v.toString().trim();
    }

    static int intOf(JSpinner s) {
        try { s.commitEdit(); } catch (java.text.ParseException ignored) { /* keep last valid value */ }
        return ((Number) s.getValue()).intValue();
    }

    /** Empty-state message for an empty table area. */
    static JComponent emptyNote(String text) {
        JLabel l = Ui.label(text, Font.PLAIN, 14f, Ui.FAINT);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }

    static JPanel page() {
        JPanel p = new JPanel(new BorderLayout(18, 18));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(12, 28, 24, 28));
        return p;
    }

    /** Small "key: value" line used in summary cards. */
    static JPanel kv(String key, JLabel value) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(Ui.label(key, Font.PLAIN, 13f, Ui.MUTED), BorderLayout.WEST);
        value.setHorizontalAlignment(SwingConstants.RIGHT);
        p.add(value, BorderLayout.EAST);
        p.setAlignmentX(LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 26));
        return p;
    }

    // =====================================================================
    // sidebar item and banner
    // =====================================================================
    private class NavItem extends JComponent {
        private static final long serialVersionUID = 1L;
        private final String name;
        private final Color colour;
        private boolean selected, hover;
        private int count = -1;

        NavItem(String name, Color colour, int number) {
            this.name = name;
            this.colour = colour;
            setFont(Ui.font(Font.PLAIN, 14f));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(LEFT_ALIGNMENT);
            setToolTipText(name + " (" + mod() + number + ")");
            addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) { showPage(name); }
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setSelected(boolean s) { selected = s; repaint(); }
        void setCount(int c) { count = c; repaint(); }

        @Override public Dimension getPreferredSize() { return new Dimension(200, 38); }
        @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 38); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.smooth(g);
            int w = getWidth(), h = getHeight();
            if (selected || hover) {
                g2.setColor(selected ? new Color(0xE9E9EE) : new Color(0xF2F2F5));
                g2.fillRoundRect(0, 0, w, h, 10, 10);
            }
            g2.setColor(colour);
            g2.fillRoundRect(12, (h - 22) / 2, 22, 22, 7, 7);
            g2.setColor(Color.WHITE);
            g2.setFont(Ui.font(Font.BOLD, 12f));
            FontMetrics fm0 = g2.getFontMetrics();
            String ini = name.substring(0, 1);
            g2.drawString(ini, 12 + (22 - fm0.stringWidth(ini)) / 2, (h + fm0.getAscent() - fm0.getDescent()) / 2);
            g2.setFont(Ui.font(selected ? Font.BOLD : Font.PLAIN, 14f));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Ui.TEXT);
            g2.drawString(name, 44, (h + fm.getAscent() - fm.getDescent()) / 2);
            if (count >= 0) {
                String c = String.valueOf(count);
                g2.setFont(Ui.font(Font.PLAIN, 12f));
                FontMetrics f2 = g2.getFontMetrics();
                g2.setColor(Ui.FAINT);
                g2.drawString(c, w - 12 - f2.stringWidth(c), (h + f2.getAscent() - f2.getDescent()) / 2);
            }
            g2.dispose();
        }
    }

    /** Message strip: green for done, red for a rule that was broken. Hides itself after a while. */
    private static class Banner extends Ui.Card {
        private static final long serialVersionUID = 1L;
        final JLabel text = Ui.label("", Font.PLAIN, 14f, Ui.TEXT);
        private final JLabel icon = Ui.label("", Font.BOLD, 15f, Ui.TEXT);
        boolean error;
        private final Timer hide = new Timer(7000, e -> setVisible(false));

        Banner() {
            super(new BorderLayout(10, 0), Ui.GREEN_TINT, null, 12, false);
            setBorder(new EmptyBorder(9, 14, 9, 14));
            add(icon, BorderLayout.WEST);
            add(text, BorderLayout.CENTER);
            JLabel close = Ui.label("✕", Font.PLAIN, 13f, Ui.MUTED);
            close.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            close.addMouseListener(new MouseAdapter() { @Override public void mousePressed(MouseEvent e) { setVisible(false); } });
            add(close, BorderLayout.EAST);
            hide.setRepeats(false);
            setVisible(false);
        }

        void show(String msg, boolean isError) {
            error = isError;
            setColors(isError ? Ui.T_RED[1] : Ui.GREEN_TINT, null);
            icon.setText(isError ? "!" : "✓");
            icon.setForeground(isError ? Ui.RED_TEXT : Ui.GREEN_TEXT);
            text.setText(msg);
            text.setForeground(isError ? Ui.RED_TEXT : Ui.GREEN_TEXT);
            setVisible(true);
            hide.restart();
        }
    }

    /** Number tile on the Overview page. */
    private static class Stat extends Ui.Card {
        private static final long serialVersionUID = 1L;
        final JLabel value = Ui.label("0", Font.BOLD, 30f, Ui.TEXT);
        final JLabel note = Ui.label(" ", Font.PLAIN, 12f, Ui.FAINT);

        Stat(String title, Color colour) {
            super(new BorderLayout(0, 4));
            setBorder(new EmptyBorder(16, 18, 16, 18));
            JPanel top = row(8);
            top.add(new Ui.Dot(colour));
            top.add(Ui.label(title, Font.BOLD, 13f, Ui.MUTED));
            add(top, BorderLayout.NORTH);
            add(value, BorderLayout.CENTER);
            add(note, BorderLayout.SOUTH);
        }
    }

    // =====================================================================
    // 1. Overview
    // =====================================================================
    final class OverviewPage extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Stat sStudents = new Stat("Students", Ui.T_INDIGO[0]);
        private final Stat sCourses = new Stat("Courses", Ui.T_TEAL[0]);
        private final Stat sEnroll = new Stat("Enrollments", Ui.T_ORANGE[0]);
        private final Stat sGpa = new Stat("Average GPA", Ui.T_GREEN[0]);
        private final JPanel seats = column();
        private final JPanel programs = column();
        private final JPanel body = new JPanel(new GridLayout(1, 2, 18, 0));
        private final JPanel empty;
        private final CardLayout swap = new CardLayout();
        private final JPanel lower = new JPanel(swap);
        final Ui.Btn sampleBtn = new Ui.Btn("Load sample university", Ui.Btn.Kind.FILLED);
        final Ui.Btn tourBtn = new Ui.Btn("▶  Play the guided demo", Ui.Btn.Kind.GRAY);
        final Ui.Btn firstStudentBtn = new Ui.Btn("Register the first student", Ui.Btn.Kind.GRAY);

        OverviewPage() {
            super(new BorderLayout());
            setOpaque(false);
            JPanel p = page();
            JPanel tiles = new JPanel(new GridLayout(1, 4, 18, 0));
            tiles.setOpaque(false);
            tiles.add(sStudents);
            tiles.add(sCourses);
            tiles.add(sEnroll);
            tiles.add(sGpa);
            p.add(tiles, BorderLayout.NORTH);

            body.setOpaque(false);
            Ui.Card c1 = card("Seats taken", "Courses that are filling up are shown in orange; full ones in red");
            c1.add(scroll(seats), BorderLayout.CENTER);
            seats.setOpaque(true);
            seats.setBackground(Color.WHITE);
            Ui.Card c2 = card("Students by program", "Undergraduate and postgraduate together");
            programs.setOpaque(true);
            programs.setBackground(Color.WHITE);
            c2.add(scroll(programs), BorderLayout.CENTER);
            body.add(c1);
            body.add(c2);

            Ui.Card welcome = card("Welcome", "There's no data yet. Start one of these ways:");
            JPanel acts = column();
            for (Ui.Btn b : new Ui.Btn[] {sampleBtn, tourBtn, firstStudentBtn}) {
                JPanel r = row(0);
                r.add(b);
                r.setAlignmentX(LEFT_ALIGNMENT);
                acts.add(r);
                acts.add(Box.createVerticalStrut(10));
            }
            acts.add(Ui.label("<html>Everything you add is saved automatically as plain text files in "
                    + shortPath(files.getFolder()) + ".</html>", Font.PLAIN, 13f, Ui.MUTED));
            welcome.add(acts, BorderLayout.CENTER);
            JPanel ew = new JPanel(new BorderLayout());
            ew.setOpaque(false);
            ew.add(welcome, BorderLayout.NORTH);
            empty = ew;
            sampleBtn.addActionListener(e -> loadSampleAsked());
            tourBtn.addActionListener(e -> demo.start());
            firstStudentBtn.addActionListener(e -> { showPage(STUDENTS); students.name.requestFocusInWindow(); });

            lower.setOpaque(false);
            lower.add(body, "data");
            lower.add(empty, "empty");
            p.add(lower, BorderLayout.CENTER);
            add(p, BorderLayout.CENTER);
        }

        void refresh() {
            List<Student> all = m.getStudents();
            int pg = 0;
            for (Student s : all) if (s instanceof PostgraduateStudent) pg++;
            sStudents.value.setText(String.valueOf(all.size()));
            sStudents.note.setText((all.size() - pg) + " undergraduate · " + pg + " postgraduate");
            sCourses.value.setText(String.valueOf(m.getCourses().size()));
            sCourses.note.setText(m.getDepartments().size() + " departments");
            sEnroll.value.setText(String.valueOf(m.getEnrollments().size()));
            int marked = 0;
            for (Enrollment e : m.getEnrollments()) if (e.hasMarks()) marked++;
            sEnroll.note.setText(marked + " with marks · " + (m.getEnrollments().size() - marked) + " waiting");
            sGpa.value.setText(gpa(m.getAverageGPA()));
            sGpa.note.setText("Fees this semester " + money(m.getTotalFees()));

            seats.removeAll();
            seats.setBorder(new EmptyBorder(4, 2, 4, 6));
            for (Course c : m.getCourses()) {
                double ratio = c.getCapacity() == 0 ? 0 : (double) c.getEnrolledCount() / c.getCapacity();
                Color col = c.isFull() ? Ui.T_RED[0] : ratio >= 0.75 ? Ui.T_ORANGE[0] : Ui.T_TEAL[0];
                SeatBar b = new SeatBar(c.getCode(), c.getEnrolledCount(), c.getCapacity(), col);
                b.setToolTipText(c.getTitle() + ": " + c.getEnrolledCount() + " of " + c.getCapacity() + " seats taken");
                seats.add(b);
                seats.add(Box.createVerticalStrut(6));
            }
            programs.removeAll();
            programs.setBorder(new EmptyBorder(4, 2, 4, 6));
            List<String> progs = m.getPrograms();
            int max = 1;
            for (String pr : progs) max = Math.max(max, m.getStudentsByProgram(pr).size());
            Color[] palette = {Ui.T_INDIGO[0], Ui.T_BLUE[0], Ui.T_TEAL[0], Ui.T_GREEN[0], Ui.T_ORANGE[0], new Color(0xAF52DE)};
            int i = 0;
            for (String pr : progs) {
                ProgBar b = new ProgBar(pr, m.getStudentsByProgram(pr).size(), max, palette[i++ % palette.length]);
                programs.add(b);
                programs.add(Box.createVerticalStrut(8));
            }
            seats.revalidate(); seats.repaint();
            programs.revalidate(); programs.repaint();
            swap.show(lower, all.isEmpty() && m.getCourses().isEmpty() && !demoMode ? "empty" : "data");
        }
    }

    /** Course code, a bar showing seats taken, and "12/40". */
    private static class SeatBar extends JComponent {
        private static final long serialVersionUID = 1L;
        private final String code;
        private final int used, cap;
        private final Color colour;

        SeatBar(String code, int used, int cap, Color colour) {
            this.code = code; this.used = used; this.cap = cap; this.colour = colour;
        }

        @Override public Dimension getPreferredSize() { return new Dimension(300, 28); }
        @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 28); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.smooth(g);
            g2.setFont(Ui.font(Font.BOLD, 13f));
            FontMetrics fm = g2.getFontMetrics();
            int base = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
            g2.setColor(Ui.TEXT);
            g2.drawString(code, 0, base);
            String right = used >= cap ? "Full" : used + " / " + cap;
            g2.setFont(Ui.font(Font.PLAIN, 13f));
            int rw = g2.getFontMetrics().stringWidth("000 / 000");
            int x0 = 86, x1 = getWidth() - rw - 10, bw = Math.max(0, x1 - x0);
            g2.setColor(Ui.FILL);
            g2.fillRoundRect(x0, getHeight() / 2 - 4, bw, 8, 8, 8);
            if (used > 0 && cap > 0) {
                g2.setColor(colour);
                g2.fillRoundRect(x0, getHeight() / 2 - 4, Math.max(8, (int) (bw * Math.min(1.0, (double) used / cap))), 8, 8, 8);
            }
            g2.setColor(used >= cap ? Ui.RED_TEXT : Ui.MUTED);
            if (used >= cap) g2.setFont(Ui.font(Font.BOLD, 13f));
            g2.drawString(right, getWidth() - g2.getFontMetrics().stringWidth(right), base);
            g2.dispose();
        }
    }

    private static class ProgBar extends JComponent {
        private static final long serialVersionUID = 1L;
        private final String name;
        private final int value, max;
        private final Color colour;

        ProgBar(String name, int value, int max, Color colour) {
            this.name = name; this.value = value; this.max = max; this.colour = colour;
        }

        @Override public Dimension getPreferredSize() { return new Dimension(300, 44); }
        @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 44); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.smooth(g);
            g2.setFont(Ui.font(Font.PLAIN, 13.5f));
            g2.setColor(Ui.TEXT);
            g2.drawString(name, 0, 16);
            String v = value + (value == 1 ? " student" : " students");
            g2.setColor(Ui.MUTED);
            g2.setFont(Ui.font(Font.PLAIN, 12.5f));
            g2.drawString(v, getWidth() - g2.getFontMetrics().stringWidth(v), 16);
            int bw = getWidth();
            g2.setColor(Ui.FILL);
            g2.fillRoundRect(0, 26, bw, 10, 10, 10);
            g2.setColor(colour);
            g2.fillRoundRect(0, 26, Math.max(10, bw * value / Math.max(1, max)), 10, 10, 10);
            g2.dispose();
        }
    }

    // =====================================================================
    // 2. Students
    // =====================================================================
    final class StudentsPage extends JPanel {
        private static final long serialVersionUID = 1L;
        final Ui.Segmented type = new Ui.Segmented(new String[] {"Undergraduate", "Postgraduate"}, 0, i -> typeChanged());
        final Ui.TextBox id = new Ui.TextBox("e.g. S009");
        final Ui.TextBox name = new Ui.TextBox("e.g. Farhan Ahmed");
        final Ui.TextBox email = new Ui.TextBox("name@uni.edu.bd");
        final JComboBox<String> program = combo(true);
        final Ui.TextBox thesis = new Ui.TextBox("Postgraduates only");
        private final JPanel thesisRow;
        private final JLabel rule = Ui.label("", Font.PLAIN, 12.5f, Ui.MUTED);
        private final JLabel formTitle = Ui.label("Register a student", Font.BOLD, 17f, Ui.TEXT);
        final Ui.Btn register = new Ui.Btn("Register", Ui.Btn.Kind.FILLED);
        final Ui.Btn update = new Ui.Btn("Save changes", Ui.Btn.Kind.FILLED);
        final Ui.Btn clear = new Ui.Btn("New", Ui.Btn.Kind.GRAY);
        final Ui.Btn remove = new Ui.Btn("Remove", Ui.Btn.Kind.GRAY);

        final JComboBox<String> filter = combo(false);
        final Ui.TextBox find = new Ui.TextBox("Search name, ID, email or program");
        final DefaultTableModel rows = model("ID", "Name", "Type", "Program", "Credits", "GPA");
        final JTable table = table(rows);
        private final JLabel count = Ui.label("", Font.PLAIN, 13f, Ui.FAINT);
        private String editing;            // ID being edited, or null when registering
        private boolean filling;

        StudentsPage() {
            super(new BorderLayout());
            setOpaque(false);
            JPanel p = page();

            Ui.Card form = new Ui.Card(new BorderLayout(0, 14));
            form.setBorder(new EmptyBorder(18, 20, 18, 20));
            form.setPreferredSize(new Dimension(360, 10));
            form.add(formTitle, BorderLayout.NORTH);
            JPanel f = column();
            JPanel typeRow = row(0);
            typeRow.add(type);
            typeRow.setAlignmentX(LEFT_ALIGNMENT);
            typeRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            f.add(typeRow);
            f.add(Box.createVerticalStrut(8));
            rule.setAlignmentX(LEFT_ALIGNMENT);
            f.add(rule);
            f.add(Box.createVerticalStrut(14));
            f.add(field("Student ID", id));
            f.add(Box.createVerticalStrut(10));
            f.add(field("Full name", name));
            f.add(Box.createVerticalStrut(10));
            f.add(field("Email", email));
            f.add(Box.createVerticalStrut(10));
            f.add(field("Program", program));
            f.add(Box.createVerticalStrut(10));
            thesisRow = field("Thesis title", thesis);
            f.add(thesisRow);
            f.add(Box.createVerticalStrut(18));
            JPanel btns = row(8);
            btns.add(register);
            btns.add(update);
            btns.add(clear);
            btns.add(remove);
            btns.setAlignmentX(LEFT_ALIGNMENT);
            f.add(btns);
            form.add(f, BorderLayout.CENTER);
            p.add(form, BorderLayout.WEST);

            Ui.Card list = new Ui.Card(new BorderLayout(0, 12));
            list.setBorder(new EmptyBorder(18, 20, 14, 20));
            JPanel tools = new JPanel(new BorderLayout(10, 0));
            tools.setOpaque(false);
            filter.setPreferredSize(new Dimension(230, 36));
            filter.setToolTipText("View students by program");
            tools.add(filter, BorderLayout.WEST);
            tools.add(find, BorderLayout.CENTER);
            list.add(tools, BorderLayout.NORTH);
            table.getColumnModel().getColumn(2).setCellRenderer(new Ui.PillCell(UmsApp::typeTone));
            widths(table, 70, 190, 70, 210, 70, 60);
            list.add(scroll(table), BorderLayout.CENTER);
            list.add(count, BorderLayout.SOUTH);
            p.add(list, BorderLayout.CENTER);
            add(p, BorderLayout.CENTER);

            register.addActionListener(e -> doRegister());
            update.addActionListener(e -> doUpdate());
            clear.addActionListener(e -> clearForm());
            remove.addActionListener(e -> doRemove());
            name.addActionListener(e -> (editing == null ? register : update).doClick());
            email.addActionListener(e -> (editing == null ? register : update).doClick());
            filter.addActionListener(e -> { if (!filling) refreshTable(); });
            find.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
                @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
                @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { refreshTable(); }
            });
            table.getSelectionModel().addListSelectionListener(e -> {
                if (e.getValueIsAdjusting() || filling) return;
                int r = table.getSelectedRow();
                if (r >= 0) edit((String) rows.getValueAt(r, 0));
            });
            clearForm();
        }

        private void typeChanged() {
            boolean pg = type.getSelected() == 1;
            thesis.setEnabled(pg);
            thesisRow.setVisible(pg);
            rule.setText(pg ? "<html>BDT 8,000 per credit + 10,000 thesis fee<br>Pass mark 50 · up to 12 credits</html>"
                            : "<html>BDT 5,000 per credit<br>Pass mark 40 · up to 18 credits</html>");
        }

        void selectType(int i) { type.select(i); typeChanged(); }

        void doRegister() {
            act(() -> {
                Student s = m.registerStudent(type.getSelected() == 1 ? "PG" : "UG", id.getText(), name.getText(),
                        email.getText(), text(program), thesis.getText());
                ok(s.getName() + " registered as " + s.getRole().toLowerCase(Locale.ROOT) + " " + s.getId() + ".");
                clearForm();
            });
        }

        void doUpdate() {
            if (editing == null) return;
            act(() -> {
                m.updateStudent(editing, name.getText(), email.getText(), text(program), thesis.getText());
                ok("Changes to " + editing + " saved.");
            });
        }

        void doRemove() {
            if (editing == null) { fail("Pick a student in the list first."); return; }
            Student s;
            try { s = m.findStudent(editing); } catch (UmsException ex) { fail(ex.getMessage()); return; }
            if (!demoMode && JOptionPane.showConfirmDialog(UmsApp.this, "Remove " + s.getName() + " (" + s.getId() + ") and their "
                    + s.getEnrollments().size() + " enrollment(s)?", "Remove student", JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION) return;
            String who = s.getName();
            act(() -> { m.removeStudent(editing); ok(who + " removed."); clearForm(); });
        }

        void edit(String sid) {
            Student s;
            try { s = m.findStudent(sid); } catch (UmsException ex) { return; }
            editing = s.getId();
            formTitle.setText("Edit " + s.getId());
            selectType(s instanceof PostgraduateStudent ? 1 : 0);
            type.setEnabled(false);
            id.setText(s.getId());
            id.setEnabled(false);
            name.setText(s.getName());
            email.setText(s.getEmail());
            program.getEditor().setItem(s.getProgram());
            thesis.setText(s instanceof PostgraduateStudent ? ((PostgraduateStudent) s).getThesisTitle() : "");
            register.setVisible(false);
            update.setVisible(true);
            remove.setVisible(true);
        }

        void clearForm() {
            editing = null;
            formTitle.setText("Register a student");
            type.setEnabled(true);
            id.setEnabled(true);
            id.setText(m == null ? "S001" : m.suggestStudentId());
            name.setText("");
            email.setText("");
            thesis.setText("");
            register.setVisible(true);
            update.setVisible(false);
            remove.setVisible(false);
            typeChanged();
            filling = true;
            table.clearSelection();
            filling = false;
        }

        void refresh() {
            filling = true;
            List<String> progs = m.getPrograms();
            List<String> withAll = new ArrayList<>();
            withAll.add("All programs");
            withAll.addAll(progs);
            fill(filter, withAll);
            String typed = text(program);
            List<String> known = new ArrayList<>(progs);
            for (String d : new String[] {"BSc Computer Science", "BSc Software Engineering", "BBA", "MSc Computer Science", "MBA"})
                if (!known.contains(d)) known.add(d);
            fill(program, known);
            program.getEditor().setItem(typed);
            filling = false;
            if (editing != null && !m.hasStudent(editing)) clearForm();
            if (editing == null) id.setText(m.suggestStudentId());
            refreshTable();
        }

        void refreshTable() {
            filling = true;
            String prog = filter.getSelectedIndex() <= 0 ? "" : (String) filter.getSelectedItem();
            List<Student> shown = new ArrayList<>();
            for (Student s : m.searchStudents(find.getText()))
                if (prog.isEmpty() || s.getProgram().equalsIgnoreCase(prog)) shown.add(s);
            rows.setRowCount(0);
            int sel = -1;
            for (Student s : shown) {
                rows.addRow(new Object[] {s.getId(), s.getName(), s.getTypeCode(), s.getProgram(),
                        s.getEnrolledCredits() + " / " + s.getCreditLimit(), s.getGradedCount() == 0 ? "–" : gpa(s.calculateGPA())});
                if (s.getId().equals(editing)) sel = rows.getRowCount() - 1;
            }
            if (sel >= 0) table.setRowSelectionInterval(sel, sel);
            count.setText(shown.size() + " of " + m.getStudents().size() + " students" + (prog.isEmpty() ? "" : " in " + prog));
            filling = false;
        }

        int rowOf(String sid) {
            for (int r = 0; r < rows.getRowCount(); r++) if (sid.equals(rows.getValueAt(r, 0))) return r;
            return -1;
        }
    }

    // =====================================================================
    // 3. Courses
    // =====================================================================
    final class CoursesPage extends JPanel {
        private static final long serialVersionUID = 1L;
        final Ui.TextBox code = new Ui.TextBox("e.g. CSC3301");
        final Ui.TextBox title = new Ui.TextBox("e.g. Software Engineering");
        final JSpinner credits = spinner(3, 1, 6);
        final JSpinner capacity = spinner(30, 1, 500);
        final JComboBox<String> dept = combo(true);
        private final JLabel formTitle = Ui.label("Create a course", Font.BOLD, 17f, Ui.TEXT);
        final Ui.Btn add = new Ui.Btn("Create course", Ui.Btn.Kind.FILLED);
        final Ui.Btn update = new Ui.Btn("Save changes", Ui.Btn.Kind.FILLED);
        final Ui.Btn clear = new Ui.Btn("New", Ui.Btn.Kind.GRAY);
        final Ui.Btn remove = new Ui.Btn("Remove", Ui.Btn.Kind.GRAY);
        final DefaultTableModel rows = model("Code", "Title", "Department", "Cr.", "Seats", "Avg");
        final JTable table = table(rows);
        private final JLabel count = Ui.label("", Font.PLAIN, 13f, Ui.FAINT);
        private String editing;
        private boolean filling;

        CoursesPage() {
            super(new BorderLayout());
            setOpaque(false);
            JPanel p = page();
            Ui.Card form = new Ui.Card(new BorderLayout(0, 14));
            form.setBorder(new EmptyBorder(18, 20, 18, 20));
            form.setPreferredSize(new Dimension(360, 10));
            form.add(formTitle, BorderLayout.NORTH);
            JPanel f = column();
            f.add(field("Course code", code));
            f.add(Box.createVerticalStrut(10));
            f.add(field("Title", title));
            f.add(Box.createVerticalStrut(10));
            JPanel nums = new JPanel(new GridLayout(1, 2, 12, 0));
            nums.setOpaque(false);
            nums.add(field("Credit hours", credits));
            nums.add(field("Seats (capacity)", capacity));
            nums.setAlignmentX(LEFT_ALIGNMENT);
            nums.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
            f.add(nums);
            f.add(Box.createVerticalStrut(10));
            f.add(field("Department", dept));
            f.add(Box.createVerticalStrut(10));
            JLabel hint = Ui.label("<html>A course can't take more students than its seats. Departments are created as you type a new one.</html>",
                    Font.PLAIN, 12.5f, Ui.MUTED);
            hint.setAlignmentX(LEFT_ALIGNMENT);
            f.add(hint);
            f.add(Box.createVerticalStrut(18));
            JPanel btns = row(8);
            btns.add(add);
            btns.add(update);
            btns.add(clear);
            btns.add(remove);
            btns.setAlignmentX(LEFT_ALIGNMENT);
            f.add(btns);
            form.add(f, BorderLayout.CENTER);
            p.add(form, BorderLayout.WEST);

            Ui.Card list = card("All courses", "Click a course to edit it");
            table.getColumnModel().getColumn(4).setCellRenderer(new SeatCell());
            widths(table, 90, 240, 150, 40, 110, 50);
            list.add(scroll(table), BorderLayout.CENTER);
            list.add(count, BorderLayout.SOUTH);
            p.add(list, BorderLayout.CENTER);
            add(p, BorderLayout.CENTER);

            add.addActionListener(e -> doAdd());
            update.addActionListener(e -> doUpdate());
            clear.addActionListener(e -> clearForm());
            remove.addActionListener(e -> doRemove());
            table.getSelectionModel().addListSelectionListener(e -> {
                if (e.getValueIsAdjusting() || filling) return;
                int r = table.getSelectedRow();
                if (r >= 0) edit((String) rows.getValueAt(r, 0));
            });
            clearForm();
        }

        void doAdd() {
            act(() -> {
                Course c = m.addCourse(code.getText(), title.getText(), intOf(credits), intOf(capacity), text(dept));
                ok(c.getCode() + " " + c.getTitle() + " created with " + c.getCapacity() + " seats.");
                clearForm();
            });
        }

        void doUpdate() {
            if (editing == null) return;
            act(() -> {
                m.updateCourse(editing, title.getText(), intOf(credits), intOf(capacity), text(dept));
                ok("Changes to " + editing + " saved.");
            });
        }

        void doRemove() {
            if (editing == null) return;
            if (!demoMode && JOptionPane.showConfirmDialog(UmsApp.this, "Remove course " + editing + "?", "Remove course",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.OK_OPTION) return;
            String c = editing;
            act(() -> { m.removeCourse(c); ok(c + " removed."); clearForm(); });
        }

        void edit(String cc) {
            Course c;
            try { c = m.findCourse(cc); } catch (UmsException ex) { return; }
            editing = c.getCode();
            formTitle.setText("Edit " + c.getCode());
            code.setText(c.getCode());
            code.setEnabled(false);
            title.setText(c.getTitle());
            credits.setValue(c.getCreditHours());
            capacity.setValue(c.getCapacity());
            dept.getEditor().setItem(c.getDepartment());
            add.setVisible(false);
            update.setVisible(true);
            remove.setVisible(true);
        }

        void clearForm() {
            editing = null;
            formTitle.setText("Create a course");
            code.setEnabled(true);
            code.setText("");
            title.setText("");
            credits.setValue(3);
            capacity.setValue(30);
            add.setVisible(true);
            update.setVisible(false);
            remove.setVisible(false);
            filling = true;
            table.clearSelection();
            filling = false;
        }

        void refresh() {
            filling = true;
            String typed = text(dept);
            List<String> names = new ArrayList<>();
            for (Department d : m.getDepartments()) names.add(d.getName());
            for (String d : new String[] {"Computer Science", "Mathematics", "Business", "Languages"}) if (!names.contains(d)) names.add(d);
            fill(dept, names);
            dept.getEditor().setItem(typed.isEmpty() ? "Computer Science" : typed);
            if (editing != null) {
                try { m.findCourse(editing); } catch (UmsException ex) { editing = null; }
            }
            rows.setRowCount(0);
            int sel = -1;
            for (Course c : m.getCourses()) {
                double avg = c.getAverageMarks();
                rows.addRow(new Object[] {c.getCode(), c.getTitle(), c.getDepartment(), c.getCreditHours(),
                        c.getEnrolledCount() + "/" + c.getCapacity(), avg < 0 ? "–" : marks(avg)});
                if (c.getCode().equals(editing)) sel = rows.getRowCount() - 1;
            }
            if (sel >= 0) table.setRowSelectionInterval(sel, sel);
            count.setText(m.getCourses().size() + " courses in " + m.getDepartments().size() + " departments");
            filling = false;
            if (editing == null) clearForm();
        }
    }

    /** "12/40" shown as a tag: green with seats free, orange when 75% full, red "Full". */
    private static class SeatCell extends Ui.PillCell {
        private static final long serialVersionUID = 1L;

        SeatCell() {
            super(v -> {
                String[] p = v.split("/");
                int used = Integer.parseInt(p[0]), cap = Integer.parseInt(p[1]);
                return used >= cap ? Ui.T_RED : used >= cap * 0.75 ? Ui.T_ORANGE : Ui.T_GREEN;
            });
        }

        @Override
        protected String display(String v) {
            String[] p = v.split("/");
            return p.length == 2 && Integer.parseInt(p[0]) >= Integer.parseInt(p[1]) ? "Full " + v : v;
        }
    }

    // =====================================================================
    // 4. Enrollment
    // =====================================================================
    final class EnrollPage extends JPanel {
        private static final long serialVersionUID = 1L;
        final JComboBox<Student> student = combo(false);
        final JComboBox<Course> course = combo(false);
        final Ui.Btn enrollBtn = new Ui.Btn("Enroll", Ui.Btn.Kind.FILLED);
        final Ui.Btn dropBtn = new Ui.Btn("Drop selected course", Ui.Btn.Kind.GRAY);
        final DefaultTableModel rows = model("Code", "Course", "Credits", "Marks", "Grade");
        final JTable table = table(rows);
        private final JLabel who = Ui.label("", Font.BOLD, 20f, Ui.TEXT);
        private final Ui.Pill type = new Ui.Pill("UG", Ui.T_TEAL[1], Ui.T_TEAL[2], Ui.T_TEAL[0]);
        private final JLabel program = Ui.label("", Font.PLAIN, 13f, Ui.MUTED);
        private final CreditBar creditBar = new CreditBar();
        private final JLabel fee = Ui.label("", Font.BOLD, 22f, Ui.TEXT);
        private final JLabel feeRule = Ui.label("", Font.PLAIN, 12.5f, Ui.MUTED);
        private final JLabel seatInfo = Ui.label(" ", Font.PLAIN, 12.5f, Ui.MUTED);
        private boolean filling;

        EnrollPage() {
            super(new BorderLayout());
            setOpaque(false);
            JPanel p = page();

            Ui.Card pick = new Ui.Card(new GridBagLayout());
            pick.setBorder(new EmptyBorder(18, 20, 18, 20));
            GridBagConstraints g = new GridBagConstraints();
            g.fill = GridBagConstraints.HORIZONTAL;
            g.insets = new Insets(0, 0, 0, 14);
            g.gridy = 0;
            g.weightx = 1;
            g.gridx = 0;
            pick.add(field("Student", student), g);
            g.gridx = 1;
            pick.add(field("Course", course), g);
            g.weightx = 0;
            g.gridx = 2;
            g.insets = new Insets(20, 0, 0, 0);
            pick.add(enrollBtn, g);
            g.gridy = 1;
            g.gridx = 1;
            g.gridwidth = 2;
            g.insets = new Insets(6, 0, 0, 0);
            pick.add(seatInfo, g);
            student.setRenderer(new Renderer());
            course.setRenderer(new Renderer());
            p.add(pick, BorderLayout.NORTH);

            JPanel lower = new JPanel(new BorderLayout(18, 0));
            lower.setOpaque(false);
            Ui.Card summary = new Ui.Card(new BorderLayout());
            summary.setBorder(new EmptyBorder(18, 20, 18, 20));
            summary.setPreferredSize(new Dimension(330, 10));
            JPanel s = column();
            who.setAlignmentX(LEFT_ALIGNMENT);
            s.add(who);
            s.add(Box.createVerticalStrut(6));
            JPanel tr = row(8);
            tr.add(type);
            tr.add(program);
            tr.setAlignmentX(LEFT_ALIGNMENT);
            s.add(tr);
            s.add(Box.createVerticalStrut(22));
            s.add(Ui.label("Credit hours this semester", Font.BOLD, 12f, Ui.MUTED));
            s.add(Box.createVerticalStrut(8));
            creditBar.setAlignmentX(LEFT_ALIGNMENT);
            s.add(creditBar);
            s.add(Box.createVerticalStrut(22));
            s.add(Ui.label("Semester fee", Font.BOLD, 12f, Ui.MUTED));
            s.add(Box.createVerticalStrut(4));
            fee.setAlignmentX(LEFT_ALIGNMENT);
            s.add(fee);
            feeRule.setAlignmentX(LEFT_ALIGNMENT);
            s.add(feeRule);
            s.add(Box.createVerticalStrut(18));
            JLabel why = Ui.label("<html>The fee comes from <b>calculateFee()</b>. Undergraduates and postgraduates each "
                    + "override it, so the same call gives a different result.</html>", Font.PLAIN, 12.5f, Ui.FAINT);
            why.setAlignmentX(LEFT_ALIGNMENT);
            s.add(why);
            summary.add(s, BorderLayout.NORTH);
            lower.add(summary, BorderLayout.WEST);

            Ui.Card list = card("Enrolled courses", null);
            table.getColumnModel().getColumn(4).setCellRenderer(new Ui.PillCell(UmsApp::gradeTone));
            widths(table, 90, 260, 60, 60, 70);
            list.add(scroll(table), BorderLayout.CENTER);
            JPanel br = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            br.setOpaque(false);
            br.add(dropBtn);
            list.add(br, BorderLayout.SOUTH);
            lower.add(list, BorderLayout.CENTER);
            p.add(lower, BorderLayout.CENTER);
            add(p, BorderLayout.CENTER);

            student.addActionListener(e -> { if (!filling) showStudent(); });
            course.addActionListener(e -> { if (!filling) showSeats(); });
            enrollBtn.addActionListener(e -> doEnroll());
            dropBtn.addActionListener(e -> doDrop());
        }

        void doEnroll() {
            Student s = (Student) student.getSelectedItem();
            Course c = (Course) course.getSelectedItem();
            if (s == null || c == null) { fail("Add a student and a course first."); return; }
            act(() -> {
                m.enroll(s.getId(), c.getCode());
                ok(s.getName() + " enrolled in " + c.getCode() + ". New fee: " + money(s.calculateFee()) + ".");
            });
        }

        void doDrop() {
            Student s = (Student) student.getSelectedItem();
            int r = table.getSelectedRow();
            if (s == null || r < 0) { fail("Select one of the enrolled courses first."); return; }
            String cc = (String) rows.getValueAt(r, 0);
            act(() -> { m.drop(s.getId(), cc); ok(s.getName() + " dropped " + cc + "."); });
        }

        void select(String sid, String cc) {
            if (sid != null) for (int i = 0; i < student.getItemCount(); i++) if (student.getItemAt(i).getId().equals(sid)) student.setSelectedIndex(i);
            if (cc != null) for (int i = 0; i < course.getItemCount(); i++) if (course.getItemAt(i).getCode().equals(cc)) course.setSelectedIndex(i);
        }

        void refresh() {
            filling = true;
            fill(student, m.getStudents());
            fill(course, m.getCourses());
            filling = false;
            showStudent();
            showSeats();
        }

        private void showSeats() {
            Course c = (Course) course.getSelectedItem();
            seatInfo.setText(c == null ? " " : c.isFull() ? "Full: all " + c.getCapacity() + " seats are taken"
                    : c.getSeatsLeft() + " of " + c.getCapacity() + " seats left · " + c.getCreditHours() + " credit hours · " + c.getDepartment());
            seatInfo.setForeground(c != null && c.isFull() ? Ui.RED_TEXT : Ui.MUTED);
        }

        private void showStudent() {
            Student s = (Student) student.getSelectedItem();
            rows.setRowCount(0);
            if (s == null) {
                who.setText("No students yet");
                program.setText("Register a student first");
                type.setVisible(false);
                creditBar.set(0, 18);
                fee.setText("–");
                feeRule.setText(" ");
                return;
            }
            type.setVisible(true);
            who.setText(s.getName());
            Color[] t = typeTone(s.getTypeCode());
            type.set(s.getRole(), t[1], t[2], t[0]);
            program.setText(s.getProgram());
            creditBar.set(s.getEnrolledCredits(), s.getCreditLimit());
            fee.setText(money(s.calculateFee()));
            feeRule.setText(s.feeRule());
            for (Enrollment e : s.getEnrollments()) {
                rows.addRow(new Object[] {e.getCourse().getCode(), e.getCourse().getTitle(), e.getCourse().getCreditHours(),
                        e.hasMarks() ? marks(e.getMarks()) : "–", e.getGrade()});
            }
        }
    }

    private static class Renderer extends DefaultListCellRenderer {
        private static final long serialVersionUID = 1L;
        @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean f) {
            super.getListCellRendererComponent(l, v, i, sel, f);
            if (v instanceof Student) {
                Student s = (Student) v;
                setText(s.getId() + "   " + s.getName() + "   (" + s.getTypeCode() + ")");
            } else if (v instanceof Course) {
                Course c = (Course) v;
                setText(c.getCode() + "   " + c.getTitle() + (c.isFull() ? "   · full" : "   · " + c.getSeatsLeft() + " left"));
            }
            setFont(Ui.font(Font.PLAIN, 14f));
            setBorder(new EmptyBorder(4, 8, 4, 8));
            return this;
        }
    }

    /** "12 of 18" with a bar that turns orange near the limit. */
    private static class CreditBar extends JComponent {
        private static final long serialVersionUID = 1L;
        private int used, limit = 18;

        void set(int used, int limit) { this.used = used; this.limit = limit; repaint(); }

        @Override public Dimension getPreferredSize() { return new Dimension(280, 40); }
        @Override public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE, 40); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Ui.smooth(g);
            g2.setFont(Ui.font(Font.BOLD, 15f));
            g2.setColor(Ui.TEXT);
            g2.drawString(used + " of " + limit, 0, 15);
            int w = getWidth();
            g2.setColor(Ui.FILL);
            g2.fillRoundRect(0, 26, w, 10, 10, 10);
            double r = limit == 0 ? 0 : Math.min(1, (double) used / limit);
            g2.setColor(r >= 1 ? Ui.T_RED[0] : r >= 0.8 ? Ui.T_ORANGE[0] : Ui.T_BLUE[0]);
            if (used > 0) g2.fillRoundRect(0, 26, Math.max(10, (int) (w * r)), 10, 10, 10);
            g2.dispose();
        }
    }

    // =====================================================================
    // 5. Results
    // =====================================================================
    final class ResultsPage extends JPanel {
        private static final long serialVersionUID = 1L;
        final JComboBox<Course> course = combo(false);
        final DefaultTableModel rows = model("ID", "Student", "Type", "Pass mark", "Marks", "Grade", "Result");
        final JTable table = table(rows);
        final Ui.TextBox marksBox = new Ui.TextBox("0 to 100");
        final Ui.Btn saveMarks = new Ui.Btn("Save marks", Ui.Btn.Kind.FILLED);
        final Ui.Btn clearMarks = new Ui.Btn("Clear marks", Ui.Btn.Kind.GRAY);
        private final JLabel selected = Ui.label("Select a student in the list", Font.BOLD, 15f, Ui.TEXT);
        private final JLabel stats = Ui.label(" ", Font.PLAIN, 13f, Ui.MUTED);
        private boolean filling;

        ResultsPage() {
            super(new BorderLayout());
            setOpaque(false);
            JPanel p = page();

            Ui.Card top = new Ui.Card(new BorderLayout(14, 0));
            top.setBorder(new EmptyBorder(16, 20, 16, 20));
            course.setRenderer(new Renderer());
            course.setPreferredSize(new Dimension(420, 36));
            top.add(field("Course", course), BorderLayout.WEST);
            stats.setVerticalAlignment(SwingConstants.BOTTOM);
            top.add(stats, BorderLayout.CENTER);
            p.add(top, BorderLayout.NORTH);

            JPanel lower = new JPanel(new BorderLayout(18, 0));
            lower.setOpaque(false);
            Ui.Card list = card("Class list", "Grades use the student's own pass mark: 40 for undergraduates, 50 for postgraduates");
            table.getColumnModel().getColumn(2).setCellRenderer(new Ui.PillCell(UmsApp::typeTone));
            table.getColumnModel().getColumn(5).setCellRenderer(new Ui.PillCell(UmsApp::gradeTone));
            table.getColumnModel().getColumn(6).setCellRenderer(new Ui.PillCell(v -> v.equals("Pass") ? Ui.T_GREEN : v.equals("Fail") ? Ui.T_RED : null));
            widths(table, 70, 200, 60, 80, 60, 60, 80);
            list.add(scroll(table), BorderLayout.CENTER);
            lower.add(list, BorderLayout.CENTER);

            Ui.Card entry = new Ui.Card(new BorderLayout());
            entry.setBorder(new EmptyBorder(18, 20, 18, 20));
            entry.setPreferredSize(new Dimension(300, 10));
            JPanel e = column();
            e.add(Ui.label("Record marks", Font.BOLD, 17f, Ui.TEXT));
            e.add(Box.createVerticalStrut(12));
            selected.setAlignmentX(LEFT_ALIGNMENT);
            e.add(selected);
            e.add(Box.createVerticalStrut(14));
            e.add(field("Marks", marksBox));
            e.add(Box.createVerticalStrut(14));
            JPanel b = row(8);
            b.add(saveMarks);
            b.add(clearMarks);
            b.setAlignmentX(LEFT_ALIGNMENT);
            e.add(b);
            e.add(Box.createVerticalStrut(22));
            JTextArea scale = new JTextArea("Grade scale\nA 80+   A- 75   B+ 70   B 65\nB- 60   C+ 55   C 50   C- 45\nD 40   F below the pass mark");
            scale.setEditable(false);
            scale.setFocusable(false);
            scale.setOpaque(false);
            scale.setFont(Ui.font(Font.PLAIN, 12.5f));
            scale.setForeground(Ui.MUTED);
            scale.setAlignmentX(LEFT_ALIGNMENT);
            e.add(scale);
            entry.add(e, BorderLayout.NORTH);
            lower.add(entry, BorderLayout.EAST);
            p.add(lower, BorderLayout.CENTER);
            add(p, BorderLayout.CENTER);

            course.addActionListener(ev -> { if (!filling) showCourse(); });
            table.getSelectionModel().addListSelectionListener(ev -> { if (!ev.getValueIsAdjusting() && !filling) showSelected(); });
            saveMarks.addActionListener(ev -> doSave());
            clearMarks.addActionListener(ev -> doClear());
            marksBox.addActionListener(ev -> saveMarks.doClick());
        }

        private String selectedId() {
            int r = table.getSelectedRow();
            return r < 0 ? null : (String) rows.getValueAt(r, 0);
        }

        void doSave() {
            Course c = (Course) course.getSelectedItem();
            String sid = selectedId();
            if (c == null || sid == null) { fail("Select a student in the class list first."); return; }
            act(() -> {
                double v = UniversityManager.parseMarks(marksBox.getText());
                m.recordMarks(sid, c.getCode(), v);
                Student s = m.findStudent(sid);
                Enrollment en = m.findEnrollment(s, c);
                ok(s.getName() + ": " + marks(v) + " in " + c.getCode() + " = grade " + en.getGrade() + ". GPA now " + gpa(s.calculateGPA()) + ".");
                selectNextUnmarked(sid);
            });
        }

        void doClear() {
            Course c = (Course) course.getSelectedItem();
            String sid = selectedId();
            if (c == null || sid == null) { fail("Select a student in the class list first."); return; }
            act(() -> { m.clearMarks(sid, c.getCode()); ok("Marks cleared for " + sid + "."); });
        }

        private void selectNextUnmarked(String after) {
            int start = -1;
            for (int r = 0; r < rows.getRowCount(); r++) if (after.equals(rows.getValueAt(r, 0))) start = r;
            for (int r = start + 1; r < rows.getRowCount(); r++) {
                if ("–".equals(rows.getValueAt(r, 4))) { table.setRowSelectionInterval(r, r); return; }
            }
            if (start >= 0) table.setRowSelectionInterval(start, start);
        }

        void select(String cc, String sid) {
            for (int i = 0; i < course.getItemCount(); i++) if (course.getItemAt(i).getCode().equals(cc)) course.setSelectedIndex(i);
            for (int r = 0; r < rows.getRowCount(); r++) if (rows.getValueAt(r, 0).equals(sid)) table.setRowSelectionInterval(r, r);
        }

        void refresh() {
            filling = true;
            fill(course, m.getCourses());
            filling = false;
            showCourse();
        }

        private void showCourse() {
            String keep = selectedId();
            filling = true;
            rows.setRowCount(0);
            Course c = (Course) course.getSelectedItem();
            if (c != null) {
                for (Enrollment e : c.getEnrollments()) {
                    Student s = e.getStudent();
                    rows.addRow(new Object[] {s.getId(), s.getName(), s.getTypeCode(), marks(s.getPassMark()),
                            e.hasMarks() ? marks(e.getMarks()) : "–", e.getGrade(), !e.hasMarks() ? "" : e.isPassed() ? "Pass" : "Fail"});
                    if (s.getId().equals(keep)) table.setRowSelectionInterval(rows.getRowCount() - 1, rows.getRowCount() - 1);
                }
                double avg = c.getAverageMarks();
                int marked = 0;
                for (Enrollment e : c.getEnrollments()) if (e.hasMarks()) marked++;
                stats.setText("<html>" + c.getEnrolledCount() + " students · " + marked + " marked"
                        + (avg < 0 ? "" : " · average " + marks(avg) + " · " + c.getPassCount() + " passed") + "</html>");
            } else {
                stats.setText("Create a course first.");
            }
            filling = false;
            showSelected();
        }

        private void showSelected() {
            int r = table.getSelectedRow();
            if (r < 0) {
                selected.setText("Select a student in the list");
                marksBox.setText("");
                return;
            }
            selected.setText(rows.getValueAt(r, 1) + " (" + rows.getValueAt(r, 0) + ")");
            Object v = rows.getValueAt(r, 4);
            marksBox.setText("–".equals(v) ? "" : v.toString());
        }
    }

    // =====================================================================
    // 6. Reports
    // =====================================================================
    final class ReportsPage extends JPanel {
        private static final long serialVersionUID = 1L;
        final Ui.Segmented kind = new Ui.Segmented(new String[] {"Student transcript", "Class report", "University summary"}, 0, i -> kindChanged());
        final JComboBox<Student> student = combo(false);
        final JComboBox<Course> course = combo(false);
        private final JPanel pickerSwap = new JPanel(new CardLayout());
        final JTextArea text = new JTextArea();
        final Ui.Btn export = new Ui.Btn("Export to text file…", Ui.Btn.Kind.FILLED);
        final Ui.Btn copy = new Ui.Btn("Copy", Ui.Btn.Kind.GRAY);
        private final JLabel bigGpa = Ui.label("–", Font.BOLD, 44f, Ui.TEXT);
        private final JLabel standing = Ui.label(" ", Font.BOLD, 13f, Ui.MUTED);
        private final JLabel kFee = Ui.label("", Font.BOLD, 13f, Ui.TEXT);
        private final JLabel kCredits = Ui.label("", Font.BOLD, 13f, Ui.TEXT);
        private final JLabel kPass = Ui.label("", Font.BOLD, 13f, Ui.TEXT);
        private final JLabel sideTitle = Ui.label("GPA", Font.BOLD, 12f, Ui.MUTED);
        private boolean filling;

        ReportsPage() {
            super(new BorderLayout());
            setOpaque(false);
            JPanel p = page();

            Ui.Card top = new Ui.Card(new BorderLayout(16, 0));
            top.setBorder(new EmptyBorder(14, 20, 14, 20));
            JPanel left = row(14);
            left.add(kind);
            pickerSwap.setOpaque(false);
            student.setRenderer(new Renderer());
            course.setRenderer(new Renderer());
            student.setPreferredSize(new Dimension(330, 36));
            course.setPreferredSize(new Dimension(330, 36));
            pickerSwap.add(student, "s");
            pickerSwap.add(course, "c");
            JPanel none = new JPanel();
            none.setOpaque(false);
            pickerSwap.add(none, "u");
            left.add(pickerSwap);
            top.add(left, BorderLayout.WEST);
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            right.setOpaque(false);
            right.add(copy);
            right.add(export);
            top.add(right, BorderLayout.EAST);
            p.add(top, BorderLayout.NORTH);

            JPanel lower = new JPanel(new BorderLayout(18, 0));
            lower.setOpaque(false);
            Ui.Card doc = new Ui.Card(new BorderLayout());
            doc.setBorder(new EmptyBorder(16, 20, 16, 20));
            text.setEditable(false);
            text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
            text.setForeground(Ui.TEXT);
            text.setBorder(new EmptyBorder(4, 4, 4, 4));
            doc.add(scroll(text), BorderLayout.CENTER);
            lower.add(doc, BorderLayout.CENTER);

            Ui.Card side = new Ui.Card(new BorderLayout());
            side.setBorder(new EmptyBorder(18, 20, 18, 20));
            side.setPreferredSize(new Dimension(250, 10));
            JPanel s = column();
            sideTitle.setAlignmentX(LEFT_ALIGNMENT);
            s.add(sideTitle);
            bigGpa.setAlignmentX(LEFT_ALIGNMENT);
            s.add(bigGpa);
            standing.setAlignmentX(LEFT_ALIGNMENT);
            s.add(standing);
            s.add(Box.createVerticalStrut(18));
            s.add(kv("Fee", kFee));
            s.add(Box.createVerticalStrut(6));
            s.add(kv("Credits", kCredits));
            s.add(Box.createVerticalStrut(6));
            s.add(kv("Pass mark", kPass));
            side.add(s, BorderLayout.NORTH);
            lower.add(side, BorderLayout.EAST);
            p.add(lower, BorderLayout.CENTER);
            add(p, BorderLayout.CENTER);

            student.addActionListener(e -> { if (!filling) render(); });
            course.addActionListener(e -> { if (!filling) render(); });
            export.addActionListener(e -> doExport());
            copy.addActionListener(e -> {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new java.awt.datatransfer.StringSelection(text.getText()), null);
                ok("Report copied.");
            });
            kindChanged();
        }

        private void kindChanged() {
            ((CardLayout) pickerSwap.getLayout()).show(pickerSwap, new String[] {"s", "c", "u"}[kind.getSelected()]);
            render();
        }

        void showStudent(Student s) {
            kind.select(0);
            ((CardLayout) pickerSwap.getLayout()).show(pickerSwap, "s");
            for (int i = 0; i < student.getItemCount(); i++) if (student.getItemAt(i).getId().equals(s.getId())) student.setSelectedIndex(i);
            render();
        }

        void showCourse(String code) {
            kind.select(1);
            ((CardLayout) pickerSwap.getLayout()).show(pickerSwap, "c");
            for (int i = 0; i < course.getItemCount(); i++) if (course.getItemAt(i).getCode().equals(code)) course.setSelectedIndex(i);
            render();
        }

        void showSummary() { kind.select(2); kindChanged(); }

        void refresh() {
            filling = true;
            fill(student, m.getStudents());
            fill(course, m.getCourses());
            filling = false;
            render();
        }

        private void render() {
            if (m == null) return;
            int k = kind.getSelected();
            String out;
            if (k == 0) {
                Student s = (Student) student.getSelectedItem();
                out = s == null ? "No students yet." : s.generateReport();      // Reportable
                sideTitle.setText("GPA");
                bigGpa.setText(s == null || s.getGradedCount() == 0 ? "–" : gpa(s.calculateGPA()));
                standing.setText(s == null ? " " : s.getStanding());
                standing.setForeground(s != null && s.getGradedCount() > 0 && s.calculateGPA() < 2 ? Ui.RED_TEXT : Ui.GREEN_TEXT);
                kFee.setText(s == null ? "–" : money(s.calculateFee()));
                kCredits.setText(s == null ? "–" : s.getEnrolledCredits() + " / " + s.getCreditLimit());
                kPass.setText(s == null ? "–" : marks(s.getPassMark()));
            } else if (k == 1) {
                Course c = (Course) course.getSelectedItem();
                out = c == null ? "No courses yet." : c.generateReport();       // Reportable
                double avg = c == null ? -1 : c.getAverageMarks();
                sideTitle.setText("Average marks");
                bigGpa.setText(avg < 0 ? "–" : marks(avg));
                standing.setText(c == null ? " " : c.getPassCount() + " passed");
                standing.setForeground(Ui.GREEN_TEXT);
                kFee.setText(c == null ? "–" : c.getDepartment());
                kCredits.setText(c == null ? "–" : String.valueOf(c.getCreditHours()));
                kPass.setText(c == null ? "–" : c.getEnrolledCount() + " / " + c.getCapacity() + " seats");
            } else {
                out = m.generateAcademicReport();
                sideTitle.setText("Average GPA");
                bigGpa.setText(gpa(m.getAverageGPA()));
                standing.setText(m.getStudents().size() + " students");
                standing.setForeground(Ui.MUTED);
                kFee.setText(money(m.getTotalFees()));
                kCredits.setText(String.valueOf(m.getCourses().size()) + " courses");
                kPass.setText(m.getEnrollments().size() + " enrolled");
            }
            text.setText(out);
            text.setCaretPosition(0);
        }

        String fileName() {
            int k = kind.getSelected();
            if (k == 0 && student.getSelectedItem() != null) return "Transcript-" + ((Student) student.getSelectedItem()).getId() + ".txt";
            if (k == 1 && course.getSelectedItem() != null) return "Class-" + ((Course) course.getSelectedItem()).getCode() + ".txt";
            return "University-Summary.txt";
        }

        private void doExport() {
            JFileChooser ch = new JFileChooser(System.getProperty("user.home"));
            ch.setSelectedFile(new java.io.File(System.getProperty("user.home"), fileName()));
            if (ch.showSaveDialog(UmsApp.this) != JFileChooser.APPROVE_OPTION) return;
            try {
                FileManager.exportText(ch.getSelectedFile().toPath(), text.getText());
                ok("Saved " + ch.getSelectedFile().getName() + ".");
            } catch (java.io.IOException ex) {
                fail("Couldn't save the report: " + ex.getMessage());
            }
        }
    }

    // =====================================================================
    // Guided demo: plays a semester on sample data, button by button, with captions.
    // It uses a separate in-memory manager, so the user's own data and files are never touched.
    // =====================================================================
    private final class Demo {
        final List<Step> steps = new ArrayList<>();
        boolean running, paused;
        int step = -1;
        private int action;
        private Timer timer;
        private UniversityManager saved;
        private Ui.Btn lit;

        final JPanel bar = new JPanel(new BorderLayout(16, 0)) {
            private static final long serialVersionUID = 1L;
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Ui.smooth(g);
                g2.setColor(new Color(0x1D1D1F));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        private final JLabel chapter = Ui.label("", Font.BOLD, 12f, new Color(0xFFB340));
        private final JLabel caption = Ui.label("", Font.PLAIN, 15f, Color.WHITE);
        private final JLabel counter = Ui.label("", Font.PLAIN, 12f, new Color(0xA1A1A6));
        private final Ui.Btn pause = new Ui.Btn("Pause", Ui.Btn.Kind.GRAY);
        private final Ui.Btn nextBtn = new Ui.Btn("Next ›", Ui.Btn.Kind.GRAY);
        private final Ui.Btn stopBtn = new Ui.Btn("Stop demo", Ui.Btn.Kind.FILLED);

        Demo() {
            bar.setOpaque(false);
            bar.setBorder(new EmptyBorder(14, 28, 14, 28));
            JPanel txt = new JPanel(new BorderLayout(0, 4));
            txt.setOpaque(false);
            JPanel head = row(12);
            head.add(chapter);
            head.add(counter);
            txt.add(head, BorderLayout.NORTH);
            txt.add(caption, BorderLayout.CENTER);
            bar.add(txt, BorderLayout.CENTER);
            JPanel b = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            b.setOpaque(false);
            for (Ui.Btn x : new Ui.Btn[] {pause, nextBtn, stopBtn}) {
                x.setColors(x == stopBtn ? Ui.BLUE : new Color(0x3A3A3C), x == stopBtn ? Ui.BLUE_HOVER : new Color(0x48484A), null, Color.WHITE);
                b.add(x);
            }
            JPanel bw = new JPanel(new GridBagLayout());
            bw.setOpaque(false);
            bw.add(b);
            bar.add(bw, BorderLayout.EAST);
            bar.setVisible(false);
            pause.addActionListener(e -> togglePause());
            nextBtn.addActionListener(e -> next());
            stopBtn.addActionListener(e -> stop());
            build();
        }

        // ---------------------------------------------------------- the script
        private void build() {
            Step s;
            s = step("Welcome", "This is a sample university: 8 students, 7 courses in 4 departments. Watch one semester being run.");
            s.go(OVERVIEW).wait(4500);

            s = step("1 · Register a student", "Register an undergraduate. The ID is suggested; UniversityManager checks every field before a Student object is made.");
            s.go(STUDENTS).run(() -> { students.clearForm(); students.selectType(0); }).wait(900)
             .type(students.name, "Farhan Ahmed").type(students.email, "farhan.ahmed@uni.edu.bd")
             .run(() -> students.program.getEditor().setItem("BSc Computer Science")).wait(600)
             .click(students.register).wait(2600);

            s = step("2 · Validation", "Now a postgraduate, with a typo in the email. The rule breaks and an InvalidInputException message appears.");
            s.go(STUDENTS).run(() -> { students.clearForm(); students.selectType(1); }).wait(900)
             .type(students.name, "Lamia Sultana").type(students.email, "lamia.sultana@")
             .run(() -> students.program.getEditor().setItem("MSc Computer Science"))
             .type(students.thesis, "Explainable AI in healthcare").wait(400)
             .click(students.register).wait(3200);

            s = step("2 · Validation", "Fix the email and register again. A postgraduate is still a Student, but with a thesis, its own fee and pass mark 50.");
            s.run(() -> students.email.setText("")).type(students.email, "lamia.sultana@uni.edu.bd").wait(400)
             .click(students.register).wait(3000);

            s = step("3 · Create a course", "Create a course with 30 seats. A new department is made automatically if it doesn't exist.");
            s.go(COURSES).run(courses::clearForm).wait(700)
             .type(courses.code, "CSC3301").type(courses.title, "Software Engineering")
             .run(() -> { courses.credits.setValue(3); courses.capacity.setValue(30); courses.dept.getEditor().setItem("Computer Science"); })
             .wait(700).click(courses.add).wait(2800);

            s = step("4 · Enroll", "Enroll Farhan in two courses. Credits and the fee update straight away: 6 credits × 5,000 = BDT 30,000.");
            s.go(ENROLL).run(() -> enroll.select("S009", "CSC3301")).wait(1200).click(enroll.enrollBtn).wait(1800)
             .run(() -> enroll.select(null, "CSC1101")).wait(1000).click(enroll.enrollBtn).wait(2800);

            s = step("4 · Enroll", "CSC6101 has no seats left, so the system refuses: CourseFullException.");
            s.run(() -> enroll.select("S009", "CSC6101")).wait(1400).click(enroll.enrollBtn).wait(3200);

            s = step("4 · Enroll", "Enrolling in the same course twice is refused too: DuplicateEnrollmentException.");
            s.run(() -> enroll.select("S009", "CSC3301")).wait(1400).click(enroll.enrollBtn).wait(3200);

            s = step("5 · Polymorphism", "Same calculateFee() call on a postgraduate: 3 credits × 8,000 + 10,000 thesis fee = BDT 34,000.");
            s.run(() -> enroll.select("S010", "CSC2214")).wait(1400).click(enroll.enrollBtn).wait(4200);

            s = step("6 · Record marks", "Marks of 120 are impossible. Encapsulation: setMarks() rejects it with InvalidMarksException, so it's never stored.");
            s.go(RESULTS).run(() -> results.select("CSC3301", "S009")).wait(1200)
             .run(() -> results.marksBox.setText("")).type(results.marksBox, "120").wait(300).click(results.saveMarks).wait(3400);

            s = step("6 · Record marks", "Enter 84 instead. The grade is worked out for you (A), and the GPA updates.");
            s.run(() -> results.select("CSC3301", "S009")).run(() -> results.marksBox.setText("")).type(results.marksBox, "84").wait(300)
             .click(results.saveMarks).wait(3000);

            s = step("7 · Reports", "Farhan's transcript. Student implements the Reportable interface, so it can print its own report.");
            s.go(REPORTS).run(() -> { try { reports.showStudent(m.findStudent("S009")); } catch (UmsException ignored) { } }).wait(4500);

            s = step("7 · Reports", "The class report for a course, and the summary for the whole university, come from the same interface.");
            s.run(() -> reports.showCourse("CSC1101")).wait(3000).run(reports::showSummary).wait(3500);

            s = step("8 · Search", "Find a student by ID. An ID that doesn't exist gives StudentNotFoundException; a real one opens the transcript.");
            s.run(() -> search.setText("")).type(search, "S099").wait(500).run(UmsApp.this::findFromSearch).wait(2800)
             .run(() -> search.setText("")).type(search, "S001").wait(500).run(UmsApp.this::findFromSearch).wait(3200);

            s = step("9 · Saved as text files", "In normal use every change is saved to students.txt, courses.txt and enrollments.txt on a background thread. The demo saves nothing.");
            s.go(OVERVIEW).wait(5000);

            s = step("Done", "That's the whole semester. Click Stop demo to go back to your own data.");
            s.wait(60000);
        }

        private Step step(String ch, String text) {
            Step s = new Step(ch, text);
            steps.add(s);
            return s;
        }

        // ---------------------------------------------------------- control
        void start() {
            if (running) return;
            saved = m;
            demoMode = true;
            UniversityManager dm = new UniversityManager();
            SampleData.load(dm);
            useManager(dm);
            students.clearForm();
            courses.clearForm();
            running = true;
            paused = false;
            bar.setVisible(true);
            demoBtn.setText("■  Stop demo");
            pause.setText("Pause");
            ok("Demo started on sample data. Your own data is safe.");
            begin(0);
        }

        void stop() {
            if (!running) return;
            if (timer != null) timer.stop();
            spotlight(null);
            running = false;
            bar.setVisible(false);
            demoBtn.setText("▶  Play demo");
            demoMode = false;
            UniversityManager back = saved;
            saved = null;
            useManager(back);
            students.clearForm();
            courses.clearForm();
            search.setText("");
            showPage(OVERVIEW);
            ok("Demo finished. You're back on your own data.");
        }

        void next() {
            if (!running) return;
            if (timer != null) timer.stop();
            Step cur = steps.get(step);
            while (action < cur.actions.size()) {           // finish the current step at once
                Runnable r = cur.actions.get(action++).run;
                if (r != null) r.run();
            }
            spotlight(null);
            if (step + 1 < steps.size()) begin(step + 1);
        }

        /** Runs what is left of the current step without moving on (used by the GUI check). */
        void finishStep() {
            if (!running) return;
            if (timer != null) timer.stop();
            Step cur = steps.get(step);
            while (action < cur.actions.size()) {
                Runnable r = cur.actions.get(action++).run;
                if (r != null) r.run();
            }
            spotlight(null);
        }

        private void togglePause() {
            paused = !paused;
            pause.setText(paused ? "Resume" : "Pause");
            if (paused) { if (timer != null) timer.stop(); } else schedule(300);
        }

        private void begin(int i) {
            step = i;
            action = 0;
            Step s = steps.get(i);
            chapter.setText(s.chapter.toUpperCase(Locale.ROOT));
            caption.setText(s.caption);
            counter.setText("Step " + (i + 1) + " of " + steps.size());
            nextBtn.setEnabled(i + 1 < steps.size());
            schedule(500);
        }

        private void schedule(int delay) {
            if (timer != null) timer.stop();
            timer = new Timer(Math.max(1, delay), e -> tick());
            timer.setRepeats(false);
            timer.start();
        }

        private void tick() {
            if (!running || paused) return;
            Step s = steps.get(step);
            if (action >= s.actions.size()) {
                spotlight(null);
                if (step + 1 < steps.size()) begin(step + 1);
                return;
            }
            Act a = s.actions.get(action++);
            if (a.run != null) a.run.run();
            schedule(a.after);
        }

        private void spotlight(Ui.Btn b) {
            if (lit != null) lit.setSpotlight(false);
            lit = b;
            if (b != null) b.setSpotlight(true);
        }

        // ---------------------------------------------------------- script pieces
        private final class Step {
            final String chapter, caption;
            final List<Act> actions = new ArrayList<>();

            Step(String chapter, String caption) { this.chapter = chapter; this.caption = caption; }

            Step run(Runnable r) { actions.add(new Act(r, 120)); return this; }
            Step wait(int ms) { actions.add(new Act(null, ms)); return this; }
            Step go(String p) { actions.add(new Act(() -> showPage(p), 700)); return this; }

            Step type(javax.swing.text.JTextComponent f, String t) {
                actions.add(new Act(() -> { f.setText(""); f.requestFocusInWindow(); }, 60));
                for (int i = 1; i <= t.length(); i++) {
                    final String part = t.substring(0, i);
                    actions.add(new Act(() -> f.setText(part), 38));
                }
                actions.add(new Act(null, 250));
                return this;
            }

            Step click(Ui.Btn b) {
                actions.add(new Act(() -> spotlight(b), 900));
                actions.add(new Act(() -> { b.doClick(120); spotlight(null); }, 300));
                return this;
            }
        }

        private final class Act {
            final Runnable run;
            final int after;
            Act(Runnable run, int after) { this.run = run; this.after = after; }
        }
    }
}

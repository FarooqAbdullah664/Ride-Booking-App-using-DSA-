
import javax.swing.*;
import javax.swing.table.*;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.*;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

public class RideBookingSystem {
    public static void main(String[] args) {
        DB.init();
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}

// ── Colors ───────────────────────────────────────────────────────
class C {
    static final Color PRIMARY      = new Color(37, 99, 235);
    static final Color PRIMARY_DARK = new Color(29, 78, 216);
    static final Color PRIMARY_LIGHT= new Color(219, 234, 254);
    static final Color BG           = new Color(248, 250, 255);
    static final Color WHITE        = Color.WHITE;
    static final Color DARK         = new Color(30, 41, 59);
    static final Color GRAY         = new Color(100, 116, 139);
    static final Color BORDER       = new Color(226, 232, 240);
    static final Color GREEN        = new Color(22, 163, 74);
    static final Color GREEN_LIGHT  = new Color(220, 252, 231);
    static final Color RED          = new Color(220, 38, 38);
    static final Color RED_LIGHT    = new Color(254, 226, 226);
    static final Color ORANGE       = new Color(234, 88, 12);
    static final Color ORANGE_LIGHT = new Color(255, 237, 213);
    static final Color BLUE_LIGHT   = new Color(239, 246, 255);
    static final Color HERO_TEXT    = new Color(186, 230, 253);
    static final Color HERO_SUB     = new Color(219, 234, 254);
    static final Color STAR_YELLOW  = new Color(250, 204, 21);
}

// ── Custom Drawn Components ──────────────────────────────────────

/** Circular avatar with initials or icon */
class AvatarPanel extends JPanel {
    private String initials;
    private Color bg, fg;
    private int size;
    AvatarPanel(String initials, Color bg, Color fg, int size) {
        this.initials = initials; this.bg = bg; this.fg = fg; this.size = size;
        setPreferredSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setOpaque(false);
    }
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bg);
        g2.fillOval(0, 0, size - 1, size - 1);
        g2.setColor(fg);
        g2.setFont(new Font("Segoe UI", Font.BOLD, size / 3));
        FontMetrics fm = g2.getFontMetrics();
        int x = (size - fm.stringWidth(initials)) / 2;
        int y = (size + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(initials, x, y);
    }
}

/** Car illustration drawn with Java2D */
class CarIllustration extends JPanel {
    private Color bodyColor;
    CarIllustration(Color bodyColor) {
        this.bodyColor = bodyColor;
        setOpaque(false);
        setPreferredSize(new Dimension(200, 100));
    }
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        int cx = w / 2, cy = h / 2;
        // Shadow
        g2.setColor(new Color(0, 0, 0, 30));
        g2.fillOval(cx - 70, cy + 22, 140, 18);
        // Car body (lower)
        g2.setColor(bodyColor);
        g2.fillRoundRect(cx - 75, cy - 5, 150, 35, 12, 12);
        // Car roof
        g2.setColor(bodyColor.darker());
        int[] rx = {cx - 45, cx - 55, cx + 55, cx + 45};
        int[] ry = {cy - 5, cy - 28, cy - 28, cy - 5};
        g2.fillPolygon(rx, ry, 4);
        // Windshield
        g2.setColor(new Color(186, 230, 253, 180));
        int[] wx = {cx - 38, cx - 45, cx - 5, cx - 5};
        int[] wy = {cy - 5, cy - 24, cy - 24, cy - 5};
        g2.fillPolygon(wx, wy, 4);
        // Rear window
        int[] bwx = {cx + 5, cx + 5, cx + 45, cx + 38};
        int[] bwy = {cy - 5, cy - 24, cy - 24, cy - 5};
        g2.fillPolygon(bwx, bwy, 4);
        // Windows border
        g2.setColor(new Color(255, 255, 255, 80));
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawPolygon(wx, wy, 4);
        g2.drawPolygon(bwx, bwy, 4);
        // Wheels
        g2.setColor(new Color(30, 41, 59));
        g2.fillOval(cx - 60, cy + 18, 32, 32);
        g2.fillOval(cx + 28, cy + 18, 32, 32);
        g2.setColor(new Color(148, 163, 184));
        g2.fillOval(cx - 54, cy + 24, 20, 20);
        g2.fillOval(cx + 34, cy + 24, 20, 20);
        // Headlights
        g2.setColor(new Color(253, 224, 71));
        g2.fillRoundRect(cx + 68, cy + 2, 10, 8, 4, 4);
        g2.setColor(new Color(248, 113, 113));
        g2.fillRoundRect(cx - 78, cy + 2, 10, 8, 4, 4);
        // Door line
        g2.setColor(bodyColor.darker());
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(cx - 5, cy - 5, cx - 5, cy + 28);
        g2.setStroke(new BasicStroke(1f));
    }
}

/** Map illustration with route */
class MapIllustration extends JPanel {
    MapIllustration() {
        setOpaque(false);
        setPreferredSize(new Dimension(300, 140));
    }
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        // Map background
        g2.setColor(new Color(241, 245, 249));
        g2.fillRoundRect(0, 0, w, h, 12, 12);
        // Grid lines
        g2.setColor(new Color(203, 213, 225));
        g2.setStroke(new BasicStroke(0.8f));
        for (int x = 0; x < w; x += 30) g2.drawLine(x, 0, x, h);
        for (int y = 0; y < h; y += 25) g2.drawLine(0, y, w, y);
        // Roads
        g2.setColor(new Color(255, 255, 255));
        g2.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawLine(30, h / 2, w - 30, h / 2);
        g2.drawLine(w / 2, 20, w / 2, h - 20);
        // Route curve
        g2.setColor(C.PRIMARY);
        g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                10, new float[]{8, 4}, 0));
        CubicCurve2D curve = new CubicCurve2D.Float(
                50, h - 30, 80, 20, w - 80, h - 20, w - 50, 30);
        g2.draw(curve);
        // Start pin (green)
        drawPin(g2, 50, h - 30, C.GREEN);
        // End pin (red)
        drawPin(g2, w - 50, 30, C.RED);
        // Border
        g2.setColor(C.BORDER);
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(0, 0, w - 1, h - 1, 12, 12);
    }
    private void drawPin(Graphics2D g2, int x, int y, Color col) {
        g2.setColor(col);
        g2.fillOval(x - 10, y - 10, 20, 20);
        g2.setColor(Color.WHITE);
        g2.fillOval(x - 5, y - 5, 10, 10);
        g2.setColor(col);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(x - 10, y - 10, 20, 20);
    }
}

/** Star rating display */
class StarRating extends JPanel {
    private double rating;
    StarRating(double rating) {
        this.rating = rating;
        setOpaque(false);
        setPreferredSize(new Dimension(100, 20));
    }
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = 0; i < 5; i++) {
            g2.setColor(i < (int) Math.round(rating) ? C.STAR_YELLOW : C.BORDER);
            drawStar(g2, 4 + i * 18, 2, 8);
        }
    }
    private void drawStar(Graphics2D g2, int cx, int cy, int r) {
        int n = 5;
        int[] xs = new int[n * 2], ys = new int[n * 2];
        for (int i = 0; i < n * 2; i++) {
            double angle = Math.PI / n * i - Math.PI / 2;
            int rad = (i % 2 == 0) ? r : r / 2;
            xs[i] = cx + (int)(rad * Math.cos(angle));
            ys[i] = cy + (int)(rad * Math.sin(angle));
        }
        g2.fillPolygon(xs, ys, n * 2);
    }
}

/** Rounded badge label */
class Badge extends JLabel {
    private Color bg, fg;
    Badge(String text, Color bg, Color fg) {
        super(text, SwingConstants.CENTER);
        this.bg = bg; this.fg = fg;
        setFont(new Font("Segoe UI", Font.BOLD, 11));
        setForeground(fg);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
    }
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        super.paintComponent(g);
    }
}

/** Stat card with icon area */
class StatCard extends JPanel {
    StatCard(String value, String label, Color accent) {
        setBackground(C.BLUE_LIGHT);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(10, 8, 10, 8));
        JLabel val = new JLabel(value, SwingConstants.CENTER);
        val.setFont(new Font("Segoe UI", Font.BOLD, 18));
        val.setForeground(accent);
        val.setAlignmentX(CENTER_ALIGNMENT);
        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lbl.setForeground(C.GRAY);
        lbl.setAlignmentX(CENTER_ALIGNMENT);
        add(val); add(lbl);
    }
}

// ── UI Helper ────────────────────────────────────────────────────
class U {
    static JButton primaryBtn(String text) {
        JButton b = new JButton(text);
        b.setOpaque(true);
        b.setBackground(C.PRIMARY); b.setForeground(C.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false); b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(260, 44));
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setBackground(C.PRIMARY_DARK); }
            public void mouseExited(MouseEvent e)  { b.setBackground(C.PRIMARY); }
        });
        return b;
    }
    static JButton ghostBtn(String text) {
        JButton b = new JButton(text);
        b.setBackground(C.WHITE); b.setForeground(C.PRIMARY);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createLineBorder(C.PRIMARY, 2));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(260, 44));
        return b;
    }
    static JTextField field(String ph) {
        JTextField f = new JTextField(20);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C.BORDER, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        f.setBackground(C.WHITE);
        f.setPreferredSize(new Dimension(300, 42));
        f.setToolTipText(ph);
        return f;
    }
    static JPasswordField pass() {
        JPasswordField f = new JPasswordField(20);
        f.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C.BORDER, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        f.setBackground(C.WHITE);
        f.setPreferredSize(new Dimension(300, 42));
        return f;
    }
    static JLabel h1(String t) {
        JLabel l = new JLabel(t); l.setFont(new Font("Segoe UI", Font.BOLD, 26));
        l.setForeground(C.DARK); return l;
    }
    static JLabel h2(String t) {
        JLabel l = new JLabel(t); l.setFont(new Font("Segoe UI", Font.BOLD, 18));
        l.setForeground(C.DARK); return l;
    }
    static JLabel lbl(String t, int sz, boolean bold) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, sz));
        l.setForeground(C.DARK); return l;
    }
    static JLabel gray(String t) {
        JLabel l = new JLabel(t); l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(C.GRAY); return l;
    }
    static JPanel card() {
        JPanel p = new JPanel(); p.setBackground(C.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C.BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        return p;
    }
    static JSeparator sep() {
        JSeparator s = new JSeparator(); s.setForeground(C.BORDER);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1)); return s;
    }
    static JLabel fieldLabel(String t) {
        JLabel l = new JLabel(t); l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        l.setForeground(C.GRAY); l.setAlignmentX(Component.LEFT_ALIGNMENT); return l;
    }
}

// ── NavBar ───────────────────────────────────────────────────────
class NavBar extends JPanel {
    NavBar(MainFrame frame, String active) {
        setBackground(C.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, C.BORDER),
            BorderFactory.createEmptyBorder(0, 28, 0, 28)));
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(0, 62));

        // Logo with car icon drawn
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0)) {
            { setBackground(C.WHITE); setPreferredSize(new Dimension(160, 62)); }
        };
        JPanel carDot = new JPanel() {
            { setPreferredSize(new Dimension(28, 28)); setOpaque(false); }
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C.PRIMARY);
                g2.fillOval(0, 0, 27, 27);
                g2.setColor(C.WHITE);
                // mini car shape
                g2.fillRoundRect(4, 14, 19, 8, 3, 3);
                int[] rx = {7, 6, 21, 20}; int[] ry = {14, 8, 8, 14};
                g2.fillPolygon(rx, ry, 4);
                g2.setColor(new Color(30,41,59));
                g2.fillOval(6, 19, 6, 6); g2.fillOval(15, 19, 6, 6);
            }
        };
        JLabel logoText = new JLabel("RideGo");
        logoText.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logoText.setForeground(C.PRIMARY);
        logoPanel.add(carDot); logoPanel.add(logoText);
        add(logoPanel, BorderLayout.WEST);

        // Nav links
        JPanel links = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        links.setBackground(C.WHITE);
        String[] pages = {"Home", "Book Ride", "Ride History", "Profile"};
        for (String p : pages) {
            JButton btn = new JButton(p);
            boolean isActive = active.equals(p);
            btn.setFont(new Font("Segoe UI", isActive ? Font.BOLD : Font.PLAIN, 14));
            btn.setForeground(isActive ? C.PRIMARY : C.DARK);
            btn.setBackground(C.WHITE);
            btn.setOpaque(true);
            btn.setContentAreaFilled(true);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btn.setPreferredSize(new Dimension(112, 62));
            if (isActive) {
                btn.setBorder(BorderFactory.createMatteBorder(0, 0, 3, 0, C.PRIMARY));
            } else {
                btn.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                btn.addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { btn.setForeground(C.PRIMARY); }
                    public void mouseExited(MouseEvent e)  { btn.setForeground(C.DARK); }
                });
            }
            final String page = p;
            btn.addActionListener(e -> {
                if      (page.equals("Home"))         frame.show("home");
                else if (page.equals("Book Ride"))    frame.show("book");
                else if (page.equals("Ride History")) frame.show("history");
                else if (page.equals("Profile"))      frame.show("profile");
            });
            links.add(btn);
        }
        add(links, BorderLayout.CENTER);

        // Right: avatar
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 13));
        right.setBackground(C.WHITE);
        String initials = frame.loggedInUser.length() > 0
            ? String.valueOf(frame.loggedInUser.charAt(0)).toUpperCase() : "U";
        AvatarPanel av = new AvatarPanel(initials, C.PRIMARY, C.WHITE, 36);
        right.add(av);
        add(right, BorderLayout.EAST);
    }
}

// ── MainFrame ────────────────────────────────────────────────────
class MainFrame extends JFrame {
    private CardLayout cards = new CardLayout();
    private JPanel container = new JPanel(cards);
    String loggedInUser = "";
    String loggedInUsername = "";

    // ── Global ride history storage ──
    static class RideEntry {
        int id; String passenger, pickup, dropoff, fare, dist, driver, status, date;
        RideEntry(int id, String passenger, String pickup, String dropoff, String fare, String dist, String driver, String status, String date) {
            this.id=id; this.passenger=passenger; this.pickup=pickup; this.dropoff=dropoff; this.fare=fare;
            this.dist=dist; this.driver=driver; this.status=status; this.date=date;
        }
    }
    java.util.List<RideEntry> rideHistory = new java.util.ArrayList<>();
    int nextRideId = 101;

    MainFrame() {
        setTitle("RideGo - Ride Booking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        container.setBackground(C.BG);
        container.add(new LoginScreen(this),    "login");
        container.add(new SignupScreen(this),   "signup");
        container.add(new HomeScreen(this),     "home");
        container.add(new BookRideScreen(this), "book");
        container.add(new HistoryScreen(this),  "history");
        container.add(new ProfileScreen(this),  "profile");
        add(container, BorderLayout.CENTER);
        cards.show(container, "login");
    }

    void show(String name) {
        if (name.equals("home"))    container.add(new HomeScreen(this),     "home");
        if (name.equals("book"))    container.add(new BookRideScreen(this), "book");
        if (name.equals("history")) {
            rideHistory = DB.getRides(loggedInUsername);
            container.add(new HistoryScreen(this), "history");
        }
        if (name.equals("profile")) container.add(new ProfileScreen(this),  "profile");
        cards.show(container, name);
    }
}

// ── Login Screen ─────────────────────────────────────────────────
class LoginScreen extends JPanel {
    LoginScreen(MainFrame frame) {
        setBackground(C.BG);
        setLayout(new GridBagLayout());

        // Outer wrapper: left illustration + right form
        JPanel wrapper = new JPanel(new GridLayout(1, 2, 0, 0));
        wrapper.setBackground(C.BG);
        wrapper.setPreferredSize(new Dimension(820, 520));

        // ── Left: Illustration panel ──
        JPanel illus = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                // Gradient background
                GradientPaint gp = new GradientPaint(0, 0, C.PRIMARY, w, h, C.PRIMARY_DARK);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, w, h, 20, 20);
                // Decorative circles
                g2.setColor(new Color(255,255,255,20));
                g2.fillOval(-40, -40, 200, 200);
                g2.fillOval(w-100, h-100, 200, 200);
                g2.setColor(new Color(255,255,255,10));
                g2.fillOval(w/2-80, h/2-80, 160, 160);
            }
        };
        illus.setLayout(new BoxLayout(illus, BoxLayout.Y_AXIS));
        illus.setOpaque(false);
        illus.setBorder(BorderFactory.createEmptyBorder(40, 30, 40, 30));

        JLabel brand = new JLabel("RideGo");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 32));
        brand.setForeground(C.WHITE);
        brand.setAlignmentX(CENTER_ALIGNMENT);
        illus.add(brand);
        illus.add(Box.createVerticalStrut(8));

        JLabel tagline = new JLabel("Your Ride, Your Way");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tagline.setForeground(C.HERO_TEXT);
        tagline.setAlignmentX(CENTER_ALIGNMENT);
        illus.add(tagline);
        illus.add(Box.createVerticalStrut(24));

        // Car illustration
        CarIllustration car = new CarIllustration(C.WHITE);
        car.setAlignmentX(CENTER_ALIGNMENT);
        car.setPreferredSize(new Dimension(220, 110));
        car.setMaximumSize(new Dimension(220, 110));
        illus.add(car);
        illus.add(Box.createVerticalStrut(24));

        // Feature bullets
        String[][] bullets = {
            {"Fast Booking",   "Book in seconds"},
            {"Safe Rides",     "Verified drivers"},
            {"Best Fares",     "Affordable prices"}
        };
        for (String[] b : bullets) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(260, 36));
            // Checkmark circle
            JPanel check = new JPanel() {
                { setPreferredSize(new Dimension(22,22)); setOpaque(false); }
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D)g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(255,255,255,60));
                    g2.fillOval(0,0,21,21);
                    g2.setColor(C.WHITE);
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawLine(5,11,9,15); g2.drawLine(9,15,16,7);
                }
            };
            JPanel txt = new JPanel();
            txt.setOpaque(false);
            txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
            JLabel t1 = new JLabel(b[0]);
            t1.setFont(new Font("Segoe UI", Font.BOLD, 13));
            t1.setForeground(C.WHITE);
            JLabel t2 = new JLabel(b[1]);
            t2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            t2.setForeground(C.HERO_TEXT);
            txt.add(t1); txt.add(t2);
            row.add(check); row.add(txt);
            illus.add(row);
        }

        // ── Right: Login form ──
        JPanel formWrap = new JPanel(new GridBagLayout());
        formWrap.setBackground(C.WHITE);
        formWrap.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 0, C.BORDER),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)));

        JPanel form = new JPanel();
        form.setBackground(C.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));
        form.setPreferredSize(new Dimension(360, 440));

        // Avatar icon
        AvatarPanel av = new AvatarPanel("U", C.BLUE_LIGHT, C.PRIMARY, 60);
        av.setAlignmentX(CENTER_ALIGNMENT);
        form.add(av);
        form.add(Box.createVerticalStrut(12));

        JLabel title = U.h1("Welcome Back");
        title.setAlignmentX(CENTER_ALIGNMENT);
        form.add(title);
        form.add(Box.createVerticalStrut(4));

        JLabel sub = U.gray("Sign in to your account");
        sub.setAlignmentX(CENTER_ALIGNMENT);
        form.add(sub);
        form.add(Box.createVerticalStrut(24));

        // Username
        form.add(U.fieldLabel("Username"));
        form.add(Box.createVerticalStrut(5));
        JTextField userF = U.field("Enter your username");
        userF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        userF.setAlignmentX(LEFT_ALIGNMENT);
        form.add(userF);
        form.add(Box.createVerticalStrut(14));

        // Password
        form.add(U.fieldLabel("Password"));
        form.add(Box.createVerticalStrut(5));
        JPasswordField passF = U.pass();
        passF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passF.setAlignmentX(LEFT_ALIGNMENT);
        form.add(passF);
        form.add(Box.createVerticalStrut(22));

        JButton loginBtn = U.primaryBtn("Login");
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.setAlignmentX(LEFT_ALIGNMENT);
        form.add(loginBtn);
        form.add(Box.createVerticalStrut(16));

        JPanel linkRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        linkRow.setBackground(C.WHITE);
        linkRow.add(U.gray("Don't have an account?"));
        JButton signupLink = new JButton("Sign Up");
        signupLink.setFont(new Font("Segoe UI", Font.BOLD, 13));
        signupLink.setForeground(C.PRIMARY);
        signupLink.setBackground(C.WHITE);
        signupLink.setBorderPainted(false); signupLink.setFocusPainted(false);
        signupLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        linkRow.add(signupLink);
        linkRow.setAlignmentX(CENTER_ALIGNMENT);
        form.add(linkRow);

        loginBtn.addActionListener(e -> {
            String u = userF.getText().trim();
            String p = new String(passF.getPassword()).trim();
            if (u.isEmpty() || p.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter username and password.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String fullName = DB.loginUser(u, p);
            if (fullName == null) {
                JOptionPane.showMessageDialog(frame, "Invalid username or password.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            frame.loggedInUser = fullName;
            frame.loggedInUsername = u;
            // Load ride history from DB
            frame.rideHistory = DB.getRides(u);
            frame.show("home");
        });
        signupLink.addActionListener(e -> frame.show("signup"));

        formWrap.add(form);
        wrapper.add(illus);
        wrapper.add(formWrap);
        add(wrapper);
    }
}

// ── Signup Screen ─────────────────────────────────────────────────
class SignupScreen extends JPanel {
    SignupScreen(MainFrame frame) {
        setBackground(C.BG);
        setLayout(new GridBagLayout());

        JPanel wrapper = new JPanel(new GridLayout(1, 2, 0, 0));
        wrapper.setBackground(C.BG);
        wrapper.setPreferredSize(new Dimension(820, 540));

        // ── Left illustration ──
        JPanel illus = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(16,185,129), getWidth(), getHeight(), new Color(5,150,105));
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(new Color(255,255,255,15));
                g2.fillOval(-30,-30,180,180);
                g2.fillOval(getWidth()-120,getHeight()-120,200,200);
            }
        };
        illus.setLayout(new BoxLayout(illus, BoxLayout.Y_AXIS));
        illus.setOpaque(false);
        illus.setBorder(BorderFactory.createEmptyBorder(40, 30, 40, 30));

        JLabel brand = new JLabel("Join RideGo");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 28));
        brand.setForeground(C.WHITE);
        brand.setAlignmentX(CENTER_ALIGNMENT);
        illus.add(brand);
        illus.add(Box.createVerticalStrut(8));
        JLabel sub2 = new JLabel("Start your journey today");
        sub2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sub2.setForeground(new Color(167,243,208));
        sub2.setAlignmentX(CENTER_ALIGNMENT);
        illus.add(sub2);
        illus.add(Box.createVerticalStrut(20));

        CarIllustration car2 = new CarIllustration(C.WHITE);
        car2.setAlignmentX(CENTER_ALIGNMENT);
        car2.setPreferredSize(new Dimension(220, 110));
        car2.setMaximumSize(new Dimension(220, 110));
        illus.add(car2);
        illus.add(Box.createVerticalStrut(20));

        String[] perks = {"Free registration", "24/7 support", "Ride anywhere"};
        for (String perk : perks) {
            JLabel pl = new JLabel("  " + perk);
            pl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            pl.setForeground(new Color(167,243,208));
            pl.setAlignmentX(CENTER_ALIGNMENT);
            illus.add(pl);
            illus.add(Box.createVerticalStrut(6));
        }

        // ── Right: form ──
        JPanel formWrap = new JPanel(new GridBagLayout());
        formWrap.setBackground(C.WHITE);

        JPanel form = new JPanel();
        form.setBackground(C.WHITE);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));
        form.setPreferredSize(new Dimension(360, 480));

        AvatarPanel av = new AvatarPanel("+", C.BLUE_LIGHT, C.PRIMARY, 56);
        av.setAlignmentX(CENTER_ALIGNMENT);
        form.add(av);
        form.add(Box.createVerticalStrut(10));

        JLabel title = U.h1("Create Account");
        title.setAlignmentX(CENTER_ALIGNMENT);
        form.add(title);
        form.add(Box.createVerticalStrut(4));
        JLabel sub = U.gray("Fill in your details to get started");
        sub.setAlignmentX(CENTER_ALIGNMENT);
        form.add(sub);
        form.add(Box.createVerticalStrut(20));

        String[] labels = {"Full Name", "Username", "Password"};
        JTextField nameF = U.field("Enter your full name");
        JTextField userF = U.field("Choose a username");
        JPasswordField passF = U.pass();
        JComponent[] fields = {nameF, userF, passF};

        for (int i = 0; i < labels.length; i++) {
            form.add(U.fieldLabel(labels[i]));
            form.add(Box.createVerticalStrut(5));
            fields[i].setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            fields[i].setAlignmentX(LEFT_ALIGNMENT);
            form.add(fields[i]);
            form.add(Box.createVerticalStrut(12));
        }

        form.add(Box.createVerticalStrut(4));
        JButton signupBtn = U.primaryBtn("Create Account");
        signupBtn.setBackground(new Color(16,185,129));
        signupBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { signupBtn.setBackground(new Color(5,150,105)); }
            public void mouseExited(MouseEvent e)  { signupBtn.setBackground(new Color(16,185,129)); }
        });
        signupBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        signupBtn.setAlignmentX(LEFT_ALIGNMENT);
        form.add(signupBtn);
        form.add(Box.createVerticalStrut(14));

        JPanel linkRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        linkRow.setBackground(C.WHITE);
        linkRow.add(U.gray("Already have an account?"));
        JButton loginLink = new JButton("Login");
        loginLink.setFont(new Font("Segoe UI", Font.BOLD, 13));
        loginLink.setForeground(C.PRIMARY);
        loginLink.setBackground(C.WHITE);
        loginLink.setBorderPainted(false); loginLink.setFocusPainted(false);
        loginLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        linkRow.add(loginLink);
        linkRow.setAlignmentX(CENTER_ALIGNMENT);
        form.add(linkRow);

        signupBtn.addActionListener(e -> {
            String name = nameF.getText().trim(), user = userF.getText().trim();
            String pass = new String(passF.getPassword()).trim();
            if (name.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String err = DB.registerUser(name, user, pass);
            if (err != null) {
                JOptionPane.showMessageDialog(frame, err, "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            JOptionPane.showMessageDialog(frame, "Account created! Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            frame.show("login");
        });
        loginLink.addActionListener(e -> frame.show("login"));

        formWrap.add(form);
        wrapper.add(illus);
        wrapper.add(formWrap);
        add(wrapper);
    }
}

// ── Home Screen ───────────────────────────────────────────────────
class HomeScreen extends JPanel {
    HomeScreen(MainFrame frame) {
        setBackground(C.BG);
        setLayout(new BorderLayout());
        add(new NavBar(frame, "Home"), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(C.BG);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        // ── Hero Banner ──
        JPanel hero = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, C.PRIMARY, getWidth(), getHeight(), C.PRIMARY_DARK);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // Decorative circles
                g2.setColor(new Color(255,255,255,15));
                g2.fillOval(getWidth()-200, -60, 260, 260);
                g2.setColor(new Color(255,255,255,8));
                g2.fillOval(-60, getHeight()-100, 200, 200);
            }
        };
        hero.setOpaque(false);
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));
        hero.setPreferredSize(new Dimension(0, 240));
        hero.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 30));

        JPanel heroLeft = new JPanel();
        heroLeft.setOpaque(false);
        heroLeft.setLayout(new BoxLayout(heroLeft, BoxLayout.Y_AXIS));

        JLabel welcome = new JLabel("Welcome to RideGo");
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        welcome.setForeground(C.HERO_TEXT);
        heroLeft.add(welcome);
        heroLeft.add(Box.createVerticalStrut(6));

        JLabel h1 = new JLabel("Book Your Ride");
        h1.setFont(new Font("Segoe UI", Font.BOLD, 34));
        h1.setForeground(C.WHITE);
        heroLeft.add(h1);

        JLabel h2 = new JLabel("Instantly");
        h2.setFont(new Font("Segoe UI", Font.BOLD, 38));
        h2.setForeground(C.HERO_TEXT);
        heroLeft.add(h2);
        heroLeft.add(Box.createVerticalStrut(10));

        JLabel h3 = new JLabel("Fast, Safe and Reliable Ride Booking System");
        h3.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        h3.setForeground(C.HERO_SUB);
        heroLeft.add(h3);
        heroLeft.add(Box.createVerticalStrut(18));

        JButton bookNow = new JButton("  Book Ride Now  ->");
        bookNow.setBackground(C.WHITE);
        bookNow.setForeground(C.PRIMARY);
        bookNow.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bookNow.setFocusPainted(false); bookNow.setBorderPainted(false);
        bookNow.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        bookNow.setPreferredSize(new Dimension(200, 44));
        bookNow.setMaximumSize(new Dimension(200, 44));
        bookNow.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { bookNow.setBackground(C.BLUE_LIGHT); }
            public void mouseExited(MouseEvent e)  { bookNow.setBackground(C.WHITE); }
        });
        bookNow.addActionListener(e -> frame.show("book"));
        heroLeft.add(bookNow);
        hero.add(heroLeft, BorderLayout.WEST);

        // Car on right side of hero
        JPanel heroRight = new JPanel(new GridBagLayout());
        heroRight.setOpaque(false);
        CarIllustration heroCar = new CarIllustration(C.WHITE);
        heroCar.setPreferredSize(new Dimension(260, 130));
        heroRight.add(heroCar);
        hero.add(heroRight, BorderLayout.CENTER);

        content.add(hero);
        content.add(Box.createVerticalStrut(28));

        // ── Why Choose Us ──
        JLabel whyTitle = U.h2("Why Choose Us?");
        whyTitle.setAlignmentX(CENTER_ALIGNMENT);
        content.add(whyTitle);
        content.add(Box.createVerticalStrut(16));

        JPanel features = new JPanel(new GridLayout(1, 3, 16, 0));
        features.setBackground(C.BG);
        features.setBorder(BorderFactory.createEmptyBorder(0, 40, 0, 40));
        features.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        Object[][] feats = {
            {C.PRIMARY,              "Fast Booking",   "Book your ride in just a few seconds."},
            {new Color(16,185,129),  "Easy Interface", "Simple and user-friendly design for everyone."},
            {new Color(139,92,246),  "Secure System",  "Your data and rides are always safe."}
        };
        String[] icons = {"F", "E", "S"};
        for (int i = 0; i < feats.length; i++) {
            final Color col = (Color) feats[i][0];
            final String ico = icons[i];
            JPanel fp = U.card();
            fp.setLayout(new BoxLayout(fp, BoxLayout.Y_AXIS));
            // Icon circle
            AvatarPanel iconCircle = new AvatarPanel(ico, col, C.WHITE, 44);
            iconCircle.setAlignmentX(CENTER_ALIGNMENT);
            fp.add(iconCircle);
            fp.add(Box.createVerticalStrut(8));
            JLabel ft = U.lbl((String)feats[i][1], 14, true);
            ft.setAlignmentX(CENTER_ALIGNMENT);
            JLabel fd = U.gray((String)feats[i][2]);
            fd.setAlignmentX(CENTER_ALIGNMENT);
            fp.add(ft); fp.add(Box.createVerticalStrut(4)); fp.add(fd);
            features.add(fp);
        }
        content.add(features);
        content.add(Box.createVerticalStrut(28));

        // ── How It Works ──
        JLabel howTitle = U.h2("How It Works");
        howTitle.setAlignmentX(CENTER_ALIGNMENT);
        content.add(howTitle);
        content.add(Box.createVerticalStrut(16));

        JPanel steps = new JPanel(new GridLayout(1, 4, 12, 0));
        steps.setBackground(C.BG);
        steps.setBorder(BorderFactory.createEmptyBorder(0, 40, 0, 40));
        steps.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        String[][] stepsData = {
            {"1", "Enter Location",     "Enter your pickup location"},
            {"2", "Select Destination", "Choose your drop destination"},
            {"3", "Get Driver",         "We assign the best driver"},
            {"4", "Enjoy Ride",         "Enjoy your safe comfortable ride"}
        };
        for (String[] s : stepsData) {
            JPanel sp = U.card();
            sp.setLayout(new BoxLayout(sp, BoxLayout.Y_AXIS));
            AvatarPanel numCircle = new AvatarPanel(s[0], C.PRIMARY, C.WHITE, 36);
            numCircle.setAlignmentX(CENTER_ALIGNMENT);
            JLabel st = U.lbl(s[1], 13, true);
            st.setAlignmentX(CENTER_ALIGNMENT);
            JLabel sd = U.gray(s[2]);
            sd.setAlignmentX(CENTER_ALIGNMENT);
            sp.add(numCircle); sp.add(Box.createVerticalStrut(8));
            sp.add(st); sp.add(Box.createVerticalStrut(4)); sp.add(sd);
            steps.add(sp);
        }
        content.add(steps);
        content.add(Box.createVerticalStrut(20));

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }
}

// ── Geocode Result ────────────────────────────────────────────────
class GeoResult {
    String displayName;
    double lat, lon;
    GeoResult(String displayName, double lat, double lon) {
        this.displayName = displayName; this.lat = lat; this.lon = lon;
    }
    public String toString() { return displayName; }
}

// ── Nominatim Geocoder (OpenStreetMap, free, no key needed) ───────
class Geocoder {
    // Cache same queries to avoid repeat network calls
    private static final java.util.Map<String, List<GeoResult>> queryCache =
        java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<String, List<GeoResult>>(50, 0.75f, true) {
            protected boolean removeEldestEntry(java.util.Map.Entry<String, List<GeoResult>> e) { return size() > 50; }
        });

    // ── Offline Karachi locations — instant, no internet needed ──
    private static final Object[][] KARACHI_LOCS = {
        {"DHA Phase 1, Karachi",             24.8219, 67.0694},
        {"DHA Phase 2, Karachi",             24.8112, 67.0752},
        {"DHA Phase 4, Karachi",             24.7971, 67.0695},
        {"DHA Phase 5, Karachi",             24.7922, 67.0583},
        {"DHA Phase 6, Karachi",             24.7825, 67.0531},
        {"DHA Phase 7, Karachi",             24.7715, 67.0462},
        {"DHA Phase 8, Karachi",             24.7622, 67.0389},
        {"Clifton Block 1, Karachi",         24.8120, 67.0300},
        {"Clifton Block 2, Karachi",         24.8098, 67.0255},
        {"Clifton Block 4, Karachi",         24.8071, 67.0198},
        {"Clifton Block 5, Karachi",         24.8054, 67.0150},
        {"Clifton Block 8, Karachi",         24.8029, 67.0102},
        {"Gulshan-e-Iqbal Block 1, Karachi", 24.9225, 67.0987},
        {"Gulshan-e-Iqbal Block 3, Karachi", 24.9198, 67.1024},
        {"Gulshan-e-Iqbal Block 7, Karachi", 24.9165, 67.1063},
        {"Gulshan-e-Iqbal Block 10, Karachi",24.9132, 67.1101},
        {"Gulshan-e-Iqbal Block 13, Karachi",24.9108, 67.1145},
        {"North Nazimabad Block A, Karachi", 24.9455, 67.0612},
        {"North Nazimabad Block B, Karachi", 24.9498, 67.0654},
        {"North Nazimabad Block H, Karachi", 24.9521, 67.0598},
        {"North Nazimabad Block L, Karachi", 24.9478, 67.0545},
        {"Nazimabad Block 1, Karachi",       24.9312, 67.0512},
        {"Nazimabad Block 2, Karachi",       24.9285, 67.0489},
        {"PECHS Block 2, Karachi",           24.8712, 67.0612},
        {"PECHS Block 6, Karachi",           24.8689, 67.0652},
        {"Gulberg Town, Karachi",            24.9012, 67.0698},
        {"Korangi, Karachi",                 24.8401, 67.1298},
        {"Landhi, Karachi",                  24.8562, 67.1512},
        {"Malir, Karachi",                   24.8932, 67.1865},
        {"Saddar, Karachi",                  24.8607, 67.0105},
        {"Saddar Bazaar, Karachi",           24.8625, 67.0122},
        {"Tariq Road, Karachi",              24.8701, 67.0512},
        {"Burns Road, Karachi",              24.8680, 67.0210},
        {"M.A. Jinnah Road, Karachi",        24.8605, 67.0201},
        {"Shahrah-e-Faisal, Karachi",        24.8801, 67.0625},
        {"University Road, Karachi",         24.9102, 67.1012},
        {"Jinnah International Airport",     24.9065, 67.1601},
        {"Karachi City Railway Station",     24.8620, 67.0102},
        {"Karachi Cantt Station",            24.8312, 67.0501},
        {"Port Qasim, Karachi",              24.7898, 67.3125},
        {"Keamari, Karachi",                 24.8112, 66.9825},
        {"Lyari, Karachi",                   24.8598, 66.9945},
        {"Orangi Town, Karachi",             24.9601, 66.9912},
        {"Baldia Town, Karachi",             24.9025, 66.9765},
        {"Site Area, Karachi",               24.9012, 66.9912},
        {"F.B. Area Block 1, Karachi",       24.9312, 67.0812},
        {"F.B. Area Block 7, Karachi",       24.9365, 67.0856},
        {"F.B. Area Block 16, Karachi",      24.9401, 67.0901},
        {"Johar More, Karachi",              24.9225, 67.1325},
        {"Johar Town, Karachi",              24.9265, 67.1401},
        {"Scheme 33, Karachi",               24.9512, 67.1512},
        {"Scheme 36, Karachi",               24.9601, 67.1625},
        {"Gulistan-e-Jauhar Block 1, Karachi",24.9112,67.1265},
        {"Gulistan-e-Jauhar Block 7, Karachi",24.9165,67.1312},
        {"Gulistan-e-Jauhar Block 14, Karachi",24.9212,67.1365},
        {"Gulistan-e-Jauhar Block 18, Karachi",24.9265,67.1412},
        {"Surjani Town, Karachi",            25.0012, 67.0265},
        {"New Karachi, Karachi",             24.9798, 67.0625},
        {"New Karachi Sector 5, Karachi",    24.9825, 67.0658},
        {"Paposh Nagar, Karachi",            24.9125, 67.0325},
        {"Liaquatabad, Karachi",             24.9201, 67.0425},
        {"Lasbela, Karachi",                 24.9365, 66.9978},
        {"Shah Faisal Colony, Karachi",      24.9012, 67.1512},
        {"Landhi Industrial Area, Karachi",  24.8765, 67.1812},
        {"Korangi Industrial Area, Karachi", 24.8225, 67.1425},
        {"Bin Qasim Town, Karachi",          24.7925, 67.3601},
        {"Hawks Bay, Karachi",               24.8512, 66.9012},
        {"Sea View, Karachi",                24.7985, 66.9865},
        {"Boat Basin, Karachi",              24.8098, 67.0298},
        {"Do Talwar, Karachi",               24.8145, 67.0212},
        {"Seaview Apartments, Karachi",      24.8012, 66.9912},
        {"Zamzama, Karachi",                 24.8198, 67.0425},
        {"Khy-e-Ittehad, Karachi",           24.8125, 67.0512},
        {"Khy-e-Badar, Karachi",             24.8062, 67.0465},
        {"Khy-e-Bukhari, Karachi",           24.8178, 67.0398},
        {"Karachi Zoo, Karachi",             24.8765, 67.0365},
        {"Frere Hall, Karachi",              24.8598, 67.0265},
        {"National Museum, Karachi",         24.8645, 67.0201},
        {"Agha Khan Hospital, Karachi",      24.8912, 67.0812},
        {"Dow University, Karachi",          24.8601, 67.0698},
        {"NED University, Karachi",          24.9265, 67.1125},
        {"Karachi University, Karachi",      24.9412, 67.1198},
        {"IBA Karachi, Karachi",             24.8601, 67.0512},
        {"PAF Museum, Karachi",              24.8925, 67.1512},
        {"Expo Centre, Karachi",             24.8865, 67.0965},
        {"Dolmen Mall Clifton, Karachi",     24.8145, 67.0265},
        {"Dolmen Mall Tariq Road, Karachi",  24.8798, 67.0489},
        {"Lucky One Mall, Karachi",          24.9125, 67.0765},
        {"Forum Mall, Karachi",              24.8201, 67.0412},
        {"Ocean Mall, Karachi",              24.8178, 67.0312},
        {"Hyperstar Clifton, Karachi",       24.8112, 67.0225},
        {"Carrefour Tariq Road, Karachi",    24.8725, 67.0512},
        {"Mazar-e-Quaid, Karachi",           24.8745, 67.0325},
        {"Quaid House, Karachi",             24.8698, 67.0265},
        {"Karachi Press Club, Karachi",      24.8612, 67.0225},
        {"Stock Exchange, Karachi",          24.8601, 67.0198},
    };

    static List<GeoResult> search(String query) {
        String key = query.trim().toLowerCase();
        if (queryCache.containsKey(key)) return queryCache.get(key);

        List<GeoResult> results = new ArrayList<>();
        String q = key;
        // Search offline list first — instant
        for (Object[] loc : KARACHI_LOCS) {
            String name = ((String) loc[0]).toLowerCase();
            if (name.contains(q) || q.contains(name.split(",")[0].toLowerCase())) {
                results.add(new GeoResult((String) loc[0], (double) loc[1], (double) loc[2]));
                if (results.size() >= 6) break;
            }
        }

        // If no offline match, use LocationIQ (fast) as fallback
        if (results.isEmpty()) {
            try {
                String encoded = URLEncoder.encode(query + ", Karachi", "UTF-8");
                URL url = new URL("https://us1.locationiq.com/v1/search?key=pk.5e81192251f48568d5547ef01fa001f4" +
                        "&q=" + encoded + "&format=json&limit=5" +
                        "&viewbox=66.6,25.7,67.6,24.6&bounded=1");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestProperty("User-Agent", "RideGoApp/1.0");
                conn.setConnectTimeout(5000); conn.setReadTimeout(5000);
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                StringBuilder sb = new StringBuilder();
                String line; while ((line = br.readLine()) != null) sb.append(line);
                br.close();
                String json = sb.toString();
                String[] items = json.split("\\},\\{");
                for (String item : items) {
                    String name  = extractJson(item, "display_name");
                    String latS  = extractJson(item, "lat");
                    String lonS  = extractJson(item, "lon");
                    if (name != null && latS != null && lonS != null) {
                        String shortName = name.length() > 60 ? name.substring(0, 60) + "..." : name;
                        results.add(new GeoResult(shortName, Double.parseDouble(latS), Double.parseDouble(lonS)));
                    }
                }
            } catch (Exception ignored) {}
        }

        queryCache.put(key, results);
        return results;
    }

    private static String extractJson(String json, String key) {
        String search = "\"" + key + "\":\"";
        int idx = json.indexOf(search);
        if (idx < 0) return null;
        int start = idx + search.length();
        int end = json.indexOf("\"", start);
        if (end < 0) return null;
        return json.substring(start, end);
    }

    // Haversine distance in km
    static double distanceKm(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat/2)*Math.sin(dLat/2) +
                   Math.cos(Math.toRadians(lat1))*Math.cos(Math.toRadians(lat2))*
                   Math.sin(dLon/2)*Math.sin(dLon/2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }
}

// ── OSM Tile Map Panel ────────────────────────────────────────────
class OSMMapPanel extends JPanel {
    private double centerLat = 24.8607, centerLon = 67.0011; // default: Karachi
    private int zoom = 12;
    private double pickLat = Double.NaN, pickLon = Double.NaN;
    private double destLat = Double.NaN, destLon = Double.NaN;
    // Static cache shared across all instances — survives screen rebuilds
    private static final java.util.Map<String, BufferedImage> tileCache =
        java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<String, BufferedImage>(200, 0.75f, true) {
            protected boolean removeEldestEntry(java.util.Map.Entry<String, BufferedImage> e) { return size() > 200; }
        });

    OSMMapPanel() {
        setPreferredSize(new Dimension(500, 340));
        setMinimumSize(new Dimension(300, 240));
    }

    void setPickup(double lat, double lon) { pickLat = lat; pickLon = lon; autoFit(); }
    void setDest(double lat, double lon)   { destLat = lat; destLon = lon; autoFit(); }

    private void autoFit() {
        if (!Double.isNaN(pickLat) && !Double.isNaN(destLat)) {
            centerLat = (pickLat + destLat) / 2;
            centerLon = (pickLon + destLon) / 2;
            double dist = Geocoder.distanceKm(pickLat, pickLon, destLat, destLon);
            if      (dist > 500) zoom = 6;
            else if (dist > 200) zoom = 8;
            else if (dist > 100) zoom = 9;
            else if (dist > 50)  zoom = 10;
            else if (dist > 20)  zoom = 11;
            else if (dist > 8)   zoom = 12;
            else if (dist > 3)   zoom = 13;
            else                 zoom = 14;
        } else if (!Double.isNaN(pickLat)) {
            centerLat = pickLat; centerLon = pickLon; zoom = 14;
        } else if (!Double.isNaN(destLat)) {
            centerLat = destLat; centerLon = destLon; zoom = 14;
        }
        loadTilesAndRepaint();
    }

    private void loadTilesAndRepaint() {
        int[] tile = latLonToTile(centerLat, centerLon, zoom);
        // Check how many tiles are missing from cache
        java.util.List<int[]> missing = new java.util.ArrayList<>();
        for (int dx = -2; dx <= 2; dx++) for (int dy = -2; dy <= 2; dy++) {
            int tx = tile[0]+dx, ty = tile[1]+dy;
            int maxTile = 1 << zoom;
            int ntx = ((tx % maxTile) + maxTile) % maxTile;
            String key = zoom + "/" + ntx + "/" + ty;
            if (!tileCache.containsKey(key)) missing.add(new int[]{tx, ty});
        }
        if (missing.isEmpty()) {
            repaint(); // all cached — instant repaint
            return;
        }
        // Download only missing tiles in background
        new Thread(() -> {
            for (int[] t : missing) getTile(t[0], t[1], zoom);
            SwingUtilities.invokeLater(this::repaint);
        }).start();
        repaint(); // show what we have immediately
    }

    private int[] latLonToTile(double lat, double lon, int z) {
        int x = (int)((lon + 180.0) / 360.0 * (1 << z));
        double latRad = Math.toRadians(lat);
        int y = (int)((1 - Math.log(Math.tan(latRad) + 1/Math.cos(latRad)) / Math.PI) / 2 * (1 << z));
        return new int[]{x, y};
    }

    private double[] tileToLatLon(int tx, int ty, int z) {
        double n = Math.PI - 2*Math.PI*ty / (1 << z);
        double lat = Math.toDegrees(Math.atan(Math.sinh(n)));
        double lon = tx * 360.0 / (1 << z) - 180.0;
        return new double[]{lat, lon};
    }

    private Point latLonToPixel(double lat, double lon) {
        int w = getWidth() > 0 ? getWidth() : 500;
        int h = getHeight() > 0 ? getHeight() : 340;
        int[] centerTile = latLonToTile(centerLat, centerLon, zoom);
        double[] tileOrigin = tileToLatLon(centerTile[0], centerTile[1], zoom);
        double[] tileEnd    = tileToLatLon(centerTile[0]+1, centerTile[1]+1, zoom);
        double tileW = tileEnd[1] - tileOrigin[1];  // degrees lon per tile
        double tileH = tileOrigin[0] - tileEnd[0];  // degrees lat per tile
        double pxPerLon = 256.0 / tileW;
        double pxPerLat = 256.0 / tileH;
        int px = (int)(w/2 + (lon - centerLon) * pxPerLon);
        int py = (int)(h/2 - (lat - centerLat) * pxPerLat);
        return new Point(px, py);
    }

    private BufferedImage getTile(int tx, int ty, int z) {
        int maxTile = 1 << z;
        tx = ((tx % maxTile) + maxTile) % maxTile;
        if (ty < 0 || ty >= maxTile) return null;
        String key = z + "/" + tx + "/" + ty;
        if (tileCache.containsKey(key)) return tileCache.get(key);
        try {
            URL u = new URL("https://tile.openstreetmap.org/" + key + ".png");
            HttpURLConnection c = (HttpURLConnection) u.openConnection();
            c.setRequestProperty("User-Agent", "RideGoApp/1.0");
            c.setConnectTimeout(4000); c.setReadTimeout(6000);
            BufferedImage img = ImageIO.read(c.getInputStream());
            if (img != null) tileCache.put(key, img);
            return img;
        } catch (Exception e) { return null; }
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        g2.setColor(new Color(220, 230, 240));
        g2.fillRect(0, 0, w, h);

        // Draw only CACHED tiles — never block EDT with network calls
        int[] centerTile = latLonToTile(centerLat, centerLon, zoom);
        double[] tileTopLeft = tileToLatLon(centerTile[0], centerTile[1], zoom);
        double[] tileBottomRight = tileToLatLon(centerTile[0]+1, centerTile[1]+1, zoom);
        double tileW_deg = tileBottomRight[1] - tileTopLeft[1];
        double tileH_deg = tileTopLeft[0] - tileBottomRight[0];

        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                int tx = centerTile[0]+dx, ty = centerTile[1]+dy;
                int maxTile = 1 << zoom;
                int ntx = ((tx % maxTile) + maxTile) % maxTile;
                String key = zoom + "/" + ntx + "/" + ty;
                BufferedImage tile = tileCache.get(key); // cache only, no network
                if (tile != null) {
                    double tileLon = tileTopLeft[1] + dx * tileW_deg;
                    double tileLat = tileTopLeft[0] - dy * tileH_deg;
                    Point p = latLonToPixel(tileLat, tileLon);
                    g2.drawImage(tile, p.x, p.y, 256, 256, null);
                }
            }
        }

        // Draw route line
        if (!Double.isNaN(pickLat) && !Double.isNaN(destLat)) {
            Point p1 = latLonToPixel(pickLat, pickLon);
            Point p2 = latLonToPixel(destLat, destLon);
            g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    10, new float[]{10, 6}, 0));
            g2.setColor(C.PRIMARY);
            g2.drawLine(p1.x, p1.y, p2.x, p2.y);
        }

        // Draw pickup marker (green)
        if (!Double.isNaN(pickLat)) {
            Point p = latLonToPixel(pickLat, pickLon);
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(C.GREEN);
            g2.fillOval(p.x-10, p.y-10, 20, 20);
            g2.setColor(Color.WHITE);
            g2.fillOval(p.x-5, p.y-5, 10, 10);
            g2.setColor(C.GREEN);
            g2.drawOval(p.x-10, p.y-10, 20, 20);
        }
        // Draw dest marker (red)
        if (!Double.isNaN(destLat)) {
            Point p = latLonToPixel(destLat, destLon);
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(C.RED);
            g2.fillOval(p.x-10, p.y-10, 20, 20);
            g2.setColor(Color.WHITE);
            g2.fillOval(p.x-5, p.y-5, 10, 10);
            g2.setColor(C.RED);
            g2.drawOval(p.x-10, p.y-10, 20, 20);
        }

        // Attribution
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        g2.setColor(new Color(0,0,0,120));
        String attr = "© OpenStreetMap contributors";
        g2.drawString(attr, w - g2.getFontMetrics().stringWidth(attr) - 4, h - 4);
    }
}

// ── Location Search Field with Dropdown ───────────────────────────
class LocationSearchField extends JPanel {
    private JTextField field;
    private JPopupMenu popup;
    private GeoResult selected;
    private Runnable onSelect;

    LocationSearchField(String placeholder) {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Search button
        JButton searchBtn = new JButton("🔍");
        searchBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchBtn.setOpaque(true);
        searchBtn.setBackground(C.PRIMARY);
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setBorderPainted(false);
        searchBtn.setFocusPainted(false);
        searchBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        searchBtn.setPreferredSize(new Dimension(42, 42));

        field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C.BORDER, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        field.setBackground(Color.WHITE);
        field.setToolTipText(placeholder);
        add(field, BorderLayout.CENTER);
        add(searchBtn, BorderLayout.EAST);

        popup = new JPopupMenu();
        popup.setBorder(BorderFactory.createLineBorder(C.BORDER, 1));

        // Search on Enter key
        field.addActionListener(e -> doSearch());
        // Search on button click
        searchBtn.addActionListener(e -> doSearch());
    }

    private void doSearch() {
        String q = field.getText().trim();
        if (q.length() < 2) return;
        field.setEnabled(false);
        field.setText("Searching...");
        new Thread(() -> {
            List<GeoResult> results = Geocoder.search(q);
            SwingUtilities.invokeLater(() -> {
                field.setEnabled(true);
                field.setText(q);
                popup.removeAll();
                if (results.isEmpty()) {
                    JMenuItem none = new JMenuItem("No results found in Karachi");
                    none.setEnabled(false);
                    popup.add(none);
                    popup.show(field, 0, field.getHeight());
                    return;
                }
                for (GeoResult r : results) {
                    JMenuItem item = new JMenuItem("<html>" + r.displayName + "</html>");
                    item.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                    item.addActionListener(ev -> {
                        selected = r;
                        field.setText(r.displayName);
                        popup.setVisible(false);
                        if (onSelect != null) onSelect.run();
                    });
                    popup.add(item);
                }
                popup.show(field, 0, field.getHeight());
            });
        }).start();
    }

    void setOnSelect(Runnable r) { this.onSelect = r; }
    GeoResult getSelected() { return selected; }
    String getText() { return field.getText().trim(); }
    JTextField getField() { return field; }
    public void setMaximumSize(Dimension d) { super.setMaximumSize(d); }
}

// ── Book Ride Screen ──────────────────────────────────────────────
class BookRideScreen extends JPanel {
    BookRideScreen(MainFrame frame) {
        setBackground(C.BG);
        setLayout(new BorderLayout());
        add(new NavBar(frame, "Book Ride"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(20, 0));
        content.setBackground(C.BG);
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        // ── Left: Form ──
        JPanel left = U.card();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(420, 0));

        JLabel formTitle = U.h2("Book Your Ride");
        formTitle.setAlignmentX(LEFT_ALIGNMENT);
        left.add(formTitle);
        left.add(Box.createVerticalStrut(4));
        JLabel formSub = U.gray("Search your pickup and destination on the map");
        formSub.setAlignmentX(LEFT_ALIGNMENT);
        left.add(formSub);
        left.add(Box.createVerticalStrut(12));
        left.add(U.sep());
        left.add(Box.createVerticalStrut(18));

        // Pickup with green dot
        JPanel pickupRow = new JPanel(new BorderLayout(8, 0));
        pickupRow.setBackground(C.WHITE);
        pickupRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        pickupRow.setAlignmentX(LEFT_ALIGNMENT);
        JPanel greenDot = new JPanel() {
            { setPreferredSize(new Dimension(14,14)); setOpaque(false); }
            protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C.GREEN); g2.fillOval(0,0,13,13);
            }
        };
        pickupRow.add(greenDot, BorderLayout.WEST);
        pickupRow.add(U.fieldLabel("Pickup Location"), BorderLayout.CENTER);
        left.add(pickupRow);
        left.add(Box.createVerticalStrut(6));

        LocationSearchField pickupF = new LocationSearchField("Search pickup location...");
        pickupF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        pickupF.setAlignmentX(LEFT_ALIGNMENT);
        left.add(pickupF);
        left.add(Box.createVerticalStrut(14));

        // Destination with red dot
        JPanel destRow = new JPanel(new BorderLayout(8, 0));
        destRow.setBackground(C.WHITE);
        destRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        destRow.setAlignmentX(LEFT_ALIGNMENT);
        JPanel redDot = new JPanel() {
            { setPreferredSize(new Dimension(14,14)); setOpaque(false); }
            protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(C.RED); g2.fillOval(0,0,13,13);
            }
        };
        destRow.add(redDot, BorderLayout.WEST);
        destRow.add(U.fieldLabel("Drop Off Location"), BorderLayout.CENTER);
        left.add(destRow);
        left.add(Box.createVerticalStrut(6));

        LocationSearchField destF = new LocationSearchField("Search destination...");
        destF.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        destF.setAlignmentX(LEFT_ALIGNMENT);
        left.add(destF);
        left.add(Box.createVerticalStrut(14));

        // Distance (read-only, auto-calculated)
        left.add(U.fieldLabel("Distance (km)"));
        left.add(Box.createVerticalStrut(6));
        JTextField distDisplay = new JTextField("-- km");
        distDisplay.setFont(new Font("Segoe UI", Font.BOLD, 14));
        distDisplay.setForeground(C.PRIMARY);
        distDisplay.setBackground(C.BLUE_LIGHT);
        distDisplay.setEditable(false);
        distDisplay.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C.PRIMARY_LIGHT, 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        distDisplay.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        distDisplay.setAlignmentX(LEFT_ALIGNMENT);
        left.add(distDisplay);
        left.add(Box.createVerticalStrut(8));

        // Fare display
        left.add(U.fieldLabel("Estimated Fare (PKR 100/km)"));
        left.add(Box.createVerticalStrut(6));
        JTextField fareDisplay = new JTextField("-- PKR");
        fareDisplay.setFont(new Font("Segoe UI", Font.BOLD, 16));
        fareDisplay.setForeground(C.GREEN);
        fareDisplay.setBackground(C.GREEN_LIGHT);
        fareDisplay.setEditable(false);
        fareDisplay.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(134,239,172), 1),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        fareDisplay.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        fareDisplay.setAlignmentX(LEFT_ALIGNMENT);
        left.add(fareDisplay);
        left.add(Box.createVerticalStrut(22));

        JButton bookBtn = U.primaryBtn("Book Ride Now");
        bookBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        bookBtn.setAlignmentX(LEFT_ALIGNMENT);
        left.add(bookBtn);
        left.add(Box.createVerticalStrut(10));

        // Status label
        JLabel statusLbl = new JLabel(" ");
        statusLbl.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        statusLbl.setForeground(C.GRAY);
        statusLbl.setAlignmentX(LEFT_ALIGNMENT);
        left.add(statusLbl);

        // ── Right: OSM Map ──
        JPanel right = new JPanel(new BorderLayout(0, 12));
        right.setBackground(C.BG);

        JPanel mapCard = U.card();
        mapCard.setLayout(new BorderLayout(0, 8));

        JLabel mapTitle = U.h2("Live Map");
        mapCard.add(mapTitle, BorderLayout.NORTH);

        OSMMapPanel mapPanel = new OSMMapPanel();
        mapPanel.setBorder(BorderFactory.createLineBorder(C.BORDER, 1));
        mapCard.add(mapPanel, BorderLayout.CENTER);

        right.add(mapCard, BorderLayout.CENTER);

        // ── Summary Card below map ──
        JPanel summaryCard = U.card();
        summaryCard.setLayout(new BoxLayout(summaryCard, BoxLayout.Y_AXIS));
        summaryCard.setAlignmentX(LEFT_ALIGNMENT);

        JLabel summaryTitle = U.h2("Ride Summary");
        summaryTitle.setAlignmentX(LEFT_ALIGNMENT);
        summaryCard.add(summaryTitle);
        summaryCard.add(Box.createVerticalStrut(10));

        JPanel driverRow = new JPanel(new BorderLayout(12, 0));
        driverRow.setBackground(C.WHITE);
        driverRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        driverRow.setAlignmentX(LEFT_ALIGNMENT);
        AvatarPanel driverAv = new AvatarPanel("A", C.PRIMARY, C.WHITE, 48);
        JPanel driverInfo = new JPanel();
        driverInfo.setBackground(C.WHITE);
        driverInfo.setLayout(new BoxLayout(driverInfo, BoxLayout.Y_AXIS));
        JLabel driverNameLbl = U.gray("Driver Assigned");
        JLabel driverName = U.lbl("--", 15, true);
        driverInfo.add(driverNameLbl); driverInfo.add(driverName);
        JPanel driverRight = new JPanel(new GridBagLayout());
        driverRight.setBackground(C.WHITE);
        StarRating stars = new StarRating(4.8);
        stars.setPreferredSize(new Dimension(100, 20));
        driverRight.add(stars);
        driverRow.add(driverAv, BorderLayout.WEST);
        driverRow.add(driverInfo, BorderLayout.CENTER);
        driverRow.add(driverRight, BorderLayout.EAST);
        summaryCard.add(driverRow);
        summaryCard.add(Box.createVerticalStrut(10));
        summaryCard.add(U.sep());
        summaryCard.add(Box.createVerticalStrut(8));

        String[] rowLabels = {"Fare", "Distance", "Status"};
        JLabel fareVal   = U.lbl("--", 15, true); fareVal.setForeground(C.GREEN);
        JLabel distVal   = U.lbl("--", 15, true);
        JLabel statusVal = new JLabel("--");
        statusVal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statusVal.setForeground(C.GRAY);
        JLabel[] vals = {fareVal, distVal, statusVal};

        for (int i = 0; i < rowLabels.length; i++) {
            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(C.WHITE);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            row.setAlignmentX(LEFT_ALIGNMENT);
            row.add(U.gray(rowLabels[i]), BorderLayout.WEST);
            row.add(vals[i], BorderLayout.EAST);
            summaryCard.add(row);
            if (i < rowLabels.length - 1) summaryCard.add(Box.createVerticalStrut(6));
        }

        right.add(summaryCard, BorderLayout.SOUTH);

        // ── Auto-calculate when both locations selected ──
        final double[] pickCoords = {Double.NaN, Double.NaN};
        final double[] destCoords = {Double.NaN, Double.NaN};

        Runnable calcFare = () -> {
            if (!Double.isNaN(pickCoords[0]) && !Double.isNaN(destCoords[0])) {
                double dist = Geocoder.distanceKm(pickCoords[0], pickCoords[1], destCoords[0], destCoords[1]);
                double fare = Math.ceil(dist) * 100;
                String distStr = String.format("%.2f km", dist);
                String fareStr = "PKR " + (int) fare;
                SwingUtilities.invokeLater(() -> {
                    distDisplay.setText(distStr);
                    fareDisplay.setText(fareStr);
                    statusLbl.setText("Route calculated — " + distStr);
                    mapPanel.setPickup(pickCoords[0], pickCoords[1]);
                    mapPanel.setDest(destCoords[0], destCoords[1]);
                    mapPanel.repaint();
                });
            }
        };

        pickupF.setOnSelect(() -> {
            GeoResult r = pickupF.getSelected();
            if (r != null) {
                pickCoords[0] = r.lat; pickCoords[1] = r.lon;
                mapPanel.setPickup(r.lat, r.lon);
                statusLbl.setText("Pickup set: " + r.displayName.substring(0, Math.min(40, r.displayName.length())));
                calcFare.run();
            }
        });

        destF.setOnSelect(() -> {
            GeoResult r = destF.getSelected();
            if (r != null) {
                destCoords[0] = r.lat; destCoords[1] = r.lon;
                mapPanel.setDest(r.lat, r.lon);
                statusLbl.setText("Destination set: " + r.displayName.substring(0, Math.min(40, r.displayName.length())));
                calcFare.run();
            }
        });

        // Book button
        String[] drivers = {"Ali Khan", "Ahmed Raza", "Bilal Ahmed", "Usman Malik", "Hamza Sheikh"};
        Random rand = new Random();
        bookBtn.addActionListener(e -> {
            if (Double.isNaN(pickCoords[0]) || Double.isNaN(destCoords[0])) {
                JOptionPane.showMessageDialog(frame,
                    "Please search and select both pickup and destination from the dropdown.",
                    "Missing Locations", JOptionPane.WARNING_MESSAGE);
                return;
            }
            double dist = Geocoder.distanceKm(pickCoords[0], pickCoords[1], destCoords[0], destCoords[1]);
            double fare = Math.ceil(dist) * 100;
            String driver = drivers[rand.nextInt(drivers.length)];
            String distStr = String.format("%.2f km", dist);
            String fareStr = "PKR " + (int) fare;
            String pickupName = pickupF.getSelected() != null ? pickupF.getSelected().displayName : pickupF.getText();
            String dropName   = destF.getSelected()   != null ? destF.getSelected().displayName   : destF.getText();

            driverName.setText(driver);
            fareVal.setText(fareStr);
            distVal.setText(distStr);
            statusVal.setText("Confirmed ✓");
            statusVal.setForeground(C.GREEN);
            summaryCard.revalidate(); summaryCard.repaint();

            // Save to global ride history
            java.time.LocalDate today = java.time.LocalDate.now();
            String dateStr = today.getDayOfMonth() + " " +
                today.getMonth().getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.ENGLISH) +
                " " + today.getYear();
            MainFrame.RideEntry entry = new MainFrame.RideEntry(
                frame.nextRideId++, frame.loggedInUser, pickupName, dropName,
                fareStr, distStr, driver, "Completed", dateStr);
            frame.rideHistory.add(0, entry);
            // Save to SQLite DB
            DB.saveRide(frame.loggedInUsername, pickupName, dropName,
                fareStr, distStr, driver, "Completed", dateStr);

            JOptionPane.showMessageDialog(frame,
                "<html><b>Ride Booked!</b><br>Driver: " + driver +
                "<br>Distance: " + distStr +
                "<br>Fare: " + fareStr + "</html>",
                "Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);
        });

        content.add(left, BorderLayout.WEST);
        content.add(right, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }
}

// ── Ride History Screen ───────────────────────────────────────────
class HistoryScreen extends JPanel {
    HistoryScreen(MainFrame frame) {
        setBackground(C.BG);
        setLayout(new BorderLayout());
        add(new NavBar(frame, "Ride History"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setBackground(C.BG);
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        // Header row
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(C.BG);
        JLabel heading = U.h1("Ride History");
        header.add(heading, BorderLayout.WEST);
        JLabel count = new JLabel(frame.rideHistory.size() + " rides found");
        count.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        count.setForeground(C.GRAY);
        header.add(count, BorderLayout.EAST);
        content.add(header, BorderLayout.NORTH);

        // Stats row — calculated from actual data
        int totalRides = frame.rideHistory.size();
        int completed  = 0, cancelled = 0, totalSpent = 0;
        for (MainFrame.RideEntry r : frame.rideHistory) {
            if (r.status.equals("Completed"))  completed++;
            else if (r.status.equals("Cancelled")) cancelled++;
            try { totalSpent += Integer.parseInt(r.fare.replace("PKR ", "").trim()); } catch (Exception ignored) {}
        }

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 12, 0));
        statsRow.setBackground(C.BG);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        statsRow.setPreferredSize(new Dimension(0, 80));

        Object[][] statCards = {
            {String.valueOf(totalRides), "Total Rides", C.PRIMARY},
            {"PKR " + totalSpent,        "Total Spent", C.GREEN},
            {String.valueOf(completed),  "Completed",   new Color(16,185,129)},
            {String.valueOf(cancelled),  "Cancelled",   C.RED}
        };
        for (Object[] sc : statCards) {
            statsRow.add(new StatCard((String)sc[0], (String)sc[1], (Color)sc[2]));
        }
        content.add(statsRow, BorderLayout.CENTER);

        // Table — built from actual ride history
        String[] cols = {"ID", "Passenger", "Pickup", "Drop Off", "Fare (PKR)", "Driver", "Status", "Date"};
        Object[][] data = new Object[frame.rideHistory.size()][8];
        for (int i = 0; i < frame.rideHistory.size(); i++) {
            MainFrame.RideEntry r = frame.rideHistory.get(i);
            String sp = r.pickup.length()  > 30 ? r.pickup.substring(0, 30)  + "..." : r.pickup;
            String sd = r.dropoff.length() > 30 ? r.dropoff.substring(0, 30) + "..." : r.dropoff;
            data[i] = new Object[]{r.id, r.passenger, sp, sd, r.fare, r.driver, r.status, r.date};
        }

        DefaultTableModel model = new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setBackground(C.WHITE);
        table.setSelectionBackground(C.BLUE_LIGHT);
        table.setSelectionForeground(C.DARK);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(C.BG);
        table.getTableHeader().setForeground(C.GRAY);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, C.BORDER));

        // Alternate row renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int r, int c) {
                Component comp = super.getTableCellRendererComponent(t, val, sel, foc, r, c);
                if (!sel) comp.setBackground(r % 2 == 0 ? C.WHITE : new Color(248, 250, 252));
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setFont(new Font("Segoe UI", Font.PLAIN, 13));
                return comp;
            }
        });

        // Status badge renderer
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int r, int c) {
                String s = val.toString();
                Color bg, fg;
                if (s.equals("Completed"))      { bg = C.GREEN_LIGHT;  fg = C.GREEN; }
                else if (s.equals("Ongoing"))   { bg = C.ORANGE_LIGHT; fg = C.ORANGE; }
                else                            { bg = C.RED_LIGHT;    fg = C.RED; }
                Badge badge = new Badge(s, bg, fg);
                badge.setOpaque(false);
                JPanel wrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 6));
                wrap.setBackground(r % 2 == 0 ? C.WHITE : new Color(248, 250, 252));
                wrap.add(badge);
                return wrap;
            }
        });

        // Column widths
        int[] widths = {50, 110, 130, 130, 90, 110, 100, 110};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(C.BORDER, 1));
        tableScroll.getViewport().setBackground(C.WHITE);
        tableScroll.setPreferredSize(new Dimension(0, 260));

        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setBackground(C.BG);
        tableWrap.add(tableScroll, BorderLayout.CENTER);
        content.add(tableWrap, BorderLayout.SOUTH);

        add(content, BorderLayout.CENTER);
    }
}

// ── Profile Screen ────────────────────────────────────────────────
class ProfileScreen extends JPanel {
    ProfileScreen(MainFrame frame) {
        setBackground(C.BG);
        setLayout(new BorderLayout());
        add(new NavBar(frame, "Profile"), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(24, 0));
        content.setBackground(C.BG);
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));

        // ── Left: User Card ──
        JPanel left = U.card();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(300, 0));

        JLabel profileTitle = U.h2("My Profile");
        profileTitle.setAlignmentX(LEFT_ALIGNMENT);
        left.add(profileTitle);
        left.add(Box.createVerticalStrut(20));

        // Large avatar
        String initials = frame.loggedInUser.length() > 0
            ? String.valueOf(frame.loggedInUser.charAt(0)).toUpperCase() : "U";
        AvatarPanel bigAv = new AvatarPanel(initials, C.PRIMARY, C.WHITE, 80);
        bigAv.setAlignmentX(CENTER_ALIGNMENT);
        left.add(bigAv);
        left.add(Box.createVerticalStrut(12));

        JLabel nameLabel = U.lbl(frame.loggedInUser, 20, true);
        nameLabel.setAlignmentX(CENTER_ALIGNMENT);
        left.add(nameLabel);
        left.add(Box.createVerticalStrut(4));

        String email = frame.loggedInUser.toLowerCase().replace(" ", ".") + "@ridego.com";
        JLabel emailLabel = U.gray(email);
        emailLabel.setAlignmentX(CENTER_ALIGNMENT);
        left.add(emailLabel);
        left.add(Box.createVerticalStrut(4));

        JLabel phoneLabel = U.gray("+92 300 1234567");
        phoneLabel.setAlignmentX(CENTER_ALIGNMENT);
        left.add(phoneLabel);
        left.add(Box.createVerticalStrut(16));

        // Star rating
        JPanel ratingRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        ratingRow.setBackground(C.WHITE);
        ratingRow.setAlignmentX(CENTER_ALIGNMENT);
        StarRating sr = new StarRating(4.7);
        sr.setPreferredSize(new Dimension(100, 20));
        ratingRow.add(sr);
        JLabel ratingNum = U.lbl("4.7", 13, true);
        ratingNum.setForeground(C.STAR_YELLOW);
        ratingRow.add(ratingNum);
        left.add(ratingRow);
        left.add(Box.createVerticalStrut(16));
        left.add(U.sep());
        left.add(Box.createVerticalStrut(14));

        // Stats row
        JPanel stats = new JPanel(new GridLayout(1, 3, 8, 0));
        stats.setBackground(C.WHITE);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        stats.setAlignmentX(LEFT_ALIGNMENT);
        stats.add(new StatCard("24",    "Total Rides", C.PRIMARY));
        stats.add(new StatCard("4.7",   "Rating",      C.STAR_YELLOW));
        stats.add(new StatCard("5,450", "PKR Spent",   C.GREEN));
        left.add(stats);
        left.add(Box.createVerticalStrut(16));
        left.add(U.sep());
        left.add(Box.createVerticalStrut(14));

        // Car illustration in profile
        CarIllustration profileCar = new CarIllustration(C.PRIMARY);
        profileCar.setAlignmentX(CENTER_ALIGNMENT);
        profileCar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        left.add(profileCar);
        left.add(Box.createVerticalStrut(14));

        // Logout button
        JButton logoutBtn = new JButton("  Logout");
        logoutBtn.setBackground(C.RED_LIGHT);
        logoutBtn.setForeground(C.RED);
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        logoutBtn.setFocusPainted(false); logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        logoutBtn.setAlignmentX(LEFT_ALIGNMENT);
        logoutBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { logoutBtn.setBackground(new Color(252,165,165)); }
            public void mouseExited(MouseEvent e)  { logoutBtn.setBackground(C.RED_LIGHT); }
        });
        logoutBtn.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(frame,
                "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) frame.show("login");
        });
        left.add(logoutBtn);

        // ── Right: Account Settings ──
        JPanel right = U.card();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        JLabel settingsTitle = U.h2("Account Settings");
        settingsTitle.setAlignmentX(LEFT_ALIGNMENT);
        right.add(settingsTitle);
        right.add(Box.createVerticalStrut(20));

        // Info rows with icons
        Object[][] infoRows = {
            {"Total Rides",  "24",                  C.PRIMARY},
            {"Member Since", "May 2024",             C.GREEN},
            {"Phone",        "+92 300 1234567",      C.ORANGE},
            {"Email",        email,                  C.PRIMARY},
            {"City",         "Lahore, Pakistan",     C.GRAY},
        };
        for (Object[] row : infoRows) {
            JPanel rowPanel = new JPanel(new BorderLayout(10, 0));
            rowPanel.setBackground(C.WHITE);
            rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            rowPanel.setAlignmentX(LEFT_ALIGNMENT);
            rowPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
            // Colored dot
            final Color dotCol = (Color) row[2];
            JPanel dot = new JPanel() {
                { setPreferredSize(new Dimension(10,10)); setOpaque(false); }
                protected void paintComponent(Graphics g) {
                    Graphics2D g2=(Graphics2D)g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(dotCol); g2.fillOval(0,2,9,9);
                }
            };
            JLabel key = U.gray((String)row[0]);
            JLabel val = U.lbl((String)row[1], 13, true);
            JPanel keyRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            keyRow.setBackground(C.WHITE);
            keyRow.add(dot); keyRow.add(key);
            rowPanel.add(keyRow, BorderLayout.WEST);
            rowPanel.add(val, BorderLayout.EAST);
            right.add(rowPanel);
            JSeparator rs = new JSeparator();
            rs.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
            rs.setForeground(C.BORDER);
            rs.setAlignmentX(LEFT_ALIGNMENT);
            right.add(rs);
        }
        right.add(Box.createVerticalStrut(16));

        // Settings action items
        String[] settingItems = {"Edit Profile", "Change Password", "Notification Settings", "Privacy Settings"};
        for (String item : settingItems) {
            JPanel settingRow = new JPanel(new BorderLayout());
            settingRow.setBackground(C.WHITE);
            settingRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            settingRow.setAlignmentX(LEFT_ALIGNMENT);
            settingRow.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, C.BORDER),
                BorderFactory.createEmptyBorder(10, 4, 10, 4)));
            settingRow.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            JLabel itemLbl = U.lbl(item, 14, false);
            JLabel arrow = U.lbl(">", 16, true);
            arrow.setForeground(C.GRAY);
            settingRow.add(itemLbl, BorderLayout.WEST);
            settingRow.add(arrow, BorderLayout.EAST);
            settingRow.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { settingRow.setBackground(C.BLUE_LIGHT); itemLbl.setForeground(C.PRIMARY); }
                public void mouseExited(MouseEvent e)  { settingRow.setBackground(C.WHITE); itemLbl.setForeground(C.DARK); }
            });
            right.add(settingRow);
        }

        content.add(left, BorderLayout.WEST);
        content.add(right, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }
}

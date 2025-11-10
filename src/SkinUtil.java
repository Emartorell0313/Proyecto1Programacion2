import javax.swing.*;
import java.awt.*;

public final class SkinUtil {
    private SkinUtil() {}

    private static boolean translucencyOk() {
        try {
            GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
            return gd.isWindowTranslucencySupported(GraphicsDevice.WindowTranslucency.TRANSLUCENT);
        } catch (Throwable t) { return false; }
    }

    public static void fadeIn(Window w) {
        if (!translucencyOk()) { w.setVisible(true); return; }
        try { w.setOpacity(0f); } catch (Throwable ignored) {}
        Timer t = new Timer(12, null);
        t.addActionListener(e -> {
            float o;
            try { o = w.getOpacity(); } catch (Throwable ex) { w.setVisible(true); ((Timer)e.getSource()).stop(); return; }
            o += 0.06f;
            if (o >= 1f) { try { w.setOpacity(1f);} catch (Throwable ignored) {} ((Timer)e.getSource()).stop(); }
            else { try { w.setOpacity(o);} catch (Throwable ignored) {} }
        });
        t.start();
        w.setVisible(true);
    }

    public static void fadeOut(Window w, Runnable after) {
        if (!translucencyOk()) { if (after!=null) after.run(); return; }
        Timer t = new Timer(12, null);
        t.addActionListener(e -> {
            float o;
            try { o = w.getOpacity(); } catch (Throwable ex) { ((Timer)e.getSource()).stop(); if (after!=null) after.run(); return; }
            o -= 0.06f;
            if (o <= 0f) {
                try { w.setOpacity(0f);} catch (Throwable ignored) {}
                ((Timer)e.getSource()).stop();
                if (after!=null) after.run();
            } else { try { w.setOpacity(o);} catch (Throwable ignored) {} }
        });
        try { w.setOpacity(1f);} catch (Throwable ignored) {}
        t.start();
    }

    public static void makeFullscreen(JFrame f) {
        f.setUndecorated(true);
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setBackground(new Color(0,0,0,0));
        f.setLocationRelativeTo(null);
    }

    public static JPanel backgroundPanel(Image bg, Color tint) {
        return new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2.drawImage(bg, 0, 0, getWidth(), getHeight(), null);
                if (tint != null) { g2.setColor(tint); g2.fillRect(0,0,getWidth(),getHeight()); }
                g2.dispose();
            }
        };
    }

    public static JPanel glassBox() {
        return new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight(), arc = 28;
                g2.setColor(new Color(100,0,35,180));
                g2.fillRoundRect(0,0,w-1,h-1,arc,arc);
                g2.setStroke(new BasicStroke(2.2f));
                g2.setColor(new Color(255,80,150,140));
                g2.drawRoundRect(0,0,w-1,h-1,arc,arc);
                g2.dispose();
                super.paintComponent(g);
            }
        };
    }

    public static JButton fantasyButton(String text) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight(), arc = 18;
                Color base = new Color(160,0,40), top = base, bot = base.darker();
                ButtonModel m = getModel();
                if (m.isArmed() && m.isPressed()) { top = top.darker(); bot = bot.darker(); }
                else if (m.isRollover()) { top = top.brighter(); }
                g2.setPaint(new GradientPaint(0,0,top,0,h,bot));
                g2.fillRoundRect(0,0,w-1,h-1,arc,arc);
                g2.setColor(new Color(255,180,220,160));
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawRoundRect(0,0,w-1,h-1,arc,arc);
                FontMetrics fm = g2.getFontMetrics(getFont());
                int tx = (w - fm.stringWidth(getText()))/2;
                int ty = (h - fm.getHeight())/2 + fm.getAscent();
                g2.setColor(new Color(230,200,220));
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        b.setForeground(new Color(250,240,245));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setOpaque(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFont(new Font("Serif", Font.BOLD, 18));
        return b;
    }

    public static void skinFrameWithWallpaper(JFrame frame, String resourcePath, JPanel centerContent, Dimension boxSize) {
        Image bg = new ImageIcon(frame.getClass().getResource(resourcePath)).getImage();
        JPanel bgPanel = backgroundPanel(bg, new Color(10,0,10,160));
        bgPanel.setLayout(null);
        frame.setContentPane(bgPanel);

        JPanel glass = glassBox();
        glass.setOpaque(false);
        glass.setLayout(null);
        int cw = boxSize.width, ch = boxSize.height;
        glass.setBounds((frame.getWidth()-cw)/2, (frame.getHeight()-ch)/2, cw, ch);
        bgPanel.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                int w = bgPanel.getWidth(), h = bgPanel.getHeight();
                glass.setBounds((w-cw)/2, (h-ch)/2, cw, ch);
            }
        });
        bgPanel.add(glass);

        centerContent.setOpaque(false);
        centerContent.setBounds(0,0,cw,ch);
        glass.add(centerContent);
    }

    public static void applySkinToFrame(JFrame frame, String resourcePath, Dimension boxSize) {
        Container old = frame.getContentPane();
        if (!(old instanceof JComponent)) return;

        Image bg = new ImageIcon(frame.getClass().getResource(resourcePath)).getImage();
        JPanel bgPanel = backgroundPanel(bg, new Color(10,0,10,160));
        bgPanel.setLayout(null);
        frame.setContentPane(bgPanel);

        JPanel glass = glassBox();
        glass.setOpaque(false);
        glass.setLayout(null);
        int cw = boxSize.width, ch = boxSize.height;
        glass.setBounds((frame.getWidth()-cw)/2, (frame.getHeight()-ch)/2, cw, ch);
        bgPanel.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent e) {
                int w = bgPanel.getWidth(), h = bgPanel.getHeight();
                glass.setBounds((w-cw)/2, (h-ch)/2, cw, ch);
            }
        });
        bgPanel.add(glass);

        ((JComponent)old).setOpaque(false);
        old.setBounds(0,0,cw,ch);
        glass.add(old);
        frame.validate();
    }
}

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class Ruleta extends JDialog {
    private String seleccion;
    private final String[] segmentos = {"Vampiro","Hombre Lobo","Muerte","Vampiro","Hombre Lobo","Muerte"};
    private final String[] tiposPermitidos;
    private JPanel panelRuleta;
    private JButton btnGirar;
    private boolean girando;
    private Timer timer;
    private double angulo;
    private double anguloFinal;
    private int indiceElegido = -1;

    private final Image imgVampiro    = load("Imagenes/countorlok.jpeg");
    private final Image imgHombreLobo = load("Imagenes/hombrelobo.jpg");
    private final Image imgMuerte     = load("Imagenes/lamuerte.jpeg");

    public static String mostrar(JFrame owner, String[] tiposPermitidos) {
        Ruleta d = new Ruleta(owner, tiposPermitidos);
        if (tiposPermitidos == null || tiposPermitidos.length == 0) {
            JOptionPane.showMessageDialog(owner, "No hay piezas disponibles para este jugador.");
            d.seleccion = null;
            return null;
        }
        d.setVisible(true);
        return d.seleccion;
    }

    public Ruleta(JFrame owner, String[] tiposPermitidos) {
        super(owner, "Ruleta", true);
        this.tiposPermitidos = tiposPermitidos;
        setSize(520, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

        panelRuleta = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                int size = Math.min(getWidth(), getHeight()) - 32;
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;

                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                double seg = 360.0 / segmentos.length;
                double start = angulo;

                for (int i = 0; i < segmentos.length; i++) {
                    g2.setColor(i % 2 == 0 ? new Color(180, 0, 60) : new Color(120, 0, 40));
                    g2.fillArc(x, y, size, size, (int) start, (int) seg);
                    start += seg;
                }

                int cx = getWidth() / 2;
                int cy = getHeight() / 2;
                
                double rBase = size / 2.0;
                int sImg = (int) (rBase * 0.40);  
                double rImg = rBase * 0.50;       
                double rText = rBase * 0.75;       

                for (int i = 0; i < segmentos.length; i++) {
                    double segmentAngle = 360.0 / segmentos.length;
                    double centerDeg = angulo + i * segmentAngle + segmentAngle / 2.0;
                    double cr = Math.toRadians(centerDeg);

                    Image img = segmentos[i].equals("Vampiro") ? imgVampiro
                            : segmentos[i].equals("Hombre Lobo") ? imgHombreLobo : imgMuerte;

                    int ix = cx + (int) (rImg * Math.cos(cr)) - sImg / 2;
                    int iy = cy - (int) (rImg * Math.sin(cr)) - sImg / 2;

                    if (img != null) {
                        Shape old = g2.getClip();
                        g2.setClip(new java.awt.geom.Ellipse2D.Double(ix, iy, sImg, sImg));
                        g2.drawImage(img, ix, iy, sImg, sImg, null);
                        g2.setClip(old);
                    }

                    g2.setColor(new Color(255, 255, 255, 140));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawOval(ix, iy, sImg, sImg);

                    g2.setFont(new Font("Serif", Font.BOLD, (int) (size * 0.040)));
                    g2.setColor(Color.WHITE);
                    String text = segmentos[i];
                    
                    int tx = cx + (int) (rText * Math.cos(cr));
                    int ty = cy - (int) (rText * Math.sin(cr));
                    drawCenteredString(g2, text, tx, ty);
                }

                if (!girando && indiceElegido >= 0) {
                    g2.setColor(new Color(255, 255, 255, 90));
                    g2.setStroke(new BasicStroke(6f));
                    int sa = (int) ((angulo + indiceElegido * (360.0 / segmentos.length)) % 360);
                    g2.drawArc(x + 6, y + 6, size - 12, size - 12, sa, (int) (360.0 / segmentos.length));
                    g2.setColor(new Color(255, 255, 255, 140));
                    g2.setStroke(new BasicStroke(2f));
                    g2.drawArc(x + 2, y + 2, size - 4, size - 4, sa, (int) (360.0 / segmentos.length));
                }

                g2.setColor(Color.YELLOW);
                int top = y - 10;
                g2.fillPolygon(new int[]{cx - 10, cx + 10, cx}, new int[]{top, top, top + 20}, 3);
            }
        };
        panelRuleta.setOpaque(false);
        add(panelRuleta, BorderLayout.CENTER);

        btnGirar = new JButton("GIRAR");
        btnGirar.addActionListener(new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) { iniciarGiro(); }
        });
        JPanel f = new JPanel(); f.setOpaque(false); f.add(btnGirar);
        add(f, BorderLayout.SOUTH);
    }

    private void iniciarGiro() {
        if (girando) return;
        if (tiposPermitidos == null || tiposPermitidos.length == 0) { seleccion = null; dispose(); return; }

        int r = (int) (Math.random() * tiposPermitidos.length);
        final String resultado = tiposPermitidos[r];

        int[] indices = new int[segmentos.length];
        int t = 0;
        for (int i = 0; i < segmentos.length; i++) if (segmentos[i].equals(resultado)) indices[t++] = i;
        if (t == 0) { seleccion = null; dispose(); return; }

        indiceElegido = indices[(int) (Math.random() * t)];
        double seg = 360.0 / segmentos.length;
        double centro = indiceElegido * seg + seg / 2.0;
        double base = 90.0 - centro; while (base < 0) base += 360.0;
        anguloFinal = 360.0 * 6 + base;

        girando = true;
        btnGirar.setEnabled(false);

        timer = new Timer(16, new ActionListener() {
            @Override public void actionPerformed(ActionEvent e) {
                double restante = Math.max(0, anguloFinal - angulo);
                if (restante > 0.6) {
                    double paso = Math.min(28.0, Math.max(0.6, 0.18 * restante));
                    angulo += paso;
                    panelRuleta.repaint();
                } else {
                    ((Timer) e.getSource()).stop();
                    girando = false;
                    angulo = anguloFinal;
                    panelRuleta.repaint();
                    seleccion = resultado;
                    JOptionPane.showMessageDialog(Ruleta.this, "Resultado: " + resultado);
                    dispose();
                }
            }
        });
        timer.start();
    }
    
    private void drawCenteredString(Graphics2D g, String text, int x, int y) {
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text);
        int h = fm.getAscent() - fm.getDescent();
        g.drawString(text, x - w / 2, y + h / 2);
    }

    private Image load(String p) {
        java.net.URL u = getClass().getResource(p);
        if (u == null) {
            System.err.println("Error: No se pudo cargar la imagen en la ruta: " + p);
            return null;
        }
        return new ImageIcon(u).getImage();
    }
}
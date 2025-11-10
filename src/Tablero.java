import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.AffineTransform;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonModel;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class Tablero extends JFrame {

    private final Almacenamiento repo;
    private final String jugadorBlancas;
    private final String jugadorNegras;
    private final Runnable cuandoTermina;

    private boolean partidaTerminada = false;

    private Piezas[][] tablero;
    private JButton[][] botones;

    private JLabel lblTurno;
    private JLabel lblSeleccion;
    private JLabel lblResultadoRuleta;
    private JLabel lblJugadores;

    private JPanel panelNegrasComidas;
    private JPanel panelBlancasComidas;

    private JButton btnEspecial;
    private JButton btnRetirar;
    private JButton btnGirarRuleta;

    private Piezas piezaSeleccionada;
    private char turnoActual = 'B';
    private String tipoPermitido = null;

    private boolean modoInvocarZombie = false;
    private Muerte muerteInvocadora = null;

    private CardLayout cardLayout;
    private JPanel panelCentro;
    private JPanel panelTablero;
    private JPanel panelRuleta;

    private final String[] ruletaSegmentos = {
            "Vampiro", "Hombre Lobo", "Muerte",
            "Vampiro", "Hombre Lobo", "Muerte"
    };

    private double ruletaAngulo = 0;
    private double ruletaAnguloFinal = 0;
    private boolean ruletaGirando = false;
    private Timer ruletaTimer;

    private double ruletaVelocidad = 0;
    private double ruletaFriccion = 0.972;

    private Color marcoColor = new Color(210, 210, 210);
    private JPanel marco;
    private JLabel turnoBadge;
    private JLabel ruletaOverlay;

    private final Image imgVampiro    = load("Imagenes/countorlok.jpeg");
    private final Image imgHombreLobo = load("Imagenes/hombrelobo.jpg");
    private final Image imgZombie     = load("Imagenes/zombie.jpg");
    private final Image imgMuerte     = load("Imagenes/lamuerte.jpeg");

    public Tablero() {
        this(null, "Jugador Blancas", "Jugador Negras", null);
    }

    public Tablero(Almacenamiento repo, String jugadorBlancas, String jugadorNegras, Runnable cuandoTermina) {
        this.repo = repo;
        this.jugadorBlancas = (jugadorBlancas == null || jugadorBlancas.isBlank()) ? "Jugador Blancas" : jugadorBlancas;
        this.jugadorNegras = (jugadorNegras == null || jugadorNegras.isBlank()) ? "Jugador Negras" : jugadorNegras;
        this.cuandoTermina = cuandoTermina;

        setTitle("Vampire Wargame");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        SkinUtil.makeFullscreen(this);

        JPanel root = SkinUtil.backgroundPanel(
                new ImageIcon(getClass().getResource("Imagenes/tablero.png")).getImage(),
                new Color(10, 0, 10, 140)
        );
        root.setLayout(new BorderLayout());
        setContentPane(root);

        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) { 
                SkinUtil.fadeIn(Tablero.this); 
                actualizarBotones();
            }
            @Override public void windowClosing(WindowEvent e) { manejarCierreVentana(); }
        });

        tablero = new Piezas[6][6];
        botones = new JButton[6][6];

        panelNegrasComidas = new JPanel();
        panelNegrasComidas.setOpaque(false);
        panelNegrasComidas.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 10));
        panelNegrasComidas.setLayout(new BoxLayout(panelNegrasComidas, BoxLayout.Y_AXIS));
        JLabel lblN = new JLabel("Negras comidas");
        lblN.setForeground(new Color(250,240,245));
        panelNegrasComidas.add(lblN);

        panelBlancasComidas = new JPanel();
        panelBlancasComidas.setOpaque(false);
        panelBlancasComidas.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 16));
        panelBlancasComidas.setLayout(new BoxLayout(panelBlancasComidas, BoxLayout.Y_AXIS));
        JLabel lblB = new JLabel("Blancas comidas");
        lblB.setForeground(new Color(230,200,220));
        panelBlancasComidas.add(lblB);

        JPanel panelSuperior = new JPanel();
        panelSuperior.setOpaque(false);
        lblTurno = new JLabel();
        lblTurno.setForeground(new Color(250,240,245));
        lblSeleccion = new JLabel("Pieza seleccionada: ninguna");
        lblSeleccion.setForeground(new Color(230,200,220));
        lblResultadoRuleta = new JLabel("Resultado ruleta: -");
        lblResultadoRuleta.setForeground(new Color(230,200,220));
        lblJugadores = new JLabel("Blancas: " + this.jugadorBlancas + "  |  Negras: " + this.jugadorNegras);
        lblJugadores.setForeground(new Color(250,240,245));

        turnoBadge = new JLabel("", JLabel.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight(), r = h;
                g2.setPaint(new GradientPaint(0,0,marcoColor.brighter(),0,h,marcoColor.darker()));
                g2.fillRoundRect(0,0,w,h,r,r);
                g2.setColor(new Color(255,255,255,80));
                g2.drawRoundRect(0,0,w-1,h-1,r,r);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        turnoBadge.setOpaque(false);
        turnoBadge.setForeground(new Color(40,40,40));
        turnoBadge.setFont(new Font("Serif", Font.BOLD, 14));
        turnoBadge.setPreferredSize(new java.awt.Dimension(210, 26));

        panelSuperior.add(turnoBadge);
        panelSuperior.add(lblTurno);
        panelSuperior.add(lblSeleccion);
        panelSuperior.add(lblResultadoRuleta);
        panelSuperior.add(lblJugadores);

        panelTablero = new JPanel(new GridLayout(6, 6));
        panelTablero.setOpaque(false);

        for (int y = 0; y < 6; y++) {
            for (int x = 0; x < 6; x++) {
                JButton b = new JButton();
                b.setFont(new Font("Arial", Font.BOLD, 11));
                b.setFocusPainted(false);
                b.setContentAreaFilled(true);
                b.setOpaque(true);
                b.setBorder(new CompoundBorder(
                        new LineBorder(new Color(0,0,0,40), 1),
                        new EmptyBorder(2,2,2,2)
                ));
                final int fx = x;
                final int fy = y;
                b.addActionListener(e -> manejarClickCasilla(fx, fy));
                b.getModel().addChangeListener(ev -> {
                    ButtonModel m = ((ButtonModel)ev.getSource());
                    if (m.isPressed()) b.setBackground(b.getBackground().darker());
                });

                botones[y][x] = b;
                panelTablero.add(b);
            }
        }

        panelRuleta = new JPanel() {
    { setOpaque(false); }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        int size = Math.min(w, h) - 120;
        int cx = w / 2, cy = h / 2;
        int x = cx - size/2, y = cy - size/2;

        final double segGrados = 360.0 / ruletaSegmentos.length;
        final int radioTotal = size/2;
        
        final double radioPosicionImagen = radioTotal * 0.58;
        final int tamanoImagen = (int)(radioTotal * 0.28);
        final double radioPosicionTexto = radioTotal * 0.80;

        for (int i = 0; i < ruletaSegmentos.length; i++) {
            g2.setColor(i % 2 == 0 ? new Color(184, 0, 60) : new Color(122, 0, 44));
            double anguloInicioArc = (i * segGrados + ruletaAngulo) % 360;
            g2.fillArc(x, y, size, size, (int)anguloInicioArc, (int)segGrados);
        }

        g2.setColor(Color.YELLOW);
        int top = y - 10;
        g2.fillPolygon(new int[]{cx - 10, cx + 10, cx}, new int[]{top, top, top + 20}, 3);

        g2.setFont(new Font("Serif", Font.BOLD, Math.max(15, (int)(size*0.042))));
        
        // Dibujar imágenes y textos
        for (int i = 0; i < ruletaSegmentos.length; i++) {
            double anguloInicioSegmento = i * segGrados;
            double anguloCentroSegmento = anguloInicioSegmento + (segGrados / 2.0);
            double anguloFinal = anguloCentroSegmento + ruletaAngulo;
            double radianes = Math.toRadians(anguloFinal);

            int posImagenX = cx + (int)(Math.cos(radianes) * radioPosicionImagen);
            int posImagenY = cy - (int)(Math.sin(radianes) * radioPosicionImagen);

            Image img = null;
            String tipoSegmento = ruletaSegmentos[i];
            if (tipoSegmento.equals("Vampiro")) img = imgVampiro;
            else if (tipoSegmento.equals("Hombre Lobo")) img = imgHombreLobo;
            else if (tipoSegmento.equals("Muerte")) img = imgMuerte;

            if (img != null) {
                int esquinaX = posImagenX - tamanoImagen/2;
                int esquinaY = posImagenY - tamanoImagen/2;
                Shape clipOriginal = g2.getClip();
                g2.setClip(new java.awt.geom.Ellipse2D.Double(esquinaX, esquinaY, tamanoImagen, tamanoImagen));
                g2.drawImage(img, esquinaX, esquinaY, tamanoImagen, tamanoImagen, null);
                g2.setClip(clipOriginal);
                g2.setColor(new Color(255, 255, 255, 150));
                g2.setStroke(new java.awt.BasicStroke(3f));
                g2.drawOval(esquinaX, esquinaY, tamanoImagen, tamanoImagen);
            }

            int posTextoX = cx + (int)(Math.cos(radianes) * radioPosicionTexto);
            int posTextoY = cy - (int)(Math.sin(radianes) * radioPosicionTexto);
            
            String etiqueta = ruletaSegmentos[i];
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            int anchoTexto = fm.stringWidth(etiqueta);
            int altoTexto = fm.getAscent();
            g2.drawString(etiqueta, posTextoX - anchoTexto/2, posTextoY + altoTexto/3);
        }

        if (!ruletaGirando && tipoPermitido != null) {
            int idx = indexOf(tipoPermitido);
            if (idx >= 0) {
                g2.setColor(new Color(255, 255, 255, 45));
                double anguloInicioSegmento = (idx * segGrados + ruletaAngulo) % 360;
                g2.fillArc(x, y, size, size, (int)anguloInicioSegmento, (int)segGrados);
            }
        }

        g2.dispose();
    }
};

        JPanel hdr = new JPanel();
        hdr.setOpaque(false);
        ruletaOverlay = new JLabel("Gira la ruleta…", JLabel.CENTER);
        ruletaOverlay.setForeground(new Color(250,240,245));
        ruletaOverlay.setFont(new Font("Serif", Font.BOLD, 18));
        ruletaOverlay.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        hdr.add(ruletaOverlay);
        panelRuleta.setLayout(new BorderLayout());
        panelRuleta.add(hdr, BorderLayout.NORTH);

        btnGirarRuleta = SkinUtil.fantasyButton("GIRAR RULETA");
        btnGirarRuleta.addActionListener(e -> girarRuleta());
        JPanel wrapRuletaBtn = new JPanel(); wrapRuletaBtn.setOpaque(false);
        wrapRuletaBtn.add(btnGirarRuleta);
        panelRuleta.add(wrapRuletaBtn, BorderLayout.SOUTH);

        cardLayout = new CardLayout();
        panelCentro = new JPanel(cardLayout);
        panelCentro.setOpaque(false);
        panelCentro.add(panelTablero, "TABLERO");
        panelCentro.add(panelRuleta, "RULETA");

        JPanel centerPadding = new JPanel(new BorderLayout());
        centerPadding.setOpaque(false);
        centerPadding.setBorder(BorderFactory.createEmptyBorder(40, 80, 80, 80));

        marco = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(100,0,35,160));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),28,28);
                g2.setStroke(new java.awt.BasicStroke(3f));
                g2.setColor(new Color(marcoColor.getRed(), marcoColor.getGreen(), marcoColor.getBlue(), 200));
                g2.drawRoundRect(1,1,getWidth()-3,getHeight()-3,28,28);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        marco.setOpaque(false);
        marco.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        marco.add(panelCentro, BorderLayout.CENTER);

        centerPadding.add(marco, BorderLayout.CENTER);

        JPanel panelInferior = new JPanel();
        panelInferior.setOpaque(false);
        btnEspecial = SkinUtil.fantasyButton("USAR ESPECIAL");
        btnRetirar = SkinUtil.fantasyButton("RETIRARSE");
        panelInferior.add(btnEspecial);
        panelInferior.add(btnRetirar);

        btnEspecial.addActionListener(e -> usarHabilidadEspecial());
        btnRetirar.addActionListener(e -> retirarJugador());

        root.add(panelSuperior, BorderLayout.NORTH);
        root.add(panelNegrasComidas, BorderLayout.WEST);
        root.add(panelBlancasComidas, BorderLayout.EAST);
        root.add(centerPadding, BorderLayout.CENTER);
        root.add(panelInferior, BorderLayout.SOUTH);

        iniciarPiezasIniciales();
        actualizarBotones();
        updateTurnUI();

        mostrarRuleta();
    }

    private void updateTurnUI() {
        if (turnoActual == 'B') {
            marcoColor = new Color(210,210,210);
            turnoBadge.setText("TURNO: BLANCAS");
            turnoBadge.setForeground(new Color(40,40,40));
            lblTurno.setText("Turno: Blancas (" + jugadorBlancas + ")");
        } else {
            marcoColor = new Color(160,0,40);
            turnoBadge.setText("TURNO: NEGRAS");
            turnoBadge.setForeground(new Color(255,235,240));
            lblTurno.setText("Turno: Negras (" + jugadorNegras + ")");
        }
        ruletaOverlay.setText("Turno: " + (turnoActual=='B' ? "Blancas ("+jugadorBlancas+")" : "Negras ("+jugadorNegras+")") + " — Gira la ruleta");
        marco.repaint();
        turnoBadge.repaint();
    }

    private void iniciarPiezasIniciales() {
        tablero[0][0] = new HombreLobo(0, 0, 'B');
        tablero[0][1] = new Vampiro(1, 0, 'B');
        tablero[0][2] = new Muerte(2, 0, 'B');
        tablero[0][3] = new Muerte(3, 0, 'B');
        tablero[0][4] = new Vampiro(4, 0, 'B');
        tablero[0][5] = new HombreLobo(5, 0, 'B');

        tablero[5][0] = new HombreLobo(0, 5, 'N');
        tablero[5][1] = new Vampiro(1, 5, 'N');
        tablero[5][2] = new Muerte(2, 5, 'N');
        tablero[5][3] = new Muerte(3, 5, 'N');
        tablero[5][4] = new Vampiro(4, 5, 'N');
        tablero[5][5] = new HombreLobo(5, 5, 'N');
    }

    private void mostrarRuleta() {
        if (partidaTerminada) return;
        tipoPermitido = null;
        lblResultadoRuleta.setText("Resultado ruleta: -");
        piezaSeleccionada = null;
        lblSeleccion.setText("Pieza seleccionada: ninguna");
        modoInvocarZombie = false;
        muerteInvocadora = null;

        ruletaAngulo = 0;
        ruletaVelocidad = 0;
        panelRuleta.repaint();
        btnGirarRuleta.setEnabled(true);
        if (btnEspecial != null) btnEspecial.setVisible(false);

        ruletaOverlay.setText("Turno: " + (turnoActual=='B' ? "Blancas ("+jugadorBlancas+")" : "Negras ("+jugadorNegras+")") + " — Gira la ruleta");
        cardLayout.show(panelCentro, "RULETA");
    }

    private void girarRuleta() {
    if (partidaTerminada || ruletaGirando) return;

    String[] tipos = tiposDisponiblesJugadorActual();
    if (tipos.length == 0) {
        JOptionPane.showMessageDialog(this, "No tienes piezas disponibles. Pierdes turno.");
        cambiarTurno();
        if (!juegoTerminado()) mostrarRuleta();
        return;
    }

    int idx = (int) (Math.random() * tipos.length);
    final String resultadoFinal = tipos[idx];

    int indiceElegido = -1;
    for (int i = 0; i < ruletaSegmentos.length; i++) {
        if (ruletaSegmentos[i].equals(resultadoFinal)) {
            indiceElegido = i;
            break;
        }
    }

    if (indiceElegido == -1) return;


    double segGrados = 360.0 / ruletaSegmentos.length;
    

    double anguloCentroSegmento = indiceElegido * segGrados + segGrados / 2.0;

    double anguloObjetivo = 90.0 - anguloCentroSegmento;

    while (anguloObjetivo < 0) anguloObjetivo += 360.0;

    ruletaAnguloFinal = 360.0 * 6 + anguloObjetivo;

    ruletaGirando = true;
    btnGirarRuleta.setEnabled(false);
    ruletaOverlay.setText("Girando… Turno: " + (turnoActual=='B' ? "Blancas" : "Negras"));

    ruletaTimer = new Timer(16, new ActionListener() {
        @Override public void actionPerformed(ActionEvent e) {
            double restante = Math.max(0, ruletaAnguloFinal - ruletaAngulo);
            if (restante > 0.6) {
                double paso = Math.min(28.0, Math.max(0.6, 0.18 * restante));
                ruletaAngulo += paso;
                panelRuleta.repaint();
            } else {
                ((javax.swing.Timer)e.getSource()).stop();
                ruletaGirando = false;
                ruletaAngulo = ruletaAnguloFinal;
                panelRuleta.repaint();

                tipoPermitido = resultadoFinal;
                lblResultadoRuleta.setText("Resultado ruleta: " + resultadoFinal);
                
                Image imgResultado = resultadoFinal.equals("Vampiro") ? imgVampiro
                                   : resultadoFinal.equals("Hombre Lobo") ? imgHombreLobo
                                   : imgMuerte;
                
                ImageIcon iconGrande = null;
                if (imgResultado != null) {
                    iconGrande = new ImageIcon(imgResultado.getScaledInstance(120, 120, Image.SCALE_SMOOTH));
                }
                
                JOptionPane.showMessageDialog(Tablero.this, 
                    "¡Resultado: " + resultadoFinal + "!",
                    "Ruleta - Turno: " + (turnoActual=='B' ? "Blancas" : "Negras"),
                    JOptionPane.INFORMATION_MESSAGE,
                    iconGrande);

                ruletaOverlay.setText("Resultado: " + resultadoFinal + " — Turno: " + (turnoActual=='B' ? "Blancas" : "Negras"));

                new Timer(400, new ActionListener() {
                    @Override public void actionPerformed(ActionEvent e2) {
                        ((javax.swing.Timer)e2.getSource()).stop();
                        btnEspecial.setVisible(true);
                        cardLayout.show(panelCentro, "TABLERO");
                    }
                }).start();
            }
        }
    });
    ruletaTimer.start();
}

    private String[] tiposDisponiblesJugadorActual() {
        boolean tieneV = false, tieneHL = false, tieneM = false;
        for (int y = 0; y < 6; y++) for (int x = 0; x < 6; x++) {
            Piezas p = tablero[y][x];
            if (p != null && p.estaViva() && p.color == turnoActual) {
                if (p instanceof Vampiro) tieneV = true;
                if (p instanceof HombreLobo) tieneHL = true;
                if (p instanceof Muerte) tieneM = true;
            }
        }
        int cont = (tieneV?1:0) + (tieneHL?1:0) + (tieneM?1:0);
        String[] tipos = new String[cont];
        int i = 0;
        if (tieneV)  tipos[i++] = "Vampiro";
        if (tieneHL) tipos[i++] = "Hombre Lobo";
        if (tieneM)  tipos[i]   = "Muerte";
        return tipos;
    }

    private void manejarClickCasilla(int x, int y) {
        if (cardLayout == null || partidaTerminada) return;

        if (modoInvocarZombie) {
            manejarClickInvocacionZombie(x, y);
            return;
        }

        if (tipoPermitido == null) {
            JOptionPane.showMessageDialog(this, "Debes girar la ruleta primero.");
            return;
        }

        Piezas p = tablero[y][x];

        if (piezaSeleccionada == null) {
            if (p == null) { JOptionPane.showMessageDialog(this, "Casilla vacía."); return; }
            if (p.color != turnoActual) { JOptionPane.showMessageDialog(this, "No es tu pieza."); return; }
            if (!tipoCoincide(p, tipoPermitido)) { JOptionPane.showMessageDialog(this, "Solo puedes usar: " + tipoPermitido); return; }
            piezaSeleccionada = p;
            lblSeleccion.setText("Pieza seleccionada: " + p.etiquetaSimple() + " (" + p.posX + "," + p.posY + ")");
            actualizarBotones();
            resaltarMovsYAtaques(piezaSeleccionada);
            return;
        }

        if (x == piezaSeleccionada.posX && y == piezaSeleccionada.posY) {
            piezaSeleccionada = null;
            lblSeleccion.setText("Pieza seleccionada: ninguna");
            actualizarBotones();
            return;
        }

        Piezas objetivo = tablero[y][x];

        if (puedeAtacar(piezaSeleccionada, x, y)) {
            aplicarAtaque(piezaSeleccionada, x, y);
            finDeAccion();
            return;
        }

        if (objetivo == null && piezaSeleccionada.puedeMover(x, y, tablero)) {
            tablero[piezaSeleccionada.posY][piezaSeleccionada.posX] = null;
            piezaSeleccionada.posX = x;
            piezaSeleccionada.posY = y;
            tablero[y][x] = piezaSeleccionada;
            finDeAccion();
            return;
        }

        JOptionPane.showMessageDialog(this, "Movimiento o ataque no válido.");
        piezaSeleccionada = null;
        lblSeleccion.setText("Pieza seleccionada: ninguna");
        actualizarBotones();
    }

    private void manejarClickInvocacionZombie(int x, int y) {
        if (partidaTerminada) return;
        if (muerteInvocadora == null) { modoInvocarZombie = false; actualizarBotones(); return; }

        if (muerteInvocadora.puedeInvocarZombieEn(x, y, tablero)) {
            muerteInvocadora.invocarZombieEn(x, y, tablero);
            modoInvocarZombie = false;
            muerteInvocadora = null;
            finDeAccion();
        } else {
            JOptionPane.showMessageDialog(this, "No puedes invocar el zombie ahí.");
        }
    }

  private boolean puedeAtacar(Piezas atacante, int x, int y) {
    if (atacante == null || !atacante.estaViva()) return false;
    if (x < 0 || x >= 6 || y < 0 || y >= 6) return false;

    Piezas objetivo = tablero[y][x];
    if (objetivo == null || !objetivo.estaViva() || atacante.esAliada(objetivo)) return false;

    int dx = Math.abs(x - atacante.getPosX());
    int dy = Math.abs(y - atacante.getPosY());

    // Ataque normal: adyacente
    if (dx <= 1 && dy <= 1 && !(dx == 0 && dy == 0)) {
        return true;
    }

    // Lanza de la Muerte: caso especial
    if (atacante instanceof Muerte) {
        Muerte m = (Muerte) atacante;
        return m.puedeLanzarLanza(x, y, tablero);
    }

    return false;
}

    private void aplicarAtaque(Piezas atacante, int x, int y) {
    if (atacante == null || !atacante.estaViva()) return;
    if (x < 0 || x >= 6 || y < 0 || y >= 6) return;

    Piezas objetivo = tablero[y][x];
    if (objetivo == null || !objetivo.estaViva() || atacante.esAliada(objetivo)) return;

    int dx = Math.abs(x - atacante.getPosX());
    int dy = Math.abs(y - atacante.getPosY());

    
    if (atacante instanceof Muerte) {
        Muerte m = (Muerte) atacante;
        if (m.puedeLanzarLanza(x, y, tablero)) {
           
            aplicarDanio(atacante, objetivo, x, y, 2, true);
            return;
        }
    }

    // 2️⃣ Ataque normal cuerpo a cuerpo (todos)
    if (dx <= 1 && dy <= 1 && !(dx == 0 && dy == 0)) {
        aplicarDanio(atacante, objetivo, x, y, atacante.getAtaque(), false);
    }
}
    
    private void aplicarDanio(Piezas atacante, Piezas defensor,
                          int xDef, int yDef, int danio, boolean ignoraEscudo) {
    if (defensor == null || danio <= 0) return;

    int escudo = defensor.getEscudo();
    int vida   = defensor.getVida();

    if (ignoraEscudo) {
        
        vida -= danio;
    } else {
        
        if (escudo > 0) {
            if (danio <= escudo) {
                escudo -= danio;
                danio = 0;
            } else {
                danio -= escudo;
                escudo = 0;
            }
            defensor.setEscudo(escudo);
        }

        
        if (danio > 0) {
            vida -= danio;
        }
    }

    defensor.setVida(vida);

    if (vida > 0) {
        // Sobrevivió al ataque
        JOptionPane.showMessageDialog(
                this,
                "Se atacó a " + defensor.getNombre()
                        + "\nEscudo restante: " + defensor.getEscudo()
                        + "\nVida restante: " + defensor.getVida(),
                "Ataque realizado",
                JOptionPane.INFORMATION_MESSAGE
        );
    } else {
        
        JOptionPane.showMessageDialog(
                this,
                "Se destruyó la pieza " + defensor.getNombre(),
                "Pieza eliminada",
                JOptionPane.INFORMATION_MESSAGE
        );

        // Añadirla al panel de capturadas con imagen
        agregarCapturada(defensor);

        // Quitarla del tablero
        tablero[yDef][xDef] = null;
        repaint();
    }
}

    private void resaltarMovsYAtaques(Piezas p) {
        actualizarBotones();
        for (int y = 0; y < 6; y++) for (int x = 0; x < 6; x++) {
            if (p.puedeMover(x, y, tablero)) botones[y][x].setBackground(new Color(180, 220, 180));
            else if (puedeAtacar(p, x, y))   botones[y][x].setBackground(new Color(220, 150, 150));
        }
        botones[p.posY][p.posX].setBackground(new Color(255, 230, 120));
    }

    private void resaltarCasillasInvocacion() {
        actualizarBotones();
        if (muerteInvocadora == null) return;
        for (int y = 0; y < 6; y++) for (int x = 0; x < 6; x++) {
            if (muerteInvocadora.puedeInvocarZombieEn(x, y, tablero)) {
                botones[y][x].setBackground(new Color(100, 150, 255));
            }
        }
        botones[muerteInvocadora.posY][muerteInvocadora.posX].setBackground(new Color(180, 0, 180));
    }

    private void agregarCapturada(Piezas p) {
    if (p == null) return;

    JLabel lbl = crearLabelPiezaCapturada(p);

    // p.getColor() o p.color según cómo lo tengas definido
    if (p.getColor() == 'N') {
        // Pieza negra comida → va en panel de Negras comidas
        panelNegrasComidas.add(lbl);
    } else {
        // Pieza blanca comida → va en panel de Blancas comidas
        panelBlancasComidas.add(lbl);
    }

    panelNegrasComidas.revalidate();
    panelBlancasComidas.revalidate();
    panelNegrasComidas.repaint();
    panelBlancasComidas.repaint();
}
    
    private JLabel crearLabelPiezaCapturada(Piezas p) {
    Image base = null;

    if (p instanceof Vampiro) {
        base = imgVampiro;
    } else if (p instanceof HombreLobo) {
        base = imgHombreLobo;
    } else if (p instanceof Muerte) {
        base = imgMuerte;
    } else if (p instanceof Zombie) {
        base = imgZombie;
    }

    JLabel lbl;

    if (base != null) {
        
        int size = 40;
        Image mini = base.getScaledInstance(size, size, Image.SCALE_SMOOTH);
        lbl = new JLabel(new ImageIcon(mini));
    } else {
        
        lbl = new JLabel("?");
    }

    lbl.setToolTipText(p.etiquetaSimple());
    return lbl;
}

    private void actualizarCapturasPorTablero() {
        for (int y = 0; y < 6; y++) for (int x = 0; x < 6; x++) {
            Piezas p = tablero[y][x];
            if (p != null && !p.estaViva()) { agregarCapturada(p); tablero[y][x] = null; }
        }
    }

  private void usarHabilidadEspecial() {
    if (partidaTerminada) return;
    if (piezaSeleccionada == null) {
        JOptionPane.showMessageDialog(this, "Selecciona una pieza primero.");
        return;
    }
    if (tipoPermitido == null) {
        JOptionPane.showMessageDialog(this, "Gira la ruleta primero.");
        return;
    }
    if (!tipoCoincide(piezaSeleccionada, tipoPermitido)) {
        JOptionPane.showMessageDialog(this, "La ruleta eligió: " + tipoPermitido);
        return;
    }

    
    if (piezaSeleccionada instanceof Muerte) {
        Muerte m = (Muerte) piezaSeleccionada;
        String[] opciones = {"Lanza", "Conjurar Zombie", "Zombie Attack", "Cancelar"};
        int op = JOptionPane.showOptionDialog(
                this,
                "Elige habilidad de la Muerte",
                "Especial Muerte",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                opciones,
                opciones[0]
        );

        if (op == 0) { // Lanza
            JOptionPane.showMessageDialog(this, "Haz clic en un enemigo válido a 2 casillas para usar la lanza.");
           
            if (!hayCasillasParaInvocar(m)) {
                JOptionPane.showMessageDialog(this, "No hay espacios libres junto a la Muerte para invocar.");
            } else {
                modoInvocarZombie = true;
                muerteInvocadora = m;
                resaltarCasillasInvocacion();
            }
        } else if (op == 2) { // Zombie Attack
            boolean aplicado = false;
            for (int y = 0; y < 6 && !aplicado; y++) {
                for (int x = 0; x < 6 && !aplicado; x++) {
                    if (m.puedeZombieAttack(x, y, tablero)) {
                        Piezas antes = tablero[y][x];
                        m.aplicarZombieAttack(x, y, tablero);
                        if (antes != null && !antes.estaViva()) agregarCapturada(antes);
                        aplicado = true;
                    }
                }
            }
            if (aplicado) {
                finDeAccion();
            } else {
                JOptionPane.showMessageDialog(this, "No hay enemigos junto a zombies aliados.");
            }
        } else {
            modoInvocarZombie = false;
            muerteInvocadora = null;
            actualizarBotones();
        }
        return;
    }

    
   if (piezaSeleccionada instanceof HombreLobo) {
    HombreLobo hl = (HombreLobo) piezaSeleccionada;
    boolean usado = hl.ejecutarEspecial(tablero); // activa especialActivo

    if (usado) {
        JOptionPane.showMessageDialog(
                this,
                "Especial del Hombre Lobo activado.\n" +
                "Ahora haz clic en una casilla vacía hasta 2 casillas para moverte.",
                "Especial Hombre Lobo",
                JOptionPane.INFORMATION_MESSAGE
        );

       
        resaltarMovsYAtaques(hl);

        
    } else {
        JOptionPane.showMessageDialog(this, "No se pudo usar el especial del Hombre Lobo.");
    }
    return;
}

    
    if (piezaSeleccionada instanceof Vampiro) {
        Vampiro v = (Vampiro) piezaSeleccionada;
        int px = v.getPosX();
        int py = v.getPosY();

        
        Piezas objetivo = null;
        int ox = -1, oy = -1;

        for (int dy = -1; dy <= 1 && objetivo == null; dy++) {
            for (int dx = -1; dx <= 1 && objetivo == null; dx++) {
                if (dx == 0 && dy == 0) continue;
                int nx = px + dx;
                int ny = py + dy;
                if (nx < 0 || nx >= 6 || ny < 0 || ny >= 6) continue;

                Piezas candidato = tablero[ny][nx];
                if (candidato != null && candidato.estaViva() && !v.esAliada(candidato)) {
                    objetivo = candidato;
                    ox = nx;
                    oy = ny;
                }
            }
        }

        if (objetivo == null) {
            JOptionPane.showMessageDialog(this, "No hay enemigos adyacentes para chupar sangre.");
            return;
        }

        
        aplicarDanio(v, objetivo, ox, oy, 1, false);

       
        v.setVida(v.getVida() + 1);

        JOptionPane.showMessageDialog(
                this,
                "El Vampiro ha chupado sangre.\n" +
                "Gana 1 punto de vida.",
                "Chupar sangre",
                JOptionPane.INFORMATION_MESSAGE
        );

        actualizarCapturasPorTablero();
        finDeAccion();
        return;
    }

   
    boolean usado = piezaSeleccionada.ejecutarEspecial(tablero);
    if (usado) {
        actualizarCapturasPorTablero();
        finDeAccion();
    } else {
        JOptionPane.showMessageDialog(this, "No se pudo usar el especial.");
    }
}
  
  

    private void manejarCierreVentana() {
        if (partidaTerminada) { dispose(); return; }
        int op = JOptionPane.showConfirmDialog(this,
                "Si cierras la ventana se contará como que te retiras. ¿Deseas salir?",
                "Cerrar partida", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (op == JOptionPane.YES_OPTION) {
            if (turnoActual == 'B') finalizarPartida('N', jugadorBlancas + " cierra la partida. Ganan las Negras (" + jugadorNegras + ").");
            else finalizarPartida('B', jugadorNegras + " cierra la partida. Ganan las Blancas (" + jugadorBlancas + ").");
        }
    }

    private boolean hayCasillasParaInvocar(Muerte m) {
        for (int y = 0; y < 6; y++) for (int x = 0; x < 6; x++) {
            if (m.puedeInvocarZombieEn(x, y, tablero)) return true;
        }
        return false;
    }

    private void finDeAccion() {
        piezaSeleccionada = null;
        tipoPermitido = null;
        modoInvocarZombie = false;
        muerteInvocadora = null;
        lblSeleccion.setText("Pieza seleccionada: ninguna");
        lblResultadoRuleta.setText("Resultado ruleta: -");
        actualizarBotones();
        verificarGanador();
        if (partidaTerminada) return;
        if (!juegoTerminado()) {
            cambiarTurno();
            mostrarRuleta();
        }
    }

    private void cambiarTurno() {
        turnoActual = (turnoActual == 'B') ? 'N' : 'B';
        updateTurnUI();
    }

    private boolean juegoTerminado() {
        boolean hayB = false, hayN = false;
        for (int y = 0; y < 6; y++) for (int x = 0; x < 6; x++) {
            Piezas p = tablero[y][x];
            if (p != null && p.estaViva()) {
                if (p.color == 'B') hayB = true;
                if (p.color == 'N') hayN = true;
            }
        }
        return (!hayB || !hayN);
    }

    private void verificarGanador() {
        if (!juegoTerminado()) return;
        boolean hayB = false, hayN = false;
        for (int y = 0; y < 6; y++) for (int x = 0; x < 6; x++) {
            Piezas p = tablero[y][x];
            if (p != null && p.estaViva()) {
                if (p.color == 'B') hayB = true;
                if (p.color == 'N') hayN = true;
            }
        }
        if (!hayB && hayN) finalizarPartida('N', "Ganan las Negras (" + jugadorNegras + ").");
        else if (!hayN && hayB) finalizarPartida('B', "Ganan las Blancas (" + jugadorBlancas + ").");
        else finalizarPartida('E', "Empate entre " + jugadorBlancas + " y " + jugadorNegras + ".");
    }

    private void retirarJugador() {
        if (partidaTerminada) return;
        int op = JOptionPane.showConfirmDialog(this, "Seguro que quieres retirarte?", "Retirar",
                JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            if (turnoActual == 'B') finalizarPartida('N', jugadorBlancas + " se retira. Ganan las Negras (" + jugadorNegras + ").");
            else finalizarPartida('B', jugadorNegras + " se retira. Ganan las Blancas (" + jugadorBlancas + ").");
        }
    }

    private void finalizarPartida(char ganadorColor, String mensajeFinal) {
        if (partidaTerminada) return;
        partidaTerminada = true;
        modoInvocarZombie = false;
        muerteInvocadora = null;

        if (ruletaTimer != null && ruletaTimer.isRunning()) ruletaTimer.stop();
        if (btnGirarRuleta != null) btnGirarRuleta.setEnabled(false);
        if (btnEspecial != null) btnEspecial.setEnabled(false);
        if (btnRetirar != null) btnRetirar.setEnabled(false);

        lblSeleccion.setText("Partida terminada");
        lblResultadoRuleta.setText("Juego finalizado");

        JOptionPane.showMessageDialog(this, mensajeFinal);

        if (repo != null) registrarResultado(ganadorColor);

        dispose();

        if (cuandoTermina != null) cuandoTermina.run();
    }

    private void registrarResultado(char ganadorColor) {
        if (jugadorBlancas == null || jugadorNegras == null || repo == null) return;
        if (ganadorColor == 'B') {
            repo.sumarPuntos(jugadorBlancas, 3);
            repo.agregarLog(jugadorBlancas, "Victoria contra " + jugadorNegras);
            repo.agregarLog(jugadorNegras, "Derrota contra " + jugadorBlancas);
        } else if (ganadorColor == 'N') {
            repo.sumarPuntos(jugadorNegras, 3);
            repo.agregarLog(jugadorNegras, "Victoria contra " + jugadorBlancas);
            repo.agregarLog(jugadorBlancas, "Derrota contra " + jugadorNegras);
        } else {
            repo.sumarPuntos(jugadorBlancas, 1);
            repo.sumarPuntos(jugadorNegras, 1);
            repo.agregarLog(jugadorBlancas, "Empate contra " + jugadorNegras);
            repo.agregarLog(jugadorNegras, "Empate contra " + jugadorBlancas);
        }
    }

    private void actualizarBotones() {
        for (int y = 0; y < 6; y++) for (int x = 0; x < 6; x++) {
            JButton btn = botones[y][x];
            Piezas p = tablero[y][x];
            boolean clara = ((x + y) % 2 == 0);
            Color baseClaro = new Color(235,235,235);
            Color baseOscuro = new Color(40, 40, 40);

            btn.setIcon(null);
            btn.setText("");

            if (p == null || !p.estaViva()) {
                btn.setBackground(clara ? baseClaro : baseOscuro);
                btn.setToolTipText(null);
                btn.setBorder(new CompoundBorder(new LineBorder(new Color(0,0,0,40),1), new EmptyBorder(2,2,2,2)));
            } else {
                btn.setBackground(p.color == 'B'
                        ? (clara ? new Color(210,210,210) : new Color(90,90,90))
                        : (clara ? new Color(170,170,170) : new Color(20,20,20)));

                btn.setToolTipText(p.etiquetaSimple());

                Image base = null;
                if (p instanceof Vampiro) base = imgVampiro;
                else if (p instanceof HombreLobo) base = imgHombreLobo;
                else if (p instanceof Zombie) base = imgZombie;
                else if (p instanceof Muerte) base = imgMuerte;

                if (base != null) {
                    int bw = Math.max(48, btn.getWidth() - 14);
                    int bh = Math.max(48, btn.getHeight() - 14);
                    int size = Math.min(bw, bh);
                    Icon icon = new ImageIcon(base.getScaledInstance(size, size, Image.SCALE_SMOOTH));
                    btn.setIcon(icon);
                }

                Color bordeColor = (p.color == 'B') ? new Color(210,210,210) : new Color(160,0,40);
                btn.setBorder(new CompoundBorder(new LineBorder(bordeColor, 2), new EmptyBorder(2,2,2,2)));
            }
        }
    }

    private boolean tipoCoincide(Piezas p, String tipo) {
        if (tipo.equals("Vampiro") && p instanceof Vampiro) return true;
        if (tipo.equals("Hombre Lobo") && p instanceof HombreLobo) return true;
        if (tipo.equals("Muerte") && p instanceof Muerte) return true;
        return false;
    }

    private int indexOf(String t) {
        for (int i = 0; i < ruletaSegmentos.length; i++) if (ruletaSegmentos[i].equals(t)) return i;
        return -1;
    }

    private void drawCentered(Graphics2D g2, String text, int x, int y) {
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(text);
        int h = fm.getAscent() - fm.getDescent();
        g2.drawString(text, x - w/2, y + h/2);
    }


    private Image load(String path) {
        java.net.URL u = getClass().getResource(path);
        if (u == null) {
            System.err.println("Error: No se pudo cargar la imagen en la ruta: " + path);
            return null;
        }
        return new ImageIcon(u).getImage();
    }
}
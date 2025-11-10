import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MenuPrincipal extends JFrame {

    private final Almacenamiento repo;
    private final Sesion sesion;
    private final JFrame ventanaInicio;

    public MenuPrincipal(Almacenamiento repo, Sesion sesion, JFrame ventanaInicio) {
        super("Vampire Wargame - Menú Principal");
        this.repo = repo;
        this.sesion = sesion;
        this.ventanaInicio = ventanaInicio;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        SkinUtil.makeFullscreen(this);

        JPanel caja = new JPanel(null);
        SkinUtil.skinFrameWithWallpaper(this, "/Imagenes/30938.jpg", caja, new Dimension(600, 460));

        JLabel titulo = new JLabel("MENÚ PRINCIPAL", SwingConstants.CENTER);
        titulo.setForeground(new Color(250,240,245));
        titulo.setFont(new Font("Serif", Font.BOLD, 40));
        titulo.setBounds(60, 34, 480, 52);
        caja.add(titulo);

        JLabel sub = new JLabel("Lobos, vampiros y zombis se disputan la noche", SwingConstants.CENTER);
        sub.setForeground(new Color(230,200,220));
        sub.setFont(new Font("Serif", Font.PLAIN, 16));
        sub.setBounds(60, 86, 480, 24);
        caja.add(sub);

        JButton btnJugar    = SkinUtil.fantasyButton("JUGAR VAMPIRE WARGAME");
        JButton btnMiCuenta = SkinUtil.fantasyButton("MI CUENTA");
        JButton btnReportes = SkinUtil.fantasyButton("REPORTES");
        JButton btnLogout   = SkinUtil.fantasyButton("CERRAR SESIÓN");

        int bw=320,bh=56,x=(600-bw)/2;
        btnJugar.setBounds(x,140,bw,bh);
        btnMiCuenta.setBounds(x,212,bw,bh);
        btnReportes.setBounds(x,284,bw,bh);
        btnLogout.setBounds(x,356,bw,bh);

        caja.add(btnJugar);
        caja.add(btnMiCuenta);
        caja.add(btnReportes);
        caja.add(btnLogout);

        btnJugar.addActionListener(this::accionJugar);
        btnMiCuenta.addActionListener(this::abrirMiCuenta);
        btnReportes.addActionListener(this::abrirReportes);
        btnLogout.addActionListener(e -> cerrarSesionYVolver(true));

        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) { SkinUtil.fadeIn(MenuPrincipal.this); }
            @Override public void windowClosing(WindowEvent e) {
                int op = JOptionPane.showConfirmDialog(MenuPrincipal.this,
                        "¿Deseas cerrar sesión y volver al menú de inicio?",
                        "Cerrar menú principal", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
                if (op==JOptionPane.YES_OPTION) cerrarSesionYVolver(false);
            }
        });
    }

    private void accionJugar(ActionEvent e) { iniciarJuego(); }

    private void abrirMiCuenta(ActionEvent e) {
        SkinUtil.fadeOut(this, () -> {
            setVisible(false);
            MiCuenta ventana = new MiCuenta(repo, sesion, this);
            SkinUtil.fadeIn(ventana);
        });
    }

    private void abrirReportes(ActionEvent e) {
        SkinUtil.fadeOut(this, () -> {
            setVisible(false);
            Reportes ventana = new Reportes(repo, sesion, this);
            SkinUtil.fadeIn(ventana);
        });
    }

    private void iniciarJuego() {
        String user = sesion.getUsuarioActual();
        if (user == null) {
            JOptionPane.showMessageDialog(this, "No hay sesión activa.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Boolean activo = repo.estaActivo(user);
        if (!Boolean.TRUE.equals(activo)) {
            JOptionPane.showMessageDialog(this,
                    "Tu usuario no está activo. Vuelve a iniciar sesión con una cuenta vigente.",
                    "Cuenta inactiva", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String[] ranking = repo.rankingJugadores();
        if (ranking.length < 2) {
            JOptionPane.showMessageDialog(this, "No hay oponentes disponibles (se necesita al menos otro jugador activo).");
            return;
        }
        java.util.List<String> oponentes = new java.util.ArrayList<>();
        for (String linea : ranking) {
            String[] partes = linea.split(" - ");
            if (partes.length >= 3) {
                String nombre = partes[1].trim();
                if (!nombre.equalsIgnoreCase(user) && Boolean.TRUE.equals(repo.estaActivo(nombre))) {
                    oponentes.add(nombre);
                }
            }
        }
        if (oponentes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay oponentes disponibles.");
            return;
        }
        String oponente = (String) JOptionPane.showInputDialog(
                this, "Elige un oponente activo:", "Elegir oponente",
                JOptionPane.PLAIN_MESSAGE, null, oponentes.toArray(), oponentes.get(0));
        if (oponente == null || oponente.isBlank()) return;

        SkinUtil.fadeOut(this, () -> {
            setVisible(false);
            Tablero juego = new Tablero(
                    repo, user, oponente,
                    () -> SwingUtilities.invokeLater(() -> { setVisible(true); toFront(); SkinUtil.fadeIn(this); })
            );
            SkinUtil.fadeIn(juego);
        });
    }

    private void cerrarSesionYVolver(boolean msg) {
        sesion.limpiar();
        if (msg) JOptionPane.showMessageDialog(this, "Sesión cerrada.");
        SkinUtil.fadeOut(this, () -> {
            setVisible(false);
            if (ventanaInicio != null) {
                ventanaInicio.setVisible(true);
                ventanaInicio.toFront();
                SkinUtil.fadeIn(ventanaInicio);
            }
        });
    }
}

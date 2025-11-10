import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Reportes extends JFrame {

    private final Almacenamiento repo;
    private final Sesion sesion;
    private final MenuPrincipal menuPrincipal;

    private JTextArea txtRanking;
    private JTextArea txtLogs;

    public Reportes(Almacenamiento repo, Sesion sesion, MenuPrincipal menuPrincipal) {
        super("Reportes");
        this.repo = repo;
        this.sesion = sesion;
        this.menuPrincipal = menuPrincipal;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        SkinUtil.makeFullscreen(this);

        JPanel caja = new JPanel(null);
        SkinUtil.skinFrameWithWallpaper(this, "/Imagenes/30938.jpg", caja, new Dimension(600, 480));

        JButton btnRegresar = SkinUtil.fantasyButton("REGRESAR");
        btnRegresar.setBounds(24, 24, 140, 44);
        ((JPanel) getContentPane()).add(btnRegresar);
        btnRegresar.addActionListener(this::volverMenu);

        JLabel titulo = new JLabel("REPORTES", SwingConstants.CENTER);
        titulo.setBounds(150, 30, 300, 40);
        titulo.setForeground(new Color(250,240,245));
        titulo.setFont(new Font("Serif", Font.BOLD, 32));
        caja.add(titulo);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBounds(60, 100, 480, 280);
        caja.add(tabs);

        JPanel pnlRanking = new JPanel(new BorderLayout());
        pnlRanking.setOpaque(false);
        txtRanking = new JTextArea();
        txtRanking.setEditable(false);
        txtRanking.setBackground(new Color(250, 240, 240));
        JScrollPane spR = new JScrollPane(txtRanking);
        pnlRanking.add(spR, BorderLayout.CENTER);

        JButton btnRefrescar = SkinUtil.fantasyButton("REFRESCAR RANKING");
        pnlRanking.add(btnRefrescar, BorderLayout.SOUTH);
        btnRefrescar.addActionListener(e -> cargarRanking());

        tabs.addTab("Ranking Jugadores", pnlRanking);

        JPanel pnlLogs = new JPanel(new BorderLayout());
        pnlLogs.setOpaque(false);
        txtLogs = new JTextArea();
        txtLogs.setEditable(false);
        txtLogs.setBackground(new Color(250, 240, 240));
        JScrollPane spL = new JScrollPane(txtLogs);
        pnlLogs.add(spL, BorderLayout.CENTER);

        JButton btnMisLogs = SkinUtil.fantasyButton("CARGAR MIS ÚLTIMOS JUEGOS");
        pnlLogs.add(btnMisLogs, BorderLayout.SOUTH);
        btnMisLogs.addActionListener(e -> cargarMisLogs());

        tabs.addTab("Logs de mis últimos juegos", pnlLogs);

        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) { SkinUtil.fadeIn(Reportes.this); }
            @Override public void windowClosing(WindowEvent e) { /* bloquea la X */ }
        });

        cargarRanking();
        llenarLogsIniciales();
    }

    private void cargarRanking() {
        String[] r = repo.rankingJugadores();
        txtRanking.setText("");
        for (String s : r) txtRanking.append(s + "\n");
    }

    private void cargarMisLogs() {
        String u = sesion.getUsuarioActual();
        if (u == null) {
            JOptionPane.showMessageDialog(this, "No hay sesión activa.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        mostrarLogsDeUsuario(u);
    }

    private void llenarLogsIniciales() {
        String u = sesion.getUsuarioActual();
        if (u == null) {
            txtLogs.setText("Inicia sesión para ver tus últimas partidas.");
            return;
        }
        mostrarLogsDeUsuario(u);
    }

    private void mostrarLogsDeUsuario(String usuario) {
        String[] logs = repo.logsDe(usuario);
        txtLogs.setText("");
        if (logs.length == 0) {
            txtLogs.setText("No hay logs aún.");
            return;
        }
        for (String s : logs) txtLogs.append("• " + s + "\n");
    }

    private void volverMenu(ActionEvent e) {
        cerrarVentana();
    }

    private void cerrarVentana() {
        SkinUtil.fadeOut(this, () -> {
            dispose();
            if (menuPrincipal != null) {
                menuPrincipal.setVisible(true);
                menuPrincipal.toFront();
                SkinUtil.fadeIn(menuPrincipal);
            }
        });
    }
}

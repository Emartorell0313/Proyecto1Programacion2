import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MiCuenta extends JFrame {

    private final Almacenamiento repo;
    private final Sesion sesion;
    private final MenuPrincipal menuPrincipal;

    private JLabel lblUser, lblFecha, lblPuntos, lblActivo;

    public MiCuenta(Almacenamiento repo, Sesion sesion, MenuPrincipal menuPrincipal) {
        super("Mi Cuenta");
        this.repo = repo;
        this.sesion = sesion;
        this.menuPrincipal = menuPrincipal;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        SkinUtil.makeFullscreen(this);

        JPanel caja = new JPanel(null);
        SkinUtil.skinFrameWithWallpaper(this, "/Imagenes/30938.jpg", caja, new Dimension(640, 520));

        JButton btnRegresar = SkinUtil.fantasyButton("REGRESAR");
        btnRegresar.setBounds(24, 24, 140, 44);
        ((JPanel) getContentPane()).add(btnRegresar);
        btnRegresar.addActionListener(this::volverMenu);

        JLabel titulo = new JLabel("MI CUENTA", SwingConstants.CENTER);
        titulo.setBounds(170, 30, 300, 40);
        titulo.setForeground(new Color(250,240,245));
        titulo.setFont(new Font("Serif", Font.BOLD, 32));
        caja.add(titulo);

        crearParDato(caja, "USUARIO:", 110);
        lblUser = crearValorDato(caja, 110);

        crearParDato(caja, "FECHA DE INGRESO:", 170);
        lblFecha = crearValorDato(caja, 170);

        crearParDato(caja, "PUNTOS:", 230);
        lblPuntos = crearValorDato(caja, 230);

        crearParDato(caja, "CUENTA ACTIVA:", 290);
        lblActivo = crearValorDato(caja, 290);

        JButton btnCambiarPass = SkinUtil.fantasyButton("CAMBIAR PASSWORD");
        btnCambiarPass.setBounds(100, 360, 200, 50);
        caja.add(btnCambiarPass);

        JButton btnEliminar = SkinUtil.fantasyButton("ELIMINAR MI CUENTA");
        btnEliminar.setBounds(340, 360, 200, 50);
        caja.add(btnEliminar);

        btnCambiarPass.addActionListener(e -> cambiarPass());
        btnEliminar.addActionListener(e -> eliminarCuenta());

        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) { SkinUtil.fadeIn(MiCuenta.this); }
            @Override public void windowClosing(WindowEvent e) { /* bloquea la X */ }
        });

        cargarDatos();
    }

    private void crearParDato(JPanel caja, String titulo, int y) {
        JLabel label = new JLabel(titulo);
        label.setBounds(80, y, 220, 30);
        label.setForeground(new Color(250,240,245));
        label.setFont(new Font("Serif", Font.BOLD, 18));
        caja.add(label);
    }

    private JLabel crearValorDato(JPanel caja, int y) {
        JLabel valor = new JLabel("-");
        valor.setBounds(320, y, 240, 30);
        valor.setForeground(new Color(230,200,220));
        valor.setFont(new Font("Serif", Font.PLAIN, 18));
        caja.add(valor);
        return valor;
    }

    private void cargarDatos() {
        String u = sesion.getUsuarioActual();
        if (u == null) {
            JOptionPane.showMessageDialog(this, "No hay sesión activa.", "Error", JOptionPane.ERROR_MESSAGE);
            cerrarVentana();
            return;
        }
        lblUser.setText(u);
        lblFecha.setText(String.valueOf(repo.obtenerFechaIngreso(u)));
        lblPuntos.setText(String.valueOf(repo.obtenerPuntos(u)));
        lblActivo.setText(Boolean.TRUE.equals(repo.estaActivo(u)) ? "SÍ" : "NO");
    }

    private void cambiarPass() {
        String u = sesion.getUsuarioActual();
        if (u == null) {
            JOptionPane.showMessageDialog(this, "No hay sesión activa.");
            return;
        }
        JPasswordField actual = new JPasswordField();
        int ok1 = JOptionPane.showConfirmDialog(this, actual, "Password actual:", JOptionPane.OK_CANCEL_OPTION);
        if (ok1 != JOptionPane.OK_OPTION) return;
        JPasswordField nueva = new JPasswordField();
        int ok2 = JOptionPane.showConfirmDialog(this, nueva, "Nueva password (5 caracteres con especial):", JOptionPane.OK_CANCEL_OPTION);
        if (ok2 != JOptionPane.OK_OPTION) return;

        boolean exito = repo.cambiarPassword(u, new String(actual.getPassword()), new String(nueva.getPassword()));
        if (exito) {
            JOptionPane.showMessageDialog(this, "Password cambiada con éxito.");
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo cambiar. Revise password actual y que la nueva cumpla las reglas.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void eliminarCuenta() {
        String u = sesion.getUsuarioActual();
        if (u == null) {
            JOptionPane.showMessageDialog(this, "No hay sesión activa.");
            return;
        }
        JPasswordField pf = new JPasswordField();
        int ok = JOptionPane.showConfirmDialog(this, pf, "Confirme con su password:", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;

        boolean exito = repo.eliminarJugador(u, new String(pf.getPassword()));
        if (exito) {
            JOptionPane.showMessageDialog(this, "Cuenta eliminada (inactivada). Vuelva al menú de inicio para iniciar sesión con otra cuenta.");
            cerrarVentana();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo eliminar. Verifique la contraseña.", "Error", JOptionPane.ERROR_MESSAGE);
        }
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

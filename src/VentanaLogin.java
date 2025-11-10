import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class VentanaLogin extends JFrame {

    private final MenuInicio menuInicio;
    private final Almacenamiento repo;
    private final Sesion sesion;

    private final JTextField campoUsuario;
    private final JPasswordField campoPassword;

    public VentanaLogin(MenuInicio menuInicio, Almacenamiento repo, Sesion sesion) {
        super("Log In");
        this.menuInicio = menuInicio;
        this.repo = repo;
        this.sesion = sesion;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        SkinUtil.makeFullscreen(this);

        JPanel caja = new JPanel(null);
        SkinUtil.skinFrameWithWallpaper(this, "/Imagenes/inicio.jpg", caja, new Dimension(640, 520));

        JLabel titulo = new JLabel("LOG IN", SwingConstants.CENTER);
        titulo.setForeground(new Color(250,240,245));
        titulo.setFont(new Font("Serif", Font.BOLD, 36));
        titulo.setBounds(160, 30, 320, 44);
        caja.add(titulo);

        JLabel textoUsuario = new JLabel("INGRESA TU USUARIO", SwingConstants.CENTER);
        textoUsuario.setForeground(new Color(250,240,245));
        textoUsuario.setFont(new Font("Serif", Font.PLAIN, 16));
        textoUsuario.setBounds(160, 96, 320, 24);
        caja.add(textoUsuario);

        campoUsuario = new JTextField();
        campoUsuario.setBounds(200, 126, 240, 36);
        caja.add(campoUsuario);

        JLabel textoPass = new JLabel("INGRESA TU CONTRASEÑA", SwingConstants.CENTER);
        textoPass.setForeground(new Color(250,240,245));
        textoPass.setFont(new Font("Serif", Font.PLAIN, 16));
        textoPass.setBounds(160, 180, 320, 24);
        caja.add(textoPass);

        campoPassword = new JPasswordField();
        campoPassword.setBounds(200, 210, 240, 36);
        caja.add(campoPassword);

        JButton btnRegresar = SkinUtil.fantasyButton("REGRESAR");
        btnRegresar.setBounds(24, 24, 140, 44);
        ((JPanel) getContentPane()).add(btnRegresar);
        btnRegresar.addActionListener(this::volverMenu);

        JButton btnOk = SkinUtil.fantasyButton("OK");
        btnOk.setBounds(180, 300, 120, 50);
        caja.add(btnOk);
        btnOk.addActionListener(this::hacerLogin);

        JButton btnCancelar = SkinUtil.fantasyButton("CANCELAR");
        btnCancelar.setBounds(340, 300, 120, 50);
        caja.add(btnCancelar);
        btnCancelar.addActionListener(this::limpiarCampos);

        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) { SkinUtil.fadeIn(VentanaLogin.this); }
        });
    }

    private void volverMenu(ActionEvent e) {
        SkinUtil.fadeOut(this, () -> {
            dispose();
            menuInicio.setVisible(true);
            SkinUtil.fadeIn(menuInicio);
        });
    }

    private void hacerLogin(ActionEvent e) {
        String user = campoUsuario.getText().trim();
        String pass = new String(campoPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Llene todos los campos.");
            return;
        }

        if (repo.validarLogin(user, pass)) {
            sesion.setUsuarioActual(user);
            menuInicio.abrirMenuPrincipal();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Datos incorrectos o usuario inactivo.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarCampos(ActionEvent e) {
        campoUsuario.setText("");
        campoPassword.setText("");
        campoUsuario.requestFocus();
    }
}

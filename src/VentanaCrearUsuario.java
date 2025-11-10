import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class VentanaCrearUsuario extends JFrame {

    private final MenuInicio menuInicio;
    private final Almacenamiento repo;
    private final Sesion sesion;

    private final JTextField campoUsuario;
    private final JPasswordField campoPassword;

    public VentanaCrearUsuario(MenuInicio menuInicio, Almacenamiento repo, Sesion sesion) {
        super("Crear Usuario");
        this.menuInicio = menuInicio;
        this.repo = repo;
        this.sesion = sesion;

        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        SkinUtil.makeFullscreen(this);

        JPanel caja = new JPanel(null);
        SkinUtil.skinFrameWithWallpaper(this, "/Imagenes/inicio.jpg", caja, new Dimension(640, 520));

        JLabel titulo = new JLabel("CREAR USUARIO", SwingConstants.CENTER);
        titulo.setForeground(new Color(250,240,245));
        titulo.setFont(new Font("Serif", Font.BOLD, 36));
        titulo.setBounds(160, 30, 320, 44);
        caja.add(titulo);

        JLabel textoUsuario = new JLabel("USUARIO NUEVO:", SwingConstants.CENTER);
        textoUsuario.setForeground(new Color(250,240,245));
        textoUsuario.setFont(new Font("Serif", Font.PLAIN, 16));
        textoUsuario.setBounds(160, 96, 320, 24);
        caja.add(textoUsuario);

        campoUsuario = new JTextField();
        campoUsuario.setBounds(200, 126, 240, 36);
        caja.add(campoUsuario);

        JLabel textoPass = new JLabel("NUEVA CONTRASEÑA", SwingConstants.CENTER);
        textoPass.setForeground(new Color(250,240,245));
        textoPass.setFont(new Font("Serif", Font.PLAIN, 16));
        textoPass.setBounds(160, 178, 320, 24);
        caja.add(textoPass);

        JLabel ayudaPass = new JLabel("(4 Caracteres Y Un Simbolo)", SwingConstants.CENTER);
        ayudaPass.setForeground(new Color(230,200,220));
        ayudaPass.setFont(new Font("Serif", Font.PLAIN, 14));
        ayudaPass.setBounds(160, 206, 320, 20);
        caja.add(ayudaPass);

        campoPassword = new JPasswordField();
        campoPassword.setBounds(200, 232, 240, 36);
        caja.add(campoPassword);

        JButton btnRegresar = SkinUtil.fantasyButton("REGRESAR");
        btnRegresar.setBounds(24, 24, 140, 44);
        ((JPanel) getContentPane()).add(btnRegresar);
        btnRegresar.addActionListener(this::volverMenu);

        JButton btnOk = SkinUtil.fantasyButton("OK");
        btnOk.setBounds(180, 304, 120, 50);
        caja.add(btnOk);
        btnOk.addActionListener(this::crearUsuario);

        JButton btnCancelar = SkinUtil.fantasyButton("CANCELAR");
        btnCancelar.setBounds(340, 304, 120, 50);
        caja.add(btnCancelar);
        btnCancelar.addActionListener(this::limpiarCampos);

        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) { SkinUtil.fadeIn(VentanaCrearUsuario.this); }
        });
    }

    private void volverMenu(ActionEvent e) {
        SkinUtil.fadeOut(this, () -> {
            dispose();
            menuInicio.setVisible(true);
            SkinUtil.fadeIn(menuInicio);
        });
    }

    private void crearUsuario(ActionEvent e) {
        String user = campoUsuario.getText().trim();
        String pass = new String(campoPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Llene todos los campos.");
            return;
        }

        if (repo.existeUsuario(user)) {
            JOptionPane.showMessageDialog(this, "El usuario ya existe.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean creado = repo.agregarJugador(user, pass, 0, true);
        if (creado) {
            sesion.setUsuarioActual(user);
            menuInicio.abrirMenuPrincipal();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Revise la contraseña (5 caracteres con especial).", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarCampos(ActionEvent e) {
        campoUsuario.setText("");
        campoPassword.setText("");
        campoUsuario.requestFocus();
    }
}

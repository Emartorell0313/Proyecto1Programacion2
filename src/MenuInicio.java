import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MenuInicio extends JFrame {

    private final Almacenamiento repo;
    private final Sesion sesion;

    public MenuInicio(Almacenamiento repo) {
        super("Vampire Wargame - Menú de Inicio");
        this.repo = repo;
        this.sesion = new Sesion();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        SkinUtil.makeFullscreen(this);

        JPanel caja = new JPanel(null);
        SkinUtil.skinFrameWithWallpaper(this, "/Imagenes/inicio.jpg", caja, new Dimension(600,460));

        JLabel titulo = new JLabel("VAMPIRE WARGAME", SwingConstants.CENTER);
        titulo.setForeground(new Color(250,240,245));
        titulo.setFont(new Font("Serif", Font.BOLD, 44));
        titulo.setBounds(40, 26, 520, 56);
        caja.add(titulo);

        JLabel sub = new JLabel("Menú de Inicio", SwingConstants.CENTER);
        sub.setForeground(new Color(230,200,220));
        sub.setFont(new Font("Serif", Font.PLAIN, 18));
        sub.setBounds(40, 78, 520, 28);
        caja.add(sub);

        JButton btnLogin = SkinUtil.fantasyButton("LOG IN");
        JButton btnCrear = SkinUtil.fantasyButton("CREAR PLAYER");
        JButton btnSalir  = SkinUtil.fantasyButton("SALIR");

        int bw=320,bh=56,x=(600-bw)/2;
        btnLogin.setBounds(x,140,bw,bh);
        btnCrear.setBounds(x,212,bw,bh);
        btnSalir.setBounds(x,284,bw,bh);

        caja.add(btnLogin); caja.add(btnCrear); caja.add(btnSalir);

        btnLogin.addActionListener(this::accionLogin);
        btnCrear.addActionListener(this::accionCrear);
        btnSalir.addActionListener(e -> SkinUtil.fadeOut(this, () -> System.exit(0)));

        addWindowListener(new WindowAdapter() {
            @Override public void windowOpened(WindowEvent e) { SkinUtil.fadeIn(MenuInicio.this); }
        });

        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("ESCAPE"), "exit");
        getRootPane().getActionMap().put("exit", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                SkinUtil.fadeOut(MenuInicio.this, () -> System.exit(0));
            }
        });
    }

    private void accionLogin(ActionEvent e) {
        SkinUtil.fadeOut(this, () -> {
            setVisible(false);
            VentanaLogin v = new VentanaLogin(this, repo, sesion);
            SkinUtil.fadeIn(v);
        });
    }

    private void accionCrear(ActionEvent e) {
        SkinUtil.fadeOut(this, () -> {
            setVisible(false);
            VentanaCrearUsuario v = new VentanaCrearUsuario(this, repo, sesion);
            SkinUtil.fadeIn(v);
        });
    }

    public void abrirMenuPrincipal() {
        MenuPrincipal vp = new MenuPrincipal(repo, sesion, this);
        vp.setVisible(true);
        SkinUtil.fadeIn(vp);
        setVisible(false);
    }
}

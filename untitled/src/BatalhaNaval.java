import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import javax.imageio.ImageIO;
import java.net.URL;
import java.util.Objects;

public class BatalhaNaval extends JFrame {

    static final int SZ = 500;
    static final int RNG = 10;
    static final double ST = (double) SZ / (RNG * 2);

    int vida = 5;
    boolean gameOver = false;

    String jogador;

    java.util.List<Navio> navios = new ArrayList<>();
    java.util.List<Tiro> tiros = new ArrayList<>();

    JLabel lblVida, lblInfo;
    JPanel painel;

    static class Navio {
        int xMin, xMax, yMin, yMax;
        boolean revelado = false;
        Image img;

        Navio(int xMin, int xMax, int yMin, int yMax, String imgPath) {
            this.xMin = xMin;
            this.xMax = xMax;
            this.yMin = yMin;
            this.yMax = yMax;

            try {
                this.img = ImageIO.read(
                        Objects.requireNonNull(getClass().getResource(imgPath))
                );
            } catch (Exception e) {
                System.out.println("Erro imagem: " + imgPath);
            }
        }
    }

    static class Tiro {
        int x, y;
        boolean hit;

        Tiro(int x, int y, boolean hit) {
            this.x = x;
            this.y = y;
            this.hit = hit;
        }
    }

    public BatalhaNaval() {
        setTitle("⚓ Batalha Naval Cartesiana");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        jogador = JOptionPane.showInputDialog(this, "Digite seu nome:");

        if (jogador == null || jogador.isEmpty()) {
            jogador = "Jogador";
        }

        buildUI();
        iniciar();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    void buildUI() {
        setLayout(new BorderLayout());

        JPanel top = new JPanel();
        JButton reset = new JButton("Reiniciar");

        reset.addActionListener(e -> iniciar());

        lblVida = new JLabel();
        lblInfo = new JLabel();

        top.add(reset);
        top.add(lblVida);

        add(top, BorderLayout.NORTH);

        painel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawGrid(g);
                drawNavios(g);
                drawTiros(g);
            }
        };

        painel.setPreferredSize(new Dimension(SZ, SZ));

        painel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                clique(e.getX(), e.getY());
            }
        });

        add(painel, BorderLayout.CENTER);
        add(lblInfo, BorderLayout.SOUTH);
    }

    void drawGrid(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;

        g2.setColor(Color.LIGHT_GRAY);

        for (int i = 0; i <= RNG * 2; i++) {
            int p = (int) (i * ST);
            g2.drawLine(p, 0, p, SZ);
            g2.drawLine(0, p, SZ, p);
        }

        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(SZ / 2, 0, SZ / 2, SZ);
        g2.drawLine(0, SZ / 2, SZ, SZ / 2);
    }

    void drawNavios(Graphics g) {
        for (Navio n : navios) {
            if (!n.revelado || n.img == null) continue;

            int x = (int) (SZ / 2 + n.xMin * ST);
            int y = (int) (SZ / 2 - n.yMax * ST);

            int w = (int) ((n.xMax - n.xMin + 1) * ST);
            int h = (int) ((n.yMax - n.yMin + 1) * ST);

            g.drawImage(n.img, x, y, w, h, null);
        }
    }

    void drawTiros(Graphics g) {
        for (Tiro t : tiros) {
            Point p = toCanvas(t.x, t.y);
            g.setColor(t.hit ? Color.GREEN : Color.RED);
            g.fillOval(p.x - 5, p.y - 5, 10, 10);
        }
    }

    Point toCanvas(int x, int y) {
        return new Point(
                (int) (SZ / 2 + x * ST),
                (int) (SZ / 2 - y * ST)
        );
    }

    int toGridX(int px) {
        return (int) Math.round((px - SZ / 2.0) / ST);
    }

    int toGridY(int py) {
        return (int) Math.round((SZ / 2.0 - py) / ST);
    }

    void clique(int px, int py) {
        if (gameOver) return;

        int x = toGridX(px);
        int y = toGridY(py);

        boolean hit = false;
        double menor = 999;

        for (Navio n : navios) {
            if (x >= n.xMin && x <= n.xMax && y >= n.yMin && y <= n.yMax) {
                hit = true;
                n.revelado = true;
            } else {
                double d = dist(x, y, n);
                if (d < menor) menor = d;
            }
        }

        tiros.add(new Tiro(x, y, hit));

        String msg = jogador + " → ";

        if (hit) {
            msg += "🎯 ACERTOU!";
        }

        if (menor <= 1.5) msg += " 🔥 MUITO PERTO";
        else if (menor <= 3) msg += " 🙂 PERTO";
        else if (menor <= 6) msg += " 🌫️ MÉDIO";
        else msg += " ❄️ LONGE";

        lblInfo.setText(msg);

        if (!hit) {
            vida--;
        }

        atualizarUI();

        verificarFimDeJogo();
    }

    void atualizarUI() {
        lblVida.setText("Vidas: " + vida);
        painel.repaint();
    }

    void verificarFimDeJogo() {
        boolean todosNavios = navios.stream().allMatch(n -> n.revelado);

        if (vida <= 0 || todosNavios) {
            gameOver = true;

            String mensagem = (todosNavios)
                    ? "🏆 Você venceu, " + jogador + "!"
                    : "💀 Você perdeu, " + jogador + "!";

            int op = JOptionPane.showConfirmDialog(
                    this,
                    mensagem + "\nQuer jogar novamente?",
                    "Fim de jogo",
                    JOptionPane.YES_NO_OPTION
            );

            if (op == JOptionPane.YES_OPTION) {
                iniciar();
            } else {
                System.exit(0);
            }
        }
    }

    double dist(int x, int y, Navio n) {
        double cx = (n.xMin + n.xMax) / 2.0;
        double cy = (n.yMin + n.yMax) / 2.0;

        return Math.sqrt(
                Math.pow(x - cx, 2) +
                        Math.pow(y - cy, 2)
        );
    }

    void iniciar() {
        vida = 5;
        gameOver = false;

        tiros.clear();
        navios.clear();

        navios.add(new Navio(-3, -1, -3, -1, "/navio1.png"));
        navios.add(new Navio(2, 4, 2, 4, "/navio2.png"));

        lblVida.setText("Vidas: 5");
        lblInfo.setText(jogador + " → Clique no plano!");

        painel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(BatalhaNaval::new);
    }
}
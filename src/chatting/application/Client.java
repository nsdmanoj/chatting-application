package chatting.application;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class Client implements ActionListener {

    JTextField text;
    static JPanel a1;
    static Box vertical = Box.createVerticalBox();
    static JFrame f = new JFrame();

    PrintWriter out;
    String username;

    // ===== Railway TCP Proxy =====
    private static final String SERVER_HOST = "switchback.proxy.rlwy.net";
    private static final int SERVER_PORT = 40941;

    Client() {

        // ===== ASK USERNAME =====
        username = JOptionPane.showInputDialog(
                null,
                "Enter your name:",
                "Chat Login",
                JOptionPane.PLAIN_MESSAGE);

        if (username == null || username.trim().isEmpty()) {
            username = "User" + new Random().nextInt(1000);
        }

        // ===== UI =====

        f.setLayout(null);

        JPanel p1 = new JPanel();
        p1.setBackground(new Color(7, 94, 84));
        p1.setBounds(0, 0, 450, 70);
        p1.setLayout(null);
        f.add(p1);

        JLabel name = new JLabel(username);
        name.setBounds(110, 20, 200, 30);
        name.setForeground(Color.WHITE);
        name.setFont(new Font("SAN_SERIF", Font.BOLD, 18));
        p1.add(name);

        a1 = new JPanel();
        a1.setBounds(5, 75, 440, 570);
        f.add(a1);

        text = new JTextField();
        text.setBounds(5, 655, 310, 40);
        text.setFont(new Font("SAN_SERIF", Font.PLAIN, 16));
        f.add(text);

        JButton send = new JButton("Send");
        send.setBounds(320, 655, 123, 40);
        send.setBackground(new Color(7, 94, 84));
        send.setForeground(Color.WHITE);
        send.addActionListener(this);
        f.add(send);

        f.setSize(450, 700);
        f.setLocation(600, 50);
        f.setUndecorated(true);
        f.getContentPane().setBackground(Color.WHITE);
        f.setVisible(true);

        // ===== SOCKET CONNECT =====

        try {

            Socket socket = new Socket("switchback.proxy.rlwy.net", 40941);

            out = new PrintWriter(
                    socket.getOutputStream(), true);

            BufferedReader in =
                    new BufferedReader(
                            new InputStreamReader(
                                    socket.getInputStream()));

            new Thread(() -> {
                try {
                    String msg;

                    while ((msg = in.readLine()) != null) {

                        // ignore own echoed msg
                        if (msg.startsWith(username + ":"))
                            continue;

                        JPanel panel =
                                formatLabel(msg, false);

                        JPanel left =
                                new JPanel(
                                        new BorderLayout());

                        left.add(panel,
                                BorderLayout.LINE_START);

                        vertical.add(left);
                        vertical.add(Box.createVerticalStrut(15));

                        a1.setLayout(new BorderLayout());
                        a1.add(vertical,
                                BorderLayout.PAGE_START);

                        f.validate();
                    }

                } catch (Exception e) {
                    JOptionPane.showMessageDialog(
                            f,
                            "Disconnected from server",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }).start();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    f,
                    "Cannot connect to server!\n" + e.getMessage(),
                    "Connection Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ===== SEND MESSAGE =====

    public void actionPerformed(ActionEvent ae) {

        String msg = text.getText().trim();
        if (msg.isEmpty())
            return;

        String finalMsg =
                username + ": " + msg;

        out.println(finalMsg);

        JPanel panel =
                formatLabel(finalMsg, true);

        JPanel right =
                new JPanel(new BorderLayout());

        right.add(panel,
                BorderLayout.LINE_END);

        vertical.add(right);
        vertical.add(Box.createVerticalStrut(15));

        a1.setLayout(new BorderLayout());
        a1.add(vertical,
                BorderLayout.PAGE_START);

        text.setText("");

        f.repaint();
        f.invalidate();
        f.validate();
    }

    // ===== MESSAGE BUBBLE =====

    public static JPanel formatLabel(String msg,
                                     boolean sent) {

        JPanel panel =
                new JPanel();

        panel.setLayout(
                new BoxLayout(panel,
                        BoxLayout.Y_AXIS));

        JLabel output =
                new JLabel(
                        "<html><p style=\"width:150px\">"
                                + msg +
                                "</p></html>");

        output.setFont(
                new Font("Tahoma",
                        Font.PLAIN,
                        16));

        if (sent) {
            output.setBackground(
                    new Color(37, 211, 102));
        } else {
            output.setBackground(Color.WHITE);
        }

        output.setOpaque(true);
        output.setBorder(
                new EmptyBorder(
                        10, 15,
                        10, 15));

        panel.add(output);

        SimpleDateFormat sdf =
                new SimpleDateFormat("HH:mm");

        JLabel time =
                new JLabel(
                        sdf.format(
                                new Date()));

        panel.add(time);

        return panel;
    }

    public static void main(String[] args) {
        new Client();
    }
}

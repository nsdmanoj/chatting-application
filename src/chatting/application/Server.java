package chatting.application;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.*;
import java.net.*;
import java.io.*;
import java.util.concurrent.*;

public class Server implements ActionListener {

    JTextField text;
    JPanel a1;
    static Box vertical = Box.createVerticalBox();
    static JFrame f = new JFrame();

    // Broadcast to all clients
    static Set<DataOutputStream> clients =
            ConcurrentHashMap.newKeySet();

    Server() {

        f.setLayout(null);

        JPanel p1 = new JPanel();
        p1.setBackground(new Color(7, 94, 84));
        p1.setBounds(0, 0, 450, 70);
        p1.setLayout(null);
        f.add(p1);

        JLabel name = new JLabel("SERVER");
        name.setBounds(110, 20, 200, 18);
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
        f.setLocation(200, 50);
        f.setVisible(true);
    }

    // ================= GUI SEND =================

    public void actionPerformed(ActionEvent ae) {

        try {
            String out = text.getText();

            if (out.trim().isEmpty()) return;

            broadcast("SERVER:" + out);

            text.setText("");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= MESSAGE FORMAT =================

    public static JPanel formatLabel(String out) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel output = new JLabel("<html><p style=\"width: 150px\">" +
                out + "</p></html>");

        output.setFont(new Font("Tahoma", Font.PLAIN, 16));
        output.setBackground(new Color(230, 230, 230));
        output.setOpaque(true);
        output.setBorder(new EmptyBorder(15, 15, 15, 50));

        panel.add(output);

        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf =
                new SimpleDateFormat("HH:mm");

        JLabel time = new JLabel(sdf.format(cal.getTime()));
        panel.add(time);

        return panel;
    }

    // ================= BROADCAST =================

    static void broadcast(String msg) {

        for (DataOutputStream dout : clients) {
            try {
                dout.writeUTF(msg);
                dout.flush();
            } catch (Exception e) {
                clients.remove(dout);
            }
        }
    }

    // ================= MAIN =================

    public static void main(String[] args) {

        new Server();

        try {

            int port = Integer.parseInt(
                    System.getenv()
                            .getOrDefault("PORT", "6001"));

            ServerSocket serverSocket =
                    new ServerSocket(port);

            System.out.println(
                    "Server started on port " + port);

            while (true) {

                Socket socket =
                        serverSocket.accept();

                DataInputStream din =
                        new DataInputStream(
                                socket.getInputStream());

                DataOutputStream dout =
                        new DataOutputStream(
                                socket.getOutputStream());

                clients.add(dout);

                // Each client handled in new thread
                new Thread(() -> {

                    try {
                        while (true) {

                            String msg =
                                    din.readUTF();

                            System.out.println(
                                    "Received: " + msg);

                            broadcast(msg);
                        }

                    } catch (Exception e) {
                        clients.remove(dout);
                        try {
                            socket.close();
                        } catch (IOException ex) {
                        }
                    }

                }).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

package chatting.application;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.text.*;
import java.net.*;
import java.io.*;

public class Client implements ActionListener {

    JTextField text;
    static JPanel a1;
    static Box vertical = Box.createVerticalBox();

    static JFrame f = new JFrame();
    static DataOutputStream dout;

    static String username;

    Client() {

        f.setLayout(null);

        JPanel p1 = new JPanel();
        p1.setBackground(new Color(7, 94, 84));
        p1.setBounds(0, 0, 450, 70);
        p1.setLayout(null);
        f.add(p1);

        JLabel name = new JLabel(username);
        name.setBounds(110, 15, 200, 18);
        name.setForeground(Color.WHITE);
        name.setFont(new Font("SAN_SERIF", Font.BOLD, 18));
        p1.add(name);

        JLabel status = new JLabel("Online");
        status.setBounds(110, 35, 100, 18);
        status.setForeground(Color.WHITE);
        status.setFont(new Font("SAN_SERIF", Font.BOLD, 14));
        p1.add(status);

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
        send.setFont(new Font("SAN_SERIF", Font.PLAIN, 16));
        f.add(send);

        f.setSize(450, 700);
        f.setLocation(800, 50);
        f.setUndecorated(true);
        f.getContentPane().setBackground(Color.WHITE);
        f.setVisible(true);
    }

    // ================= SEND =================

    public void actionPerformed(ActionEvent ae) {

        try {

            String out = text.getText();

            if (out.trim().isEmpty()) return;

            dout.writeUTF(username + ":" + out);

            text.setText("");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= FORMAT MESSAGE =================

    public static JPanel formatLabel(String out, boolean isMine) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel output = new JLabel("<html><p style=\"width: 150px\">" + out + "</p></html>");
        output.setFont(new Font("Tahoma", Font.PLAIN, 16));

        if (isMine) {
            output.setBackground(new Color(37, 211, 102)); // green
        } else {
            output.setBackground(Color.WHITE); // received
        }

        output.setOpaque(true);
        output.setBorder(new EmptyBorder(15, 15, 15, 50));

        panel.add(output);

        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");

        JLabel time = new JLabel(sdf.format(cal.getTime()));
        panel.add(time);

        return panel;
    }

    // ================= MAIN =================

    public static void main(String[] args) {

        username = JOptionPane.showInputDialog("Enter your name:");

        if (username == null || username.trim().isEmpty()) {
            username = "User" + new Random().nextInt(1000);
        }

        new Client();

        try {

            Socket s = new Socket("127.0.0.1", 6001);

            DataInputStream din = new DataInputStream(s.getInputStream());
            dout = new DataOutputStream(s.getOutputStream());

            while (true) {

                String msg = din.readUTF();

                boolean isMine = msg.startsWith(username + ":");

                JPanel panel = formatLabel(msg, isMine);

                JPanel wrapper = new JPanel(new BorderLayout());

                if (isMine) {
                    wrapper.add(panel, BorderLayout.LINE_END);
                } else {
                    wrapper.add(panel, BorderLayout.LINE_START);
                }

                vertical.add(wrapper);
                vertical.add(Box.createVerticalStrut(15));

                a1.setLayout(new BorderLayout());
                a1.add(vertical, BorderLayout.PAGE_START);

                f.validate();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

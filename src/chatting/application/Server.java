package chatting.application;

import java.io.*;
import java.net.*;
import java.util.*;

public class Server {

    // List of all connected clients
    static Vector<ClientHandler> clients = new Vector<>();

    public static void main(String[] args) {

        System.out.println("Server started on port 6001...");

        try {
            ServerSocket serverSocket = new ServerSocket(6001);

            while (true) {

                Socket socket = serverSocket.accept();
                System.out.println("New client connected: " + socket);

                ClientHandler handler = new ClientHandler(socket);
                clients.add(handler);

                handler.start();   // NEW THREAD
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= CLIENT HANDLER =================

    static class ClientHandler extends Thread {

        Socket socket;
        DataInputStream din;
        DataOutputStream dout;

        ClientHandler(Socket socket) {

            this.socket = socket;

            try {
                din = new DataInputStream(socket.getInputStream());
                dout = new DataOutputStream(socket.getOutputStream());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        @Override
        public void run() {

            try {
                while (true) {

                    String msg = din.readUTF();
                    System.out.println("Message: " + msg);

                    broadcast(msg);
                }

            } catch (Exception e) {
                System.out.println("Client disconnected: " + socket);

            } finally {
                cleanup();
            }
        }

        // Send message to ALL clients
        void broadcast(String msg) {

            for (ClientHandler ch : clients) {
                try {
                    ch.dout.writeUTF(msg);
                } catch (Exception e) {
                    System.out.println("Failed sending to client");
                }
            }
        }

        // Remove disconnected client
        void cleanup() {

            try {
                clients.remove(this);

                if (socket != null) socket.close();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

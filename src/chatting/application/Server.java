package chatting.application;

import java.io.*;
import java.net.*;
import java.util.*;

public class Server {

    private static Set<ClientHandler> clients =
            Collections.synchronizedSet(new HashSet<>());

    public static void main(String[] args) {

        int port = Integer.parseInt(
                System.getenv().getOrDefault("PORT", "6001"));

        System.out.println("Server starting on port " + port);

        try {

            ServerSocket serverSocket =
                    new ServerSocket(
                            port,
                            50,
                            InetAddress.getByName("0.0.0.0"));

            while (true) {

                Socket socket = serverSocket.accept();
                System.out.println("Client connected: " + socket);

                ClientHandler handler =
                        new ClientHandler(socket);

                clients.add(handler);
                new Thread(handler).start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    static void broadcast(String msg,
                          ClientHandler exclude) {

        synchronized (clients) {

            for (ClientHandler c : clients) {

                if (c != exclude) {
                    c.send(msg);
                }
            }
        }
    }

    static void remove(ClientHandler c) {

        clients.remove(c);
        System.out.println("Client disconnected");
    }

    static class ClientHandler
            implements Runnable {

        Socket socket;
        BufferedReader in;
        PrintWriter out;

        ClientHandler(Socket socket) {

            this.socket = socket;

            try {

                in =
                        new BufferedReader(
                                new InputStreamReader(
                                        socket.getInputStream()));

                out =
                        new PrintWriter(
                                socket.getOutputStream(),
                                true);

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        public void run() {

            try {

                String msg;

                while ((msg = in.readLine()) != null) {

                    System.out.println("Received: " + msg);

                    Server.broadcast(msg, this);
                }

            } catch (IOException e) {

                System.out.println("Client left.");

            } finally {

                Server.remove(this);

                try {
                    socket.close();
                } catch (Exception ignored) {}
            }
        }

        void send(String msg) {
            out.println(msg);
        }
    }
}

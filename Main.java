package com.devisri.sms;

import com.sun.net.httpserver.HttpServer;

import java.net.InetSocketAddress;

/** Starts the web server. Open http://localhost:8080 in your browser. */
public class Main {

    public static void main(String[] args) throws Exception {
        int port = 8080;

        Database.init();

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", new StudentController(new StudentDao()));
        server.start();

        System.out.println("Student Management System running at http://localhost:" + port);
    }
}

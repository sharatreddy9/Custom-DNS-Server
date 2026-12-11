
package com.dns;

public class Main {

    public static void main(String[] args) {

        System.out.println("Starting Custom DNS Server...");

        try {

            DNSServer dnsServer = new DNSServer();

            dnsServer.start();

        } catch (Exception e) {

            System.out.println(
                    "Failed to start DNS Server: "
                    + e.getMessage()
            );
        }
    }
}

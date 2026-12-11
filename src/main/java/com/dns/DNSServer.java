
package com.dns;

import org.xbill.DNS.ARecord;
import org.xbill.DNS.DClass;
import org.xbill.DNS.Flags;
import org.xbill.DNS.Message;
import org.xbill.DNS.Name;
import org.xbill.DNS.Rcode;
import org.xbill.DNS.Section;
import org.xbill.DNS.Type;
import org.xbill.DNS.Record;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Arrays;

public class DNSServer {

    private static final int PORT = 5300;
    private static final long CACHE_TTL = 60;

    private final DNSCache dnsCache;
    private final DNSForwarder dnsForwarder;

    public DNSServer() throws Exception {
        dnsCache = new DNSCache();
        dnsForwarder = new DNSForwarder();
    }

    public void start() {

        try (DatagramSocket socket = new DatagramSocket(PORT)) {

            System.out.println("================================");
            System.out.println("       CUSTOM DNS SERVER");
            System.out.println("================================");
            System.out.println("DNS Server started successfully!");
            System.out.println("Listening on UDP port: " + PORT);

            while (true) {

                byte[] buffer = new byte[512];

                DatagramPacket request = new DatagramPacket(
                        buffer,
                        buffer.length
                );

                socket.receive(request);

                try {
                    handleRequest(socket, request);
                } catch (Exception e) {
                    System.out.println(
                            "Request processing error: " + e.getMessage()
                    );
                }
            }

        } catch (Exception e) {
            System.out.println("DNS Server error: " + e.getMessage());
        }
    }

    private void handleRequest(
            DatagramSocket socket,
            DatagramPacket request
    ) throws Exception {

        byte[] data = Arrays.copyOfRange(
                request.getData(),
                request.getOffset(),
                request.getOffset() + request.getLength()
        );

        Message query = new Message(data);

        Record question = query.getQuestion();

        if (question == null) {
            System.out.println("Invalid DNS request.");
            return;
        }

        Name domainName = question.getName();

        String domain = domainName.toString();

        if (domain.endsWith(".")) {
            domain = domain.substring(0, domain.length() - 1);
        }

        domain = domain.toLowerCase();

        System.out.println("\nRequested Domain: " + domain);

        Message response = new Message(query.getHeader().getID());

        response.getHeader().setFlag(Flags.QR);
        response.getHeader().setFlag(Flags.RA);

        if (query.getHeader().getFlag(Flags.RD)) {
            response.getHeader().setFlag(Flags.RD);
        }

        response.addRecord(question, Section.QUESTION);

        if (question.getType() != Type.A
                || question.getDClass() != DClass.IN) {

            response.getHeader().setRcode(Rcode.NOTIMP);

        } else {

            String ip = dnsCache.get(domain);
            String cacheStatus;

            if (ip != null) {

                cacheStatus = "HIT";

                System.out.println("CACHE HIT: " + ip);

            } else {

                cacheStatus = "MISS";

                System.out.println("CACHE MISS");
                System.out.println("Forwarding request...");

                ip = dnsForwarder.resolveDomain(domain);

                if (ip != null && !ip.equals("No IPv4 address found")) {

                    dnsCache.add(domain, ip, CACHE_TTL);

                    System.out.println("Resolved IP: " + ip);

                } else {

                    response.getHeader().setRcode(Rcode.SERVFAIL);
                    ip = null;
                }
            }

            if (ip != null) {

                ARecord answer = new ARecord(
                        domainName,
                        DClass.IN,
                        CACHE_TTL,
                        InetAddress.getByName(ip)
                );

                response.addRecord(answer, Section.ANSWER);

                response.getHeader().setRcode(Rcode.NOERROR);
            }

            DNSLogger.logQuery(
                    domain,
                    ip != null ? ip : "N/A",
                    cacheStatus,
                    ip != null ? "SUCCESS" : "FAILED"
            );
        }

        byte[] responseData = response.toWire();

        DatagramPacket reply = new DatagramPacket(
                responseData,
                responseData.length,
                request.getAddress(),
                request.getPort()
        );

        socket.send(reply);

        System.out.println("DNS response sent to client.");
    }
}

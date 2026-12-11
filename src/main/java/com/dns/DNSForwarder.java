
package com.dns;

import org.xbill.DNS.Message;
import org.xbill.DNS.Name;
import org.xbill.DNS.Record;
import org.xbill.DNS.Type;
import org.xbill.DNS.DClass;
import org.xbill.DNS.SimpleResolver;

import java.net.InetAddress;

public class DNSForwarder {

    private final SimpleResolver resolver;

    public DNSForwarder() throws Exception {
        resolver = new SimpleResolver("8.8.8.8");
        resolver.setPort(53);
        resolver.setTimeout(java.time.Duration.ofSeconds(5));
    }

    public String resolveDomain(String domain) {

        try {
            Name name = Name.fromString(domain + ".");

            Record question = Record.newRecord(
                    name,
                    Type.A,
                    DClass.IN
            );

            Message query = Message.newQuery(question);

            Message response = resolver.send(query);

            Record[] answers =
                    response.getSectionArray(org.xbill.DNS.Section.ANSWER);

            for (Record answer : answers) {
                if (answer.getType() == Type.A) {
                    return answer.rdataToString();
                }
            }

            return "No IPv4 address found";

        } catch (Exception e) {
            System.out.println("DNS forwarding error: " + e.getMessage());
            return null;
        }
    }
}

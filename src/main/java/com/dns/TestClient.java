
package com.dns;

import org.xbill.DNS.Message;
import org.xbill.DNS.Name;
import org.xbill.DNS.Record;
import org.xbill.DNS.Type;
import org.xbill.DNS.DClass;
import org.xbill.DNS.SimpleResolver;
import org.xbill.DNS.Section;

public class TestClient {

    public static void main(String[] args) {

        try {

            // Connect to our local DNS server
            SimpleResolver resolver =
                    new SimpleResolver("127.0.0.1");

            resolver.setPort(5300);
            resolver.setTimeout(
                    java.time.Duration.ofSeconds(10)
            );

            // Domain name to resolve
            String domain = "google.com";

            // Create DNS question
            Name name = Name.fromString(domain + ".");

            Record question = Record.newRecord(
                    name,
                    Type.A,
                    DClass.IN
            );

            Message query = Message.newQuery(question);

            System.out.println("================================");
            System.out.println("         DNS CLIENT");
            System.out.println("================================");

            System.out.println("Sending DNS request...");
            System.out.println("Domain: " + domain);

            // Send request to local DNS server
            Message response = resolver.send(query);

            System.out.println("\nDNS Response received!");

            // Display response records
            Record[] answers =
                    response.getSectionArray(Section.ANSWER);

            if (answers.length > 0) {

                for (Record answer : answers) {
                    System.out.println(
                            "Resolved IP: " + answer.rdataToString()
                    );
                }

            } else {

                System.out.println("No DNS answer found.");
                System.out.println(
                        "Response code: "
                        + response.getHeader().getRcode()
                );
            }

        } catch (Exception e) {

            System.out.println(
                    "DNS Client error: " + e.getMessage()
            );
        }
    }
}

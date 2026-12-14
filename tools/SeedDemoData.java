import java.util.List;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;

public class SeedDemoData {

    private static final int ORDER_COUNT = 24;

    private static final List<String> SENDERS = List.of(
        "Muster Maschinenbau GmbH",
        "Alb Metallwaren GmbH",
        "Donau Elektrotechnik AG");

    private static final List<Recipient> RECIPIENTS = List.of(
        new Recipient("Werkstatt Beispiel GmbH", "Industriestraße 12", "86150", "Augsburg"),
        new Recipient("Autohaus Muster KG", "Neue Straße 5", "89073", "Ulm"),
        new Recipient("Bäckerei Beispiel", "Hauptstraße 21", "89231", "Neu-Ulm"),
        new Recipient("Elektro Muster GmbH", "Bahnhofstraße 8", "73033", "Göppingen"),
        new Recipient("Möbelhaus Beispiel GmbH", "Gewerbestraße 3", "88400", "Biberach an der Riß"),
        new Recipient("Praxis Dr. Muster", "Marktplatz 2", "89522", "Heidenheim an der Brenz"),
        new Recipient("Sanitär Beispiel GmbH", "Daimlerstraße 17", "70372", "Stuttgart"),
        new Recipient("Landtechnik Muster", "Dorfstraße 9", "87700", "Memmingen"));

    // Strings, not numbers: the JSON gets exactly these digits.
    private static final List<Load> LOADS = List.of(
        new Load("0.4", 120),
        new Load("0.8", 380),
        new Load("1.2", 650),
        new Load("1.6", 900),
        new Load("2.0", 1400),
        new Load("2.4", 2000));

    private static final String ORDER_JSON = """
        {
            "deliveryNoteNumber": "%s",
            "sender": { "name": "%s" },
            "recipient": {
                "name": "%s",
                "address": { "street": "%s", "zip": "%s", "city": "%s" }
            },
            "load": { "loadingMeters": %s, "weightKg": %d },
            "product": "STANDARD"
        }
        """;

    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length != 1) {
            System.err.println("Usage: java tools/SeedDemoData.java <base-url>");
            System.err.println("Example: java tools/SeedDemoData.java http://localhost:8080");
            System.exit(2);
        }
        var endpoint = URI.create(args[0]).resolve("/api/v1/inbound/erp");
        var client = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_1_1)
            .connectTimeout(Duration.ofSeconds(10))
            .build();

        int created = 0;
        int existing = 0;
        int failed = 0;
        for (int i = 0; i < ORDER_COUNT; i++) {
            var deliveryNoteNumber = "DEMO-%04d".formatted(i + 1);
            var sender = SENDERS.get(i % SENDERS.size());
            var recipient = RECIPIENTS.get(i % RECIPIENTS.size());
            var load = LOADS.get(i % LOADS.size());
            var json = ORDER_JSON.formatted(
                deliveryNoteNumber,
                sender,
                recipient.name(),
                recipient.street(),
                recipient.zip(),
                recipient.city(),
                load.loadingMeters(),
                load.weightKg());

            var request = HttpRequest.newBuilder(endpoint)
                .timeout(Duration.ofMinutes(2))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
            var response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.printf("%s  zip %s  %d  %s%n",
                deliveryNoteNumber, recipient.zip(), response.statusCode(), response.body());
            switch (response.statusCode()) {
                case 201 -> created++;
                case 200 -> existing++;
                case 409 -> {
                    failed++;
                    System.out.println("  The data differs from the stored shipment. Revert the data change or start with an empty database.");
                }
                default -> failed++;
            }
        }

        System.out.printf("Created: %d, already registered: %d, failed: %d%n", created, existing, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private record Recipient(String name, String street, String zip, String city) {
    }

    private record Load(String loadingMeters, int weightKg) {
    }

}

import java.time.Instant;

public class generate_events {
    public static void main(String[] args) {
        int count = 1000;

        Instant baseEventTime = Instant.parse("2020-01-01T10:00:00Z");
        Instant baseReceivedTime = Instant.parse("2020-01-01T10:00:01Z");

        System.out.println("[");

        for (int i = 1; i <= count; i++) {
            String eventId = "E-" + i;

            // Spread events by seconds
            Instant eventTime = baseEventTime.plusSeconds(i);
            Instant receivedTime = baseReceivedTime.plusSeconds(i);

            String machineId = "M-" + String.format("%03d", (i % 10) + 1); // M-001 to M-010

            int durationMs = 1000 + (i % 500); // 1000-1499
            int defectCount = (i % 5 == 0) ? 1 : 0; // every 5th event has defect

            System.out.println("  {");
            System.out.println("    \"eventId\": \"" + eventId + "\",");
            System.out.println("    \"eventTime\": \"" + eventTime.toString().replace("Z", ".000Z") + "\",");
            System.out.println("    \"receivedTime\": \"" + receivedTime.toString().replace("Z", ".000Z") + "\",");
            System.out.println("    \"machineId\": \"" + machineId + "\",");
            System.out.println("    \"durationMs\": " + durationMs + ",");
            System.out.println("    \"defectCount\": " + defectCount);
            System.out.print("  }");

            if (i < count) System.out.println(",");
            else System.out.println();
        }

        System.out.println("]");
    }
}

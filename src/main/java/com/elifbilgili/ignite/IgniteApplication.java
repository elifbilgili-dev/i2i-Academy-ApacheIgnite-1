package com.elifbilgili.ignite;

import java.util.List;
import java.util.Random;

import org.apache.ignite.client.IgniteClient;
import org.apache.ignite.sql.ResultSet;
import org.apache.ignite.sql.SqlRow;

public class IgniteApplication {

    public static void main(String[] args) {
        try (IgniteClient client = IgniteClient.builder()
                .addresses("127.0.0.1:10800")
                .build()) {

            createTable(client);
            clearTable(client);
            insertSubscribers(client);
            updateUsageValues(client);
            printSubscribers(client);

        } catch (Exception exception) {
            System.out.println("Error: " + exception.getMessage());
        }
    }

    private static void createTable(IgniteClient client) {
        String createTableQuery = """
                CREATE TABLE IF NOT EXISTS Subscriber (
                    customerId INT PRIMARY KEY,
                    dataUsage DOUBLE,
                    smsUsage INT,
                    callUsage INT
                )
                """;

        client.sql().execute(null, createTableQuery);
    }

    private static void clearTable(IgniteClient client) {
        client.sql().execute(null, "DELETE FROM Subscriber");
    }

    private static void insertSubscribers(IgniteClient client) {
        List<Subscriber> subscribers = List.of(
                new Subscriber(1, 0.0, 0, 0),
                new Subscriber(2, 0.0, 0, 0),
                new Subscriber(3, 0.0, 0, 0),
                new Subscriber(4, 0.0, 0, 0),
                new Subscriber(5, 0.0, 0, 0)
        );

        for (Subscriber subscriber : subscribers) {
            client.sql().execute(
                    null,
                    "INSERT INTO Subscriber (customerId, dataUsage, smsUsage, callUsage) VALUES (?, ?, ?, ?)",
                    subscriber.getCustomerId(),
                    subscriber.getDataUsage(),
                    subscriber.getSmsUsage(),
                    subscriber.getCallUsage()
            );
        }
    }

    private static void updateUsageValues(IgniteClient client) {
        Random random = new Random();

        for (int customerId = 1; customerId <= 5; customerId++) {
            Subscriber subscriber = getSubscriber(client, customerId);

            if (subscriber == null) {
                continue;
            }

            double addedDataUsage = 100 + random.nextInt(901);
            int addedSmsUsage = random.nextInt(51);
            int addedCallUsage = 10 + random.nextInt(111);

            double updatedDataUsage = subscriber.getDataUsage() + addedDataUsage;
            int updatedSmsUsage = subscriber.getSmsUsage() + addedSmsUsage;
            int updatedCallUsage = subscriber.getCallUsage() + addedCallUsage;

            client.sql().execute(
                    null,
                    "UPDATE Subscriber SET dataUsage = ?, smsUsage = ?, callUsage = ? WHERE customerId = ?",
                    updatedDataUsage,
                    updatedSmsUsage,
                    updatedCallUsage,
                    customerId
            );
        }
    }

    private static Subscriber getSubscriber(IgniteClient client, int customerId) {
        try (ResultSet<SqlRow> resultSet = client.sql().execute(
                null,
                "SELECT customerId, dataUsage, smsUsage, callUsage FROM Subscriber WHERE customerId = ?",
                customerId
        )) {
            if (resultSet.hasNext()) {
                SqlRow row = resultSet.next();

                return new Subscriber(
                        row.intValue("CUSTOMERID"),
                        row.doubleValue("DATAUSAGE"),
                        row.intValue("SMSUSAGE"),
                        row.intValue("CALLUSAGE")
                );
            }
        }

        return null;
    }

    private static void printSubscribers(IgniteClient client) {
        try (ResultSet<SqlRow> resultSet = client.sql().execute(
                null,
                "SELECT customerId, dataUsage, smsUsage, callUsage FROM Subscriber ORDER BY customerId"
        )) {
            System.out.println("Final subscriber usage values:");

            while (resultSet.hasNext()) {
                SqlRow row = resultSet.next();

                System.out.println(
                        "Customer ID: " + row.intValue("CUSTOMERID")
                                + " | Data Usage: " + row.doubleValue("DATAUSAGE") + " MB"
                                + " | SMS Usage: " + row.intValue("SMSUSAGE")
                                + " | Call Usage: " + row.intValue("CALLUSAGE") + " minutes"
                );
            }
        }
    }
}
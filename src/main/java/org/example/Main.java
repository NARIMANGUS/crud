package org.example;

public class Main {
    public static void main(String[] args) {
        Runnable error = () -> {
            throw new IllegalArgumentException("Ошибка");
        };

        execute(error);
    }
    public static void execute(Runnable action) {
        System.out.println("Started");
        try {

            action.run();
            System.out.println("Test failed");

        } catch (IllegalArgumentException e) {
            System.out.println("Test passed");
        }

        System.out.println("Stopped");

    }

}

/*
"""
CREATE TABLE IF NOT EXISTS servers (
   id UUID PRIMARY KEY,
   ipv4_address VARCHAR(15) NOT NULL,
   ipv6_address VARCHAR(45),
   name VARCHAR(50) NOT NULL CHECK (CHAR_LENGTH(name) >= 3),
   description VARCHAR(255) NOT NULL CHECK (CHAR_LENGTH(description) > 0),
   country TEXT NOT NULL CHECK (CHAR_LENGTH(country) > 0),
   provider TEXT NOT NULL CHECK (CHAR_LENGTH(provider) > 0),
   cpu_cores INTEGER NOT NULL CHECK (cpu_cores > 0),
   ram_mb INTEGER NOT NULL CHECK (ram_mb > 0),
   disk_gb INTEGER NOT NULL CHECK (disk_gb > 0),
   monthly_cost NUMERIC(10, 2) NOT NULL CHECK (monthly_cost >= 0),
   status VARCHAR(10) NOT NULL DEFAULT 'UNKNOWN' CHECK (status IN ('ONLINE', 'OFFLINE', 'UNKNOWN')),
   created_at TIMESTAMPTZ NOT NULL,
   updated_at TIMESTAMPTZ NOT NULL CHECK (updated_at >= created_at)
   );

"""

 */
package com.ankita.banking;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseCheck {
    public static void main(String[] args) {
        String url = "jdbc:postgresql://db.hgnorboezhcbuitbgwpb.supabase.co:5432/postgres";
        String user = "postgres";
        String password = "IEi1qfBjlWPDTxzp";

        System.out.println("Connecting to database: " + url);

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("Connection successful!");

            System.out.println("Existing tables in 'public' schema:");
            String query = "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public'";
            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(query)) {

                boolean fond = false;
                while (rs.next()) {
                    System.out.println(" - " + rs.getString("table_name"));
                    fond = true;
                }
                if (!fond) {
                    System.out.println("No tables found in public schema.");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

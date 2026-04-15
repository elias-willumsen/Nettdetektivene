package edu.ntnu.idi.idatt.idatt2106_2026_09;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main class for spring application
 */
@SpringBootApplication
public class SystemApplication {
    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.configure()
                .directory("..")
                .load();
        System.setProperty("DB_USERNAME", dotenv.get("DB_USERNAME"));
        System.setProperty("DB_PASSWORD", dotenv.get("DB_PASSWORD"));


        SpringApplication.run(SystemApplication.class, args);
    }
}

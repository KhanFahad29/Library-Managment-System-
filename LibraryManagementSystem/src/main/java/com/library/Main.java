package com.library;

import com.library.util.DatabaseInitializer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Main {

    public static void main(String[] args) {

        DatabaseInitializer.createTables();

        SpringApplication.run(Main.class, args);
    }
}

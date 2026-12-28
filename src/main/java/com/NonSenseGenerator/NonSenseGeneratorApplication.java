package com.NonSenseGenerator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// This is the main class that starts everything
// Spring Boot makes it easy to run the app
@SpringBootApplication  // it does all the setup stuff, I didn't look into it in detail.
public class NonSenseGeneratorApplication {
        public static void main(String[] args) {
                // This line starts the whole application
                SpringApplication.run(NonSenseGeneratorApplication.class, args);
        }
}

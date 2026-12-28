package com.NonSenseGenerator;

import com.NonSenseGenerator.personal.PersonalStartup;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class NonSenseGeneratorApplication {
    public static void main(String[] args) {
        SpringApplication application = new SpringApplication(NonSenseGeneratorApplication.class);
        application.addListeners(new PersonalStartup());
        application.run(args);
    }
}

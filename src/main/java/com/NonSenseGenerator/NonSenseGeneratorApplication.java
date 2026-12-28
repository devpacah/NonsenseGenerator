package com.NonSenseGenerator;

import com.NonSenseGenerator.desktop.DesktopLauncher;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class NonSenseGeneratorApplication {
    public static void main(String[] args) {
        // The packages made by packaging/package.sh set this property
        if (Boolean.getBoolean("nonsense.desktop")) {
            DesktopLauncher.launch(args);
        } else {
            SpringApplication.run(NonSenseGeneratorApplication.class, args);
        }
    }
}

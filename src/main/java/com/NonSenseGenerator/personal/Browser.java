package com.NonSenseGenerator.personal;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

/** Opens a page in the default browser. */
final class Browser {

    private Browser() {
    }

    static void open(String url) {
        String system = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        List<String> command = system.startsWith("windows") ? List.of("rundll32", "url.dll,FileProtocolHandler", url)
                : system.startsWith("mac") ? List.of("open", url) : List.of("xdg-open", url);
        try {
            new ProcessBuilder(command).redirectErrorStream(true)
                    .redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
        } catch (IOException e) {
            System.out.println("The browser could not be opened. Please open " + url + " yourself.");
        }
    }
}

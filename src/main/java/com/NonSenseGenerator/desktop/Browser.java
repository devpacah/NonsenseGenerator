package com.NonSenseGenerator.desktop;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;

/** Opens a page in the default browser. */
final class Browser {

    private static final Logger logger = LoggerFactory.getLogger(Browser.class);

    private Browser() {
    }

    static void open(String url) {
        try {
            if (System.getProperty("os.name").startsWith("Linux")) {
                // Java only knows how to do this on GNOME; xdg-open works on every desktop
                new ProcessBuilder("xdg-open", url).redirectErrorStream(true)
                        .redirectOutput(ProcessBuilder.Redirect.DISCARD).start();
            } else {
                Desktop.getDesktop().browse(URI.create(url));
            }
        } catch (IOException | RuntimeException e) {
            logger.warn("Could not open the browser. Open {} yourself.", url);
        }
    }
}

package com.eventsphere.cli;

import com.eventsphere.service.BookingEngine;
import com.eventsphere.service.OopTraceLogger;
import com.eventsphere.service.PersistenceService;
import com.eventsphere.ui.EventSphereFrame;

import javax.swing.SwingUtilities;

/**
 * Application entry point for EventSphere Studio.
 * Usage:
 *   java com.eventsphere.cli.Main            -> Launches Desktop Studio + auto-opens BookMyShow Web UI
 *   java com.eventsphere.cli.Main --cli      -> Launches Interactive Console Mode
 *   java com.eventsphere.cli.Main --oop-demo -> Runs OOP Showcase and exits
 */
public final class Main {

    private Main() {}

    public static void main(String[] args) {
        if (args.length > 0 && "--oop-demo".equalsIgnoreCase(args[0])) {
            new OopShowcaseRunner().run();
            return;
        }

        BookingEngine engine = PersistenceService.loadOrCreateSample();

        if (args.length > 0 && "--cli".equalsIgnoreCase(args[0])) {
            new ConsoleRunner(engine).start();
            return;
        }

        OopTraceLogger.getInstance().setMirrorToStdout(true);
        SwingUtilities.invokeLater(() -> {
            EventSphereFrame frame = new EventSphereFrame(engine, true);
            frame.setVisible(true);
        });
    }
}

package com.eventsphere.cli;

import com.eventsphere.exception.EventSphereException;
import com.eventsphere.model.event.AbstractEvent;
import com.eventsphere.model.event.ConcertEvent;
import com.eventsphere.model.event.SportsMatchEvent;
import com.eventsphere.model.event.TechConferenceEvent;
import com.eventsphere.model.event.WorkshopEvent;
import com.eventsphere.model.participant.GeneralParticipant;
import com.eventsphere.model.participant.Participant;
import com.eventsphere.model.participant.StudentParticipant;
import com.eventsphere.model.participant.VipMemberParticipant;
import com.eventsphere.model.ticket.SeatTier;
import com.eventsphere.model.ticket.TicketCategory;
import com.eventsphere.payment.Auditable;
import com.eventsphere.payment.CreditCardPayment;
import com.eventsphere.payment.PaymentMethod;
import com.eventsphere.payment.UpiPayment;
import com.eventsphere.service.OopTraceLogger;

import java.time.LocalDateTime;

/**
 * Standalone demonstration of every Java OOP pillar required by Topic #16
 * and the reference AbstractClassDemo / InterfaceDemo patterns.
 */
public class OopShowcaseRunner {

    public void run() {
        OopTraceLogger.getInstance().setMirrorToStdout(true);
        System.out.println("\n================ EVENTSPHERE OOP SHOWCASE ================");

        System.out.println("\n--- 1. Multi-level Constructor Chaining & Abstract Classes ---");
        AbstractEvent[] catalog = {
                new ConcertEvent("E-1", "Aurora Live", "Arena A", LocalDateTime.now().plusDays(5),
                        1000, 4, 4, "Main Stage", "Aurora", "Electronic", true),
                new TechConferenceEvent("E-2", "Java Summit", "Hall B", LocalDateTime.now().plusDays(7),
                        800, 4, 4, "Keynote Hall", "Dev Panel", 3, true),
                new SportsMatchEvent("E-3", "Derby Cup", "Stadium", LocalDateTime.now().plusDays(9),
                        600, 4, 4, "Titans", "Royals", true),
                new WorkshopEvent("E-4", "OOP Lab", "Lab 1", LocalDateTime.now().plusDays(3),
                        500, 4, 4, "Prof. Rao", "Beginner", 100)
        };

        System.out.println("\n--- 2. Dynamic Method Dispatch & Object.toString() Override ---");
        for (AbstractEvent ev : catalog) {
            System.out.println(ev); // Calls overridden toString()
            System.out.printf("   VIP Platinum Price = ₹%.2f | Summary: %s%n",
                    ev.calculateTicketPrice(TicketCategory.VIP, SeatTier.PLATINUM),
                    ev.getHighlightSummary());
        }

        System.out.println("\n--- 3. Participant Hierarchy & Final Template Method ---");
        Participant[] participants = {
                new StudentParticipant("S-1", "Mithun", "m@campus.edu", "9876543210", "CSE", "CS01"),
                new VipMemberParticipant("V-1", "Rakshita", "r@campus.edu", "9876501234", "Obsidian"),
                new GeneralParticipant("G-1", "Arjun", "a@mail.com", "9123456780")
        };
        for (Participant p : participants) {
            System.out.printf("%s -> Tech Conference discount: %.0f%%%n",
                    p.getFormattedBadge(), p.getDiscountRate("Tech Conference") * 100);
        }

        System.out.println("\n--- 4. Multiple Interfaces & Default Method Overriding ---");
        try {
            UpiPayment rawUpi = new UpiPayment("team@okbank");
            PaymentMethod asPayment = rawUpi;
            Auditable asAuditable = rawUpi;

            rawUpi.pay(250.00);
            asPayment.pay(450.00);
            asAuditable.pay(600.00);
            asPayment.printConfirmation(450.00);

            PaymentMethod card = new CreditCardPayment("4242");
            card.pay(1205.50);
            card.printConfirmation(1205.50);
        } catch (EventSphereException ex) {
            System.out.println("Unexpected payment failure: " + ex.getMessage());
        }
        System.out.println("==========================================================\n");
    }
}

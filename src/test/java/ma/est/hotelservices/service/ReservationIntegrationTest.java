package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

class ReservationIntegrationTest {

    @Test
    void conflitEntreDeuxClients_bloqueLaSecondeReservation() {

        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();

        ReservationService reservationService =
                new ReservationService(dispo, notif);

        Chambre ch101 = new Chambre("CH101", 2);

        Demande demandeC01 = new Demande(
                LocalDate.of(2027, 7, 10),
                LocalDate.of(2027, 7, 15),
                2
        );

        Demande demandeC02 = new Demande(
                LocalDate.of(2027, 7, 12),
                LocalDate.of(2027, 7, 14),
                2
        );

        Reservation r1 = reservationService.reserver(
                ch101, demandeC01, "C01");

        Reservation r2 = reservationService.reserver(
                ch101, demandeC02, "C02");

        assertNotNull(r1);
        assertNull(r2);
        assertEquals(1, reservationService.getReservations().size());
        assertEquals(1, notif.getNotifications().size());
    }
    @Test
void annulationLibereLaChambre_pourUnAutreClient() {

    DisponibiliteService dispo = new DisponibiliteService();
    NotificationService notif = new NotificationService();

    ReservationService reservationService =
            new ReservationService(dispo, notif);

    Chambre ch101 = new Chambre("CH101", 2);

    Demande demandeC01 = new Demande(
            LocalDate.of(2027, 7, 10),
            LocalDate.of(2027, 7, 15), 2
    );

    Demande demandeC02 = new Demande(
            LocalDate.of(2027, 7, 12),
            LocalDate.of(2027, 7, 14), 2
    );

    Reservation r1 = reservationService.reserver(
            ch101, demandeC01, "C01");

    Reservation r2 = reservationService.reserver(
            ch101, demandeC02, "C02");

    assertNotNull(r1);
    assertNull(r2);

    boolean annulee = reservationService.annuler(
            r1.getId(), "C01", false);

    assertTrue(annulee);

    Reservation r3 = reservationService.reserver(
            ch101, demandeC02, "C02");

    assertNotNull(r3);
    assertEquals(2, reservationService.getReservations().size());
    assertEquals(3, notif.getNotifications().size());
}
@Test
void consultationClient_filtreUniquementSesReservations() {
    DisponibiliteService dispo = new DisponibiliteService();
    NotificationService notif = new NotificationService();
    ReservationService reservationService =
            new ReservationService(dispo, notif);

    Chambre ch101 = new Chambre("CH101", 2);
    Chambre ch102 = new Chambre("CH102", 4);

    Demande d1 = new Demande(
            LocalDate.of(2027, 7, 1),
            LocalDate.of(2027, 7, 3), 2);

    Demande d2 = new Demande(
            LocalDate.of(2027, 7, 5),
            LocalDate.of(2027, 7, 7), 2);

    Demande d3 = new Demande(
            LocalDate.of(2027, 7, 1),
            LocalDate.of(2027, 7, 3), 2);

    reservationService.reserver(ch101, d1, "C01");
    reservationService.reserver(ch101, d2, "C01");
    reservationService.reserver(ch102, d3, "C02");

    assertEquals(2,
            reservationService.consulterParClient("C01").size());

    assertEquals(1,
            reservationService.consulterParClient("C02").size());

    assertEquals(3,
            reservationService.getReservations().size());
}

}
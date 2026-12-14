
package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import java.time.Duration;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

class HotelServicesSystemTest {

    @Test
    void parcoursCompletClientEtReception() {
        DisponibiliteService dispo = new DisponibiliteService();
        NotificationService notif = new NotificationService();
        RechercheService recherche = new RechercheService();
        ReservationService reservationService =
                new ReservationService(dispo, notif);

        List<Chambre> catalogue = List.of(
                new Chambre("CH101", 2),
                new Chambre("CH102", 4)
        );

        Demande sejour = new Demande(
                LocalDate.of(2027, 8, 10),
                LocalDate.of(2027, 8, 15), 2);

        // 1. Recherche initiale
        List<Chambre> dispoAvant = recherche.rechercher(
                catalogue, sejour,
                reservationService.getReservations(), dispo);

        // 2. Réservation par C01 sur CH101
        Reservation r1 = reservationService.reserver(
                dispoAvant.get(0), sejour, "C01");

        // 3. Tentative de réservation par C02 sur CH101
        Reservation r2 = reservationService.reserver(
                catalogue.get(0), sejour, "C02");

        // 4. Annulation par la réception
        boolean annulee = reservationService.annuler(
                r1.getId(), "RECEPTION", true);

        // 5. Nouvelle recherche après annulation
        List<Chambre> dispoApres = recherche.rechercher(
                catalogue, sejour,
                reservationService.getReservations(), dispo);

        assertAll(
                () -> assertEquals(2, dispoAvant.size()),
                () -> assertNotNull(r1),
                () -> assertNull(r2),
                () -> assertTrue(annulee),
                () -> assertEquals(2, dispoApres.size()),
                () -> assertEquals(2, notif.getNotifications().size())
        );
    }
    @Test
void parcoursClientAvecErreursMetier_puisReservationAlternative() {
    DisponibiliteService dispo = new DisponibiliteService();
    NotificationService notif = new NotificationService();
    RechercheService recherche = new RechercheService();
    ReservationService reservationService =
            new ReservationService(dispo, notif);

    List<Chambre> catalogue = List.of(
            new Chambre("CH101", 2),
            new Chambre("CH102", 4)
    );

    Demande demandeInvalide = new Demande(
            LocalDate.of(2027, 9, 15),
            LocalDate.of(2027, 9, 10), 4);

    Demande demandeValide = new Demande(
            LocalDate.of(2027, 9, 10),
            LocalDate.of(2027, 9, 14), 4);

    // 1. Recherche avec des dates invalides
    List<Chambre> resultatInvalide = recherche.rechercher(
            catalogue, demandeInvalide,
            reservationService.getReservations(), dispo);

    // 2. Recherche après correction des dates
    List<Chambre> resultatValide = recherche.rechercher(
            catalogue, demandeValide,
            reservationService.getReservations(), dispo);

    // 3. Tentative de réservation sur CH101
    Reservation reservationRefusee = reservationService.reserver(
            catalogue.get(0), demandeValide, "C03");

    // 4. Réservation sur CH102
    Reservation reservationAcceptee = reservationService.reserver(
            catalogue.get(1), demandeValide, "C03");

    assertAll(
            () -> assertEquals(0, resultatInvalide.size()),
            () -> assertEquals(1, resultatValide.size()),
            () -> assertEquals("CH102",
                    resultatValide.get(0).getNumero()),
            () -> assertNull(reservationRefusee),
            () -> assertNotNull(reservationAcceptee),
            () -> assertEquals(1, notif.getNotifications().size())
    );
}

@Test
void performanceRechercheCatalogueVolumineux_moinsDe100ms() {
    DisponibiliteService dispo = new DisponibiliteService();
    NotificationService notif = new NotificationService();
    RechercheService recherche = new RechercheService();
    ReservationService reservationService =
            new ReservationService(dispo, notif);

    List<Chambre> catalogue = new java.util.ArrayList<>();

    // Création de 500 chambres
    for (int i = 1; i <= 500; i++) {
        catalogue.add(new Chambre(
                String.format("CH%03d", i), 2));
    }

    Demande sejour = new Demande(
            LocalDate.of(2027, 10, 1),
            LocalDate.of(2027, 10, 5), 2);

    // Création de 200 réservations actives
    for (int i = 0; i < 200; i++) {
        Reservation reservation = reservationService.reserver(
                catalogue.get(i), sejour, "C" + (i + 1));

        assertNotNull(reservation);
    }

    // Recherche avec une limite de 100 ms
    List<Chambre> resultat = assertTimeout(
            Duration.ofMillis(100),
            () -> recherche.rechercher(
                    catalogue, sejour,
                    reservationService.getReservations(), dispo)
    );

    assertEquals(300, resultat.size());
}

}

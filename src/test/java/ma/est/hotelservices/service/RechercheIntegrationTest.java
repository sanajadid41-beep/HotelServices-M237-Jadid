package ma.est.hotelservices.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

class RechercheIntegrationTest {
    @Test
void rechercheExclutChambreReservee_etFiltreParCapacite() {
    DisponibiliteService dispo = new DisponibiliteService();
    NotificationService notif = new NotificationService();
    RechercheService recherche = new RechercheService();
    ReservationService reservationService =
            new ReservationService(dispo, notif);

    List<Chambre> catalogue = List.of(
            new Chambre("CH101", 2),
            new Chambre("CH102", 4),
            new Chambre("CH103", 2)
    );

    Demande demandeReservation = new Demande(
            LocalDate.of(2027, 8, 1),
            LocalDate.of(2027, 8, 5), 2);

    reservationService.reserver(
            catalogue.get(0), demandeReservation, "C01");

    Demande demandeDeuxPersonnes = new Demande(
            LocalDate.of(2027, 8, 2),
            LocalDate.of(2027, 8, 4), 2);

    Demande demandeTroisPersonnes = new Demande(
            LocalDate.of(2027, 8, 2),
            LocalDate.of(2027, 8, 4), 3);

    List<Chambre> resultatDeux = recherche.rechercher(
            catalogue, demandeDeuxPersonnes,
            reservationService.getReservations(), dispo);

    List<Chambre> resultatTrois = recherche.rechercher(
            catalogue, demandeTroisPersonnes,
            reservationService.getReservations(), dispo);

    assertEquals(2, resultatDeux.size());
    assertEquals("CH102", resultatDeux.get(0).getNumero());
    assertEquals("CH103", resultatDeux.get(1).getNumero());

    assertEquals(1, resultatTrois.size());
    assertEquals("CH102", resultatTrois.get(0).getNumero());
}
@Test
void annulationReintegreLaChambreDansLaRecherche() {
    DisponibiliteService dispo = new DisponibiliteService();
    NotificationService notif = new NotificationService();
    RechercheService recherche = new RechercheService();
    ReservationService reservationService =
            new ReservationService(dispo, notif);

    List<Chambre> catalogue = List.of(
            new Chambre("CH101", 2),
            new Chambre("CH102", 4),
            new Chambre("CH103", 2)
    );

    Demande demandeReservation = new Demande(
            LocalDate.of(2027, 8, 1),
            LocalDate.of(2027, 8, 5), 2);

    Reservation reservation = reservationService.reserver(
            catalogue.get(0), demandeReservation, "C01");

    boolean annulee = reservationService.annuler(
            reservation.getId(), "C01", false);

    Demande demandeRecherche = new Demande(
            LocalDate.of(2027, 8, 2),
            LocalDate.of(2027, 8, 4), 2);

    List<Chambre> resultat = recherche.rechercher(
            catalogue, demandeRecherche,
            reservationService.getReservations(), dispo);

    assertTrue(annulee);
    assertEquals(3, resultat.size());
    assertEquals("CH101", resultat.get(0).getNumero());
    assertEquals("CH102", resultat.get(1).getNumero());
    assertEquals("CH103", resultat.get(2).getNumero());
}


}

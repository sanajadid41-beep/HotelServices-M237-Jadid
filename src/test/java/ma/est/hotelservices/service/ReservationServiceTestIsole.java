package ma.est.hotelservices.service;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import ma.est.hotelservices.modele.Chambre;
import ma.est.hotelservices.modele.Demande;
import ma.est.hotelservices.modele.Reservation;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTestIsole {

    @Mock
    private DisponibiliteService mockDispo;

    @Mock
    private NotificationService mockNotif;

    private ReservationService reservationService;

    @BeforeEach
    void prepare() {
        reservationService = new ReservationService(mockDispo, mockNotif);
    }

    @Test
void reservationReussie_declencheUneNotification() {

    Chambre ch101 = new Chambre("CH101", 2);

    Demande demande = new Demande(
        LocalDate.of(2027, 6, 8),
        LocalDate.of(2027, 6, 12),
        2
    );

    when(mockDispo.disponible(eq(ch101), eq(demande), anyList()))
        .thenReturn(true);

    Reservation r = reservationService.reserver(ch101, demande, "C01");

    assertNotNull(r);
    verify(mockNotif, times(1)).simuler(eq("C01"), anyString());
}
@Test
void reservationRefusee_neDeclencheAucuneNotification() {

    Chambre ch101 = new Chambre("CH101", 2);

    Demande demande = new Demande(
        LocalDate.of(2027, 6, 8),
        LocalDate.of(2027, 6, 12),
        2
    );

    when(mockDispo.disponible(eq(ch101), eq(demande), anyList()))
        .thenReturn(false);

    Reservation r = reservationService.reserver(ch101, demande, "C01");

    assertNull(r);
    assertEquals(0, reservationService.getReservations().size());
    verifyNoInteractions(mockNotif);
}
@Test
void annulationReussie_declencheNotificationAnnulation() {

    Chambre ch101 = new Chambre("CH101", 2);

    Demande demande = new Demande(
        LocalDate.of(2027, 6, 8),
        LocalDate.of(2027, 6, 12),
        2
    );

    when(mockDispo.disponible(eq(ch101), eq(demande), anyList()))
        .thenReturn(true);

    Reservation r = reservationService.reserver(ch101, demande, "C01");

    assertNotNull(r);

    boolean annulee = reservationService.annuler(
        r.getId(), "C01", false
    );

    assertTrue(annulee);

    verify(mockNotif, times(2)).simuler(eq("C01"), anyString());

    verify(mockNotif).simuler(
        eq("C01"), contains("annulée")
    );
}
}
package ca.ulaval.glo4002.inn.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.staff.StaffingPolicy;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;

import static org.junit.jupiter.api.Assertions.assertSame;

public abstract class InnRepositoryTest {

    private static final int A_QUANTITY = 12;
    private static final int A_DELIVERY_DELAY = 2;
    private static final String A_SUBSCRIPTION_NAME = "Verger";
    private static final int A_PERIOD = 3;
    private static final Species A_SPECIES = Species.QUIDAM;
    private static final int A_ROOM_NUMBER = 101;
    private static final int A_ROOM_CAPACITY = 2;
    private static final int A_MASS_KG = 70;
    private static final TravellerInfo A_TRAVELLER_INFO = new TravellerInfo(new ExistenceNumber("EX-4417-Q"),
            "Aliqua", A_SPECIES, A_MASS_KG, HomeDimension.SALARIA);
    private static final int A_STAY_DURATION = 3;
    private static final String AN_EMPLOYEE_NAME = "Ortie";

    private InnRepository repository;

    protected abstract InnRepository createInnRepository();

    @BeforeEach
    void setUp() {
        repository = createInnRepository();
    }

    @Test
    void givenALoadedInn_whenSave_thenGetInnReturnsTheSavedInn() {
        Inn loadedInn = aLoadedInn();

        repository.save(loadedInn);

        assertSame(loadedInn, repository.getInn());
    }

    private Inn aLoadedInn() {
        Inn inn = new Inn();
        inn.placeOrder(FoodType.PLANT, A_QUANTITY, A_DELIVERY_DELAY);
        inn.subscribe(A_SUBSCRIPTION_NAME, FoodType.MEAT, A_QUANTITY, A_PERIOD);
        inn.configureRoom(new Room(new RoomNumber(A_ROOM_NUMBER), A_SPECIES.getSuitableAmbiance(), A_ROOM_CAPACITY));
        inn.requestAStay(A_TRAVELLER_INFO, RoomPackage.COMFORT, A_STAY_DURATION);
        inn.hireEmployee(AN_EMPLOYEE_NAME, A_SPECIES);
        inn.executeNight(StaffingPolicy.KITCHEN_FIRST);
        return inn;
    }
}

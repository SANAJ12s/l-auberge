package ca.ulaval.glo4002.inn.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Cause;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departure;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.DeparturesSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.KitchenSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Serving;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ServingsSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Shipment;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionRefusal;
import ca.ulaval.glo4002.inn.domain.pantry.SubscriptionStatus;
import ca.ulaval.glo4002.inn.domain.pantry.actions.CancelSubscriptionAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.PlaceOrderAction;
import ca.ulaval.glo4002.inn.domain.pantry.actions.SubscribeAction;
import ca.ulaval.glo4002.inn.domain.pantry.kitchen.FoodReserve;
import ca.ulaval.glo4002.inn.domain.pantry.kitchen.FoodReserveShift;
import ca.ulaval.glo4002.inn.domain.pantry.kitchen.Kitchen;
import ca.ulaval.glo4002.inn.domain.rooms.Dormitory;
import ca.ulaval.glo4002.inn.domain.rooms.LodgingOffice;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ConfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.actions.ReconfigureRoomAction;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.Operation;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRoom;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RoomRefusal;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.Post;
import ca.ulaval.glo4002.inn.domain.staff.StaffMembers;
import ca.ulaval.glo4002.inn.domain.staff.actions.HireEmployeeAction;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyTypes;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.KitchenFirstStrategy;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyTypes;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Occupant;
import ca.ulaval.glo4002.inn.domain.travellers.Transformation;
import ca.ulaval.glo4002.inn.domain.travellers.TransformationOutcome;
import ca.ulaval.glo4002.inn.domain.travellers.TransformationSummary;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerRegistry;
import ca.ulaval.glo4002.inn.domain.travellers.actions.RequestStayAction;
import ca.ulaval.glo4002.inn.domain.travellers.actions.SubscribeAmenityAction;
import ca.ulaval.glo4002.inn.domain.travellers.diet.CarnivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.OmnivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Reservation;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayHistory;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayPeriod;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayRefusal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.ChosenDietAmenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.HalfBoardAmenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.SetMenuAmenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.ActiveState;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.EndedState;

import static ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.AmenityRefusal.STAY_NOT_ONGOING;
import static org.assertj.core.api.Assertions.assertThat;

public abstract class InnRepositoryTest {

    private static final SpeciesFactory SPECIES_FACTORY = new SpeciesFactory();
    private static final int CURRENT_NIGHT = 4;
    private static final int A_QUANTITY = 12;
    private static final int A_PERIOD = 3;
    private static final String A_SUBSCRIPTION_NAME = "Verger";
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(101);
    private static final RoomNumber ANOTHER_ROOM_NUMBER = new RoomNumber(102);
    private static final RoomNumber AN_UNCONFIGURED_ROOM_NUMBER = new RoomNumber(103);
    private static final Requirements THE_REQUIREMENTS_OF_A_QUIDAM = new Requirements(Atmosphere.STANDARD,
            Gravity.NORMAL, Temperature.TEMPERATE);
    private static final Requirements THE_REQUIREMENTS_OF_A_MERFOLK = new Requirements(Atmosphere.HUMID,
            Gravity.LIGHT, Temperature.COLD);
    private static final int A_ROOM_CAPACITY = 2;
    private static final int A_MASS_KG = 70;
    private static final ExistenceNumber A_QUIDAM_TRAVELLER = new ExistenceNumber("EX-4417-Q");
    private static final ExistenceNumber A_MERFOLK_TRAVELLER = new ExistenceNumber("EX-1234-O");
    private static final ExistenceNumber A_METAMORPH_TRAVELLER = new ExistenceNumber("EX-7777-M");
    private static final ExistenceNumber A_BLOCKED_METAMORPH_TRAVELLER = new ExistenceNumber("EX-9999-B");
    private static final ExistenceNumber A_FORMER_MERFOLK_MODEL = new ExistenceNumber("EX-1111-F");
    private static final String A_QUIDAM_TRAVELLER_NAME = "Aliqua";
    private static final String A_COOK = "Pyra";
    private static final String A_FRESHNESS_KEEPER = "Planta";
    private static final String A_HOUSEKEEPER = "Ortie";
    private static final String AN_EXHAUSTED_EMPLOYEE = "Sylve";
    private static final boolean PRIVATE_ROOM = true;

    private InnRepository repository;

    protected abstract InnRepository createInnRepository();

    protected abstract InnRepository reopenInnRepository();

    @BeforeEach
    void setUp() {
        repository = createInnRepository();
    }

    @Test
    void givenASavedInn_whenTheRepositoryIsReopened_thenTheSavedInnStateIsRestored() {
        Inn savedInn = aLoadedInn();
        repository.save(savedInn);

        Inn restoredInn = reopenInnRepository().getInn();

        assertThat(restoredInn).usingRecursiveComparison()
                .withStrictTypeChecking()
                .isEqualTo(savedInn);
    }

    @Test
    void givenASavedInn_whenModifyingTheObtainedInnWithoutSaving_thenTheModificationIsNotVisible() {
        repository.save(aLoadedInn());
        Inn obtainedInn = repository.getInn();

        obtainedInn.executeNight(new KitchenFirstStrategy());

        assertThat(repository.getInn().getCurrentNight()).isEqualTo(CURRENT_NIGHT);
    }

    private Inn aLoadedInn() {
        return new Inn(CURRENT_NIGHT, aPantry(), aLodgingOffice(), aTravellerRegistry(), someStaffMembers(),
                aFrontDesk(), aLastNightSummary(), someRejectedAmenities());
    }

    private Pantry aPantry() {
        return new Pantry(
                List.of(new ProcessedOrder(FoodType.MINERAL, A_QUANTITY, CURRENT_NIGHT, 6)),
                List.of(
                        new Subscription(A_SUBSCRIPTION_NAME, FoodType.MEAT, A_QUANTITY, A_PERIOD,
                                SubscriptionStatus.ACTIVE, null, 7),
                        new Subscription(A_SUBSCRIPTION_NAME, FoodType.MEAT, A_QUANTITY, A_PERIOD,
                                SubscriptionStatus.REFUSED, SubscriptionRefusal.SUBSCRIPTION_NAME_ALREADY_USED, null),
                        new Subscription("Boucherie", FoodType.PLANT, A_QUANTITY, A_PERIOD,
                                SubscriptionStatus.CANCELLED, null, null)),
                Map.of(
                        FoodType.PLANT, new Kitchen(FoodType.PLANT,
                                new FoodReserve(40, List.of(new Shipment(A_QUANTITY, 1, CURRENT_NIGHT),
                                        new Shipment(30, 3)), 30, A_QUANTITY, 10),
                                new FoodReserveShift(8, List.of(A_FRESHNESS_KEEPER), 6, 6, A_HOUSEKEEPER)),
                        FoodType.MEAT, new Kitchen(FoodType.MEAT,
                                new FoodReserve(30, List.of(new Shipment(A_QUANTITY, CURRENT_NIGHT)), A_QUANTITY, 0,
                                        0),
                                new FoodReserveShift(3, List.of(A_COOK), 4, 4, null)),
                        FoodType.MINERAL, new Kitchen(FoodType.MINERAL)));
    }

    private LodgingOffice aLodgingOffice() {
        return new LodgingOffice(
                new Dormitory(List.of(
                        new Room(A_ROOM_NUMBER, THE_REQUIREMENTS_OF_A_QUIDAM, A_ROOM_CAPACITY,
                                List.of(new Occupant(A_QUIDAM_TRAVELLER, A_QUIDAM_TRAVELLER_NAME, true,
                                        PRIVATE_ROOM)),
                                true),
                        new Room(ANOTHER_ROOM_NUMBER, THE_REQUIREMENTS_OF_A_MERFOLK, A_ROOM_CAPACITY,
                                List.of(new Occupant(A_BLOCKED_METAMORPH_TRAVELLER, "Blocus", true)), null))),
                new RejectedRooms(List.of(
                        new RejectedRoom(A_ROOM_NUMBER, Operation.SETUP, RoomRefusal.ROOM_NUMBER_ALREADY_USED, 1),
                        new RejectedRoom(AN_UNCONFIGURED_ROOM_NUMBER, Operation.RECONFIGURE,
                                RoomRefusal.ROOM_NOT_FOUND, 3))));
    }

    private TravellerRegistry aTravellerRegistry() {
        return new TravellerRegistry(List.of(
                new Traveller(A_QUIDAM_TRAVELLER, A_QUIDAM_TRAVELLER_NAME,
                        SPECIES_FACTORY.createSpecies(SpeciesType.QUIDAM), A_MASS_KG, HomeDimension.SALARIA,
                        historyOf(new Stay(new Reservation(0, RoomPackage.COMFORT, 5, PRIVATE_ROOM),
                                new ActiveState(new StayPeriod(1, 5)), A_ROOM_NUMBER,
                                new Piece(BigDecimal.valueOf(2400)), true,
                                List.of(effectiveFrom(2, new ChosenDietAmenity(new OmnivoreDiet())),
                                        effectiveFrom(3, new HalfBoardAmenity())))),
                        null),
                new Traveller(A_MERFOLK_TRAVELLER, "Ondine", SPECIES_FACTORY.createSpecies(SpeciesType.MERFOLK),
                        A_MASS_KG, HomeDimension.NIMBE,
                        historyOf(
                                new Stay(new Reservation(0, RoomPackage.MODEST, 3, false),
                                        new EndedState(new StayPeriod(1, 3)), ANOTHER_ROOM_NUMBER,
                                        new Piece(BigDecimal.valueOf(180)), false, List.of()),
                                Stay.refused(new Reservation(3, RoomPackage.ROYAL, 2, false),
                                        StayRefusal.NO_COMPATIBLE_ROOM)),
                        new Departure(A_MERFOLK_TRAVELLER, Cause.UNDERFED)),
                new Traveller(A_METAMORPH_TRAVELLER, "Morphee", aMetamorphImitatingTheMerfolk(), A_MASS_KG,
                        HomeDimension.TESSELLE,
                        historyOf(Stay.booked(new Reservation(CURRENT_NIGHT, RoomPackage.MODEST, 2, false),
                                ANOTHER_ROOM_NUMBER)),
                        null),
                new Traveller(A_BLOCKED_METAMORPH_TRAVELLER, "Blocus", aMetamorphStillImitatingAFormerMerfolk(),
                        A_MASS_KG, HomeDimension.TESSELLE,
                        historyOf(new Stay(new Reservation(2, RoomPackage.MODEST, 4, false),
                                new ActiveState(new StayPeriod(3, 6)), ANOTHER_ROOM_NUMBER,
                                new Piece(BigDecimal.valueOf(120)), true, List.of())),
                        null)));
    }

    private Metamorph aMetamorphStillImitatingAFormerMerfolk() {
        Metamorph metamorph = new Metamorph();
        metamorph.imitate(SPECIES_FACTORY.createSpecies(SpeciesType.MERFOLK), A_FORMER_MERFOLK_MODEL);
        return metamorph;
    }

    private Metamorph aMetamorphImitatingTheMerfolk() {
        Metamorph metamorph = new Metamorph();
        metamorph.imitate(SPECIES_FACTORY.createSpecies(SpeciesType.MERFOLK), A_MERFOLK_TRAVELLER);
        return metamorph;
    }

    private StaffMembers someStaffMembers() {
        return new StaffMembers(List.of(
                new Employee(A_COOK, SPECIES_FACTORY.createStaffSpecies("PYROPHORE"), 2, false, Post.KITCHEN,
                        FoodType.MEAT),
                new Employee(A_FRESHNESS_KEEPER, SPECIES_FACTORY.createStaffSpecies("PLANTAGENET"), 1, false,
                        Post.FRESHNESS, FoodType.PLANT),
                new Employee(A_HOUSEKEEPER, SPECIES_FACTORY.createStaffSpecies("QUIDAM"), 1, false,
                        Post.HOUSEKEEPING, null),
                new Employee(AN_EXHAUSTED_EMPLOYEE, SPECIES_FACTORY.createStaffSpecies("MENHIR"), 3, true, null,
                        null)));
    }

    private FrontDesk aFrontDesk() {
        return new FrontDesk(
                List.of(
                        new PlaceOrderAction(FoodType.MINERAL, A_QUANTITY, 2),
                        new SubscribeAction("Fromagerie", FoodType.PLANT, A_QUANTITY, A_PERIOD),
                        new CancelSubscriptionAction(A_SUBSCRIPTION_NAME)),
                List.of(
                        new ConfigureRoomAction(new Room(AN_UNCONFIGURED_ROOM_NUMBER, THE_REQUIREMENTS_OF_A_QUIDAM,
                                A_ROOM_CAPACITY)),
                        new ReconfigureRoomAction(new Room(ANOTHER_ROOM_NUMBER, THE_REQUIREMENTS_OF_A_QUIDAM, 1)),
                        new RequestStayAction(new TravellerInfo(new ExistenceNumber("EX-5555-P"), "Pyrus",
                                SPECIES_FACTORY.createSpecies(SpeciesType.PYROPHORE), A_MASS_KG,
                                HomeDimension.BOUCANIA), RoomPackage.ROYAL, 2, PRIVATE_ROOM)),
                List.of(new HireEmployeeAction("Bran", SPECIES_FACTORY.createStaffSpecies("MERFOLK"))),
                List.of(
                        new SubscribeAmenityAction(A_MERFOLK_TRAVELLER, new SetMenuAmenity()),
                        new SubscribeAmenityAction(A_QUIDAM_TRAVELLER, new ChosenDietAmenity(new CarnivoreDiet()))));
    }

    private LastNightSummary aLastNightSummary() {
        ServingsSummary servingsSummary = new ServingsSummary();
        servingsSummary.addServing(new Serving(A_QUIDAM_TRAVELLER, FoodType.MEAT, 3, 2));
        DeparturesSummary departuresSummary = new DeparturesSummary();
        departuresSummary.addDeparture(new Departure(A_MERFOLK_TRAVELLER, Cause.UNDERFED));
        return new LastNightSummary(CURRENT_NIGHT, servingsSummary, departuresSummary,
                new ShiftSummary(StaffingPolicyTypes.KITCHEN_FIRST, KitchenPolicyTypes.FRESHNESS_FIRST,
                        List.of(new HouseKeeper(THE_REQUIREMENTS_OF_A_QUIDAM, List.of(A_ROOM_NUMBER), 1,
                                A_HOUSEKEEPER)),
                        List.of(A_FRESHNESS_KEEPER), List.of(AN_EXHAUSTED_EMPLOYEE)),
                List.of(new KitchenSummary(FoodType.PLANT, 8, List.of(A_COOK), 6, A_FRESHNESS_KEEPER, 30)),
                new TransformationSummary(List.of(
                        new Transformation(A_BLOCKED_METAMORPH_TRAVELLER, SpeciesType.MERFOLK, SpeciesType.METAMORPH,
                                null, ANOTHER_ROOM_NUMBER, ANOTHER_ROOM_NUMBER, TransformationOutcome.BLOCKED,
                                SpeciesType.MERFOLK, A_FORMER_MERFOLK_MODEL),
                        new Transformation(A_METAMORPH_TRAVELLER, SpeciesType.METAMORPH, SpeciesType.MERFOLK,
                                A_MERFOLK_TRAVELLER, A_ROOM_NUMBER, ANOTHER_ROOM_NUMBER,
                                TransformationOutcome.MOVED, SpeciesType.MERFOLK, A_MERFOLK_TRAVELLER))));
    }

    private RejectedAmenities someRejectedAmenities() {
        return new RejectedAmenities(List.of(
                new RejectedAmenity(new ExistenceNumber("EX-0000-X"), AmenityType.SET_MENU, 2, STAY_NOT_ONGOING)));
    }

    private StayHistory historyOf(Stay... stays) {
        StayHistory stayHistory = new StayHistory();
        for (Stay stay : stays) {
            stayHistory.addStay(stay);
        }
        return stayHistory;
    }

    private Amenity effectiveFrom(int night, Amenity amenity) {
        amenity.takeEffectFrom(night);
        return amenity;
    }
}

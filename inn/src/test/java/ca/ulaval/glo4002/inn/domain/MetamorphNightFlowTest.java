package ca.ulaval.glo4002.inn.domain;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Cause;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departure;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.KitchenSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Serving;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.Menhir;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.species.Plantagenet;
import ca.ulaval.glo4002.inn.domain.species.Pyrophore;
import ca.ulaval.glo4002.inn.domain.species.Quidam;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.HouseKeepingFirstStrategy;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.KitchenFirstStrategy;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerInfo;
import ca.ulaval.glo4002.inn.domain.travellers.diet.CarnivoreDiet;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.ChosenDietAmenity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

class MetamorphNightFlowTest {

    private static final Requirements QUIDAM_AMBIANCE = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL,
            Temperature.TEMPERATE);
    private static final Requirements MENHIR_AMBIANCE = new Requirements(Atmosphere.STANDARD, Gravity.HEAVY,
            Temperature.COLD);
    private static final ExistenceNumber THE_MODEL = new ExistenceNumber("EX-1000-A");
    private static final ExistenceNumber THE_METAMORPH = new ExistenceNumber("EX-2000-M");
    private static final int ONE_NIGHT = 1;
    private static final int THREE_NIGHTS = 3;
    private static final int MASS_OF_TWO_PORTIONS_KG = 80;
    private static final int MASS_OF_THREE_PORTIONS_KG = 100;
    private static final int MASS_OF_FIVE_PORTIONS_KG = 200;
    private static final int A_DELIVERY_QUANTITY = 10;
    private static final int DELIVERED_TONIGHT = 1;

    private final Inn inn = new Inn();

    @Test
    void givenTheModelLeavesTonight_whenExecuteNight_thenMetamorphStillCopiesIt() {
        configureRooms(new Room(new RoomNumber(101), QUIDAM_AMBIANCE, 1),
                new Room(new RoomNumber(102), MENHIR_AMBIANCE, 2));
        requestStay(THE_MODEL, "Aldo", new Menhir(), MASS_OF_TWO_PORTIONS_KG, ONE_NIGHT);
        requestStay(THE_METAMORPH, "Mira", new Metamorph(), MASS_OF_TWO_PORTIONS_KG, THREE_NIGHTS);

        inn.executeNight(new KitchenFirstStrategy());

        assertThat(inn.summarizeMetamorphoses().findFor(THE_METAMORPH).copiedFrom()).isEqualTo(THE_MODEL);
        assertThat(lastNight().departuresSummary().getAllDepartures())
                .contains(new Departure(THE_MODEL, Cause.STAY_COMPLETED));
    }

    @Test
    void givenAMetamorphTransformingTonight_whenExecuteNight_thenShiftDemandUsesFormsBeforeTransformation() {
        givenCooksForTheFormsBeforeTransformationOnly();

        inn.executeNight(new KitchenFirstStrategy());

        Map<FoodType, Integer> demandByFoodType = lastNight().reserves()
                .stream()
                .collect(Collectors.toMap(KitchenSummary::foodType, KitchenSummary::demand));
        assertThat(demandByFoodType).containsExactlyInAnyOrderEntriesOf(
                Map.of(FoodType.MEAT, 1, FoodType.PLANT, 1, FoodType.MINERAL, 2));
    }

    @Test
    void givenAMetamorphTransformingTonight_whenExecuteNight_thenItIsServedItsNewFormFromThatShiftAndLeavesUnderfed() {
        givenCooksForTheFormsBeforeTransformationOnly();

        inn.executeNight(new KitchenFirstStrategy());

        KitchenSummary mineralKitchen = lastNight().reserves()
                .stream()
                .filter(reserve -> reserve.foodType() == FoodType.MINERAL)
                .findFirst()
                .orElseThrow();
        assertThat(mineralKitchen.capacity()).isEqualTo(2);
        assertThat(mineralKitchen.stockAtServiceTime()).isEqualTo(10);
        assertThat(servingsOf(THE_METAMORPH)).containsExactly(new Serving(THE_METAMORPH, FoodType.MINERAL, 2, 0));
        assertThat(lastNight().departuresSummary().getAllDepartures())
                .contains(new Departure(THE_METAMORPH, Cause.UNDERFED));
    }

    @Test
    void givenARoomEmptyDuringTheShift_whenAFedMetamorphMovesIn_thenItLeavesDisgusted() {
        configureRooms(new Room(new RoomNumber(101), QUIDAM_AMBIANCE, 1),
                new Room(new RoomNumber(102), MENHIR_AMBIANCE, 1),
                new Room(new RoomNumber(103), MENHIR_AMBIANCE, 2));
        requestStay(THE_MODEL, "Aldo", new Menhir(), MASS_OF_TWO_PORTIONS_KG, ONE_NIGHT);
        requestStay(THE_METAMORPH, "Mira", new Metamorph(), MASS_OF_TWO_PORTIONS_KG, THREE_NIGHTS);
        inn.hireEmployee("Ortie", new Quidam());
        inn.hireEmployee("Basalte", new Menhir());
        inn.hireEmployee("Granit", new Menhir());
        inn.hireEmployee("Braise", new Pyrophore());
        inn.hireEmployee("Fougere", new Plantagenet());
        orderEveryFoodTypeForTonight();

        inn.executeNight(new HouseKeepingFirstStrategy());

        assertThat(inn.summarizeMetamorphoses().findFor(THE_METAMORPH).newRoom()).isEqualTo(new RoomNumber(103));
        assertThat(servingsOf(THE_METAMORPH)).containsExactly(new Serving(THE_METAMORPH, FoodType.MINERAL, 2, 2));
        assertThat(lastNight().departuresSummary().getAllDepartures())
                .contains(new Departure(THE_METAMORPH, Cause.DISGUSTED));
    }

    @Test
    void givenAMetamorphImitatingAHeavierModel_whenExecuteNight_thenItNeedsItsOwnMassInTheModelDiet() {
        givenAMetamorphAndAHeavierMenhirModel();

        inn.executeNight(new KitchenFirstStrategy());

        assertThat(servingsOf(THE_METAMORPH)).extracting(Serving::foodType, Serving::required)
                .containsExactly(tuple(FoodType.MINERAL, 3));
    }

    @Test
    void givenAChosenDiet_whenTheMetamorphImitatesAModel_thenTheChosenDietPrevails() {
        givenAMetamorphAndAHeavierMenhirModel();
        inn.subscribeAmenity(THE_METAMORPH, new ChosenDietAmenity(new CarnivoreDiet()));

        inn.executeNight(new KitchenFirstStrategy());

        assertThat(servingsOf(THE_METAMORPH)).extracting(Serving::foodType, Serving::required)
                .containsExactly(tuple(FoodType.MEAT, 3));
    }

    // The shift sees the metamorph as a Quidam (1 meat, 1 plant)
    // and the Menhir model (2 minerals). The only mineral cook left
    // yields exactly 2 minerals, which the model eats first.
    private void givenCooksForTheFormsBeforeTransformationOnly() {
        configureRooms(new Room(new RoomNumber(101), QUIDAM_AMBIANCE, 1),
                new Room(new RoomNumber(102), MENHIR_AMBIANCE, 2));
        requestStay(THE_MODEL, "Aldo", new Menhir(), MASS_OF_TWO_PORTIONS_KG, ONE_NIGHT);
        requestStay(THE_METAMORPH, "Mira", new Metamorph(), MASS_OF_TWO_PORTIONS_KG, THREE_NIGHTS);
        inn.hireEmployee("Braise", new Pyrophore());
        inn.hireEmployee("Fougere", new Plantagenet());
        inn.hireEmployee("Ortie", new Quidam());
        orderEveryFoodTypeForTonight();
    }

    private void givenAMetamorphAndAHeavierMenhirModel() {
        configureRooms(new Room(new RoomNumber(101), QUIDAM_AMBIANCE, 1),
                new Room(new RoomNumber(102), MENHIR_AMBIANCE, 2));
        requestStay(THE_MODEL, "Aldo", new Menhir(), MASS_OF_FIVE_PORTIONS_KG, ONE_NIGHT);
        requestStay(THE_METAMORPH, "Mira", new Metamorph(), MASS_OF_THREE_PORTIONS_KG, THREE_NIGHTS);
    }

    private void configureRooms(Room... rooms) {
        for (Room room : rooms) {
            inn.configureRoom(room);
        }
    }

    private void requestStay(ExistenceNumber existenceNumber, String name, Species species, int massKg, int nights) {
        inn.requestAStay(new TravellerInfo(existenceNumber, name, species, massKg, HomeDimension.SALARIA),
                RoomPackage.COMFORT, nights);
    }

    private void orderEveryFoodTypeForTonight() {
        for (FoodType foodType : FoodType.values()) {
            inn.placeOrder(foodType, A_DELIVERY_QUANTITY, DELIVERED_TONIGHT);
        }
    }

    private LastNightSummary lastNight() {
        return inn.getLastNightSummary();
    }

    private List<Serving> servingsOf(ExistenceNumber existenceNumber) {
        return lastNight().servingsSummary()
                .getAllServings()
                .stream()
                .filter(serving -> serving.existenceNumber().equals(existenceNumber))
                .toList();
    }
}

package ca.ulaval.glo4002.consulate.domain;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;

import static org.junit.jupiter.api.Assertions.fail;

public abstract class ConsulateRepositoryTest {

    private static final int A_NIGHT = 1;
    private static final int A_LATER_NIGHT = 2;
    private static final HomeDimension A_DIMENSION = HomeDimension.SALARIA;
    private static final int AN_ENTRY_QUOTA = 2;
    private static final Piece A_CROSSING_FEE = new Piece(new BigDecimal("12.50"));
    private static final int ANOTHER_ENTRY_QUOTA = 5;
    private static final Piece ANOTHER_CROSSING_FEE = new Piece(new BigDecimal("7.20"));
    private static final int A_MASS_KG = 70;
    private static final String A_TRAVELLER = "EX-4417-Q";
    private static final String ANOTHER_TRAVELLER = "EX-1234-A";
    private static final String A_LATE_TRAVELLER = "EX-9999-Z";
    private static final String JAVA_PACKAGE_PREFIX = "java.";

    private ConsulateRepository repository;

    protected abstract ConsulateRepository createConsulateRepository();

    protected abstract ConsulateRepository reopenConsulateRepository();

    @BeforeEach
    void setUp() {
        repository = createConsulateRepository();
    }

    @Test
    void givenASavedConsulate_whenTheRepositoryIsReopened_thenTheSavedConsulateStateIsRestored() {
        Consulate savedConsulate = aLoadedConsulate();
        repository.save(savedConsulate);

        Consulate restoredConsulate = reopenConsulateRepository().getConsulate();

        assertSameState(savedConsulate, restoredConsulate);
    }

    private Consulate aLoadedConsulate() {
        Consulate consulate = new Consulate();
        consulate.submitRules(A_DIMENSION, lanesWith(AN_ENTRY_QUOTA, A_CROSSING_FEE));
        consulate.addNightLog(new NightLog(A_NIGHT, factsOf(
                new ArrivalFact(A_TRAVELLER, A_DIMENSION, A_MASS_KG, Species.QUIDAM),
                new ArrivalFact(ANOTHER_TRAVELLER, A_DIMENSION, A_MASS_KG, Species.MENHIR))));
        consulate.executeHearing();
        consulate.addNightLog(new NightLog(A_LATER_NIGHT, factsOf(
                new ArrivalFact(A_LATE_TRAVELLER, A_DIMENSION, A_MASS_KG, Species.MERFOLK),
                new DepartureFact(ANOTHER_TRAVELLER))));
        consulate.submitRules(A_DIMENSION, lanesWith(ANOTHER_ENTRY_QUOTA, ANOTHER_CROSSING_FEE));
        return consulate;
    }

    private Lanes lanesWith(int entryQuota, Piece crossingFee) {
        return new Lanes(List.of(new Lane(LaneEntryType.PORTAL, new EntryRules(entryQuota, crossingFee))));
    }

    private Facts factsOf(Fact... facts) {
        Facts nightFacts = new Facts();
        for (Fact fact : facts) {
            nightFacts.addFact(fact);
        }
        return nightFacts;
    }

    private static void assertSameState(Consulate expected, Consulate actual) {
        compare(expected, actual, "");
    }

    private static void compare(Object expected, Object actual, String path) {
        if (expected == null || actual == null) {
            check(expected == actual, path, expected, actual);
        } else if (expected instanceof Map<?, ?> expectedMap && actual instanceof Map<?, ?> actualMap) {
            compareMaps(expectedMap, actualMap, path);
        } else if (expected instanceof Collection<?> expectedItems && actual instanceof Collection<?> actualItems) {
            compareCollections(expectedItems, actualItems, path);
        } else if (expected.getClass() != actual.getClass()) {
            check(false, path, expected.getClass().getName(), actual.getClass().getName());
        } else if (expected instanceof Enum<?> || expected.getClass().getName().startsWith(JAVA_PACKAGE_PREFIX)) {
            check(expected.equals(actual), path, expected, actual);
        } else {
            compareFields(expected, actual, path);
        }
    }

    private static void compareMaps(Map<?, ?> expected, Map<?, ?> actual, String path) {
        check(expected.size() == actual.size(), path + ".size()", expected.size(), actual.size());
        for (Map.Entry<?, ?> entry : expected.entrySet()) {
            String entryPath = path + "[" + entry.getKey() + "]";
            check(actual.containsKey(entry.getKey()), entryPath, entry.getValue(), null);
            compare(entry.getValue(), actual.get(entry.getKey()), entryPath);
        }
    }

    private static void compareCollections(Collection<?> expected, Collection<?> actual, String path) {
        check(expected.size() == actual.size(), path + ".size()", expected.size(), actual.size());
        Iterator<?> actualItems = actual.iterator();
        int index = 0;
        for (Object expectedItem : expected) {
            compare(expectedItem, actualItems.next(), path + "[" + index + "]");
            index++;
        }
    }

    private static void compareFields(Object expected, Object actual, String path) {
        for (Class<?> type = expected.getClass(); type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) {
                    continue;
                }
                field.setAccessible(true);
                String fieldPath = path.isEmpty() ? field.getName() : path + "." + field.getName();
                compare(valueOf(field, expected), valueOf(field, actual), fieldPath);
            }
        }
    }

    private static Object valueOf(Field field, Object owner) {
        try {
            return field.get(owner);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Unable to read field " + field.getName(), exception);
        }
    }

    private static void check(boolean condition, String path, Object expected, Object actual) {
        if (!condition) {
            fail(path + ": expected <" + expected + "> but was <" + actual + ">");
        }
    }
}

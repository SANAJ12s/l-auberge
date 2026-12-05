package ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers.stays;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.travellers.diet.DietType;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityFactory;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.ChosenDietAmenity;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;

public class SQLiteStayAmenitiesPersistence {

    private static final String SELECT_STAY_AMENITIES_SQL = """
            SELECT amenity, chosen_diet, effective_from_night
            FROM stay_amenities
            WHERE traveller_existence_number = ? AND stay_position = ?
            ORDER BY id
            """;
    private static final String DELETE_STAY_AMENITIES_SQL = "DELETE FROM stay_amenities";
    private static final String INSERT_STAY_AMENITY_SQL = """
            INSERT INTO stay_amenities (traveller_existence_number, stay_position, amenity, chosen_diet,
                                        effective_from_night)
            VALUES (?, ?, ?, ?, ?)
            """;

    private final SQLiteDatabase database;
    private final AmenityFactory amenityFactory;

    public SQLiteStayAmenitiesPersistence(SQLiteDatabase database, AmenityFactory amenityFactory) {
        this.database = database;
        this.amenityFactory = amenityFactory;
    }

    public List<Amenity> load(String existenceNumber, int stayPosition) {
        return database.query(SELECT_STAY_AMENITIES_SQL, this::readAmenity, existenceNumber, stayPosition);
    }

    public void deleteAll() {
        database.update(DELETE_STAY_AMENITIES_SQL);
    }

    public void save(String existenceNumber, int stayPosition, List<Amenity> amenities) {
        for (Amenity amenity : amenities) {
            database.update(INSERT_STAY_AMENITY_SQL, existenceNumber, stayPosition, amenity.type(),
                    chosenDietTypeOf(amenity), amenity.getEffectiveFromNight());
        }
    }

    private Amenity readAmenity(ResultSet resultSet) throws SQLException {
        Amenity amenity = amenityFactory.createAmenity(
                AmenityType.valueOf(resultSet.getString("amenity")),
                SQLiteDatabase.nullableEnum(resultSet, "chosen_diet", DietType.class));
        amenity.takeEffectFrom(resultSet.getInt("effective_from_night"));
        return amenity;
    }

    private DietType chosenDietTypeOf(Amenity amenity) {
        return amenity instanceof ChosenDietAmenity chosenDietAmenity ? chosenDietAmenity.getChosenDietType() : null;
    }
}

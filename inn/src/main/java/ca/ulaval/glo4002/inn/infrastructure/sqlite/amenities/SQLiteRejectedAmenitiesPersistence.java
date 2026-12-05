package ca.ulaval.glo4002.inn.infrastructure.sqlite.amenities;

import java.sql.ResultSet;
import java.sql.SQLException;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.AmenityRefusal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenity;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteDatabase;

public class SQLiteRejectedAmenitiesPersistence {

    private static final String SELECT_REJECTED_AMENITIES_SQL = """
            SELECT existence_number, amenity, rejected_at_night, reason
            FROM rejected_amenities
            ORDER BY id
            """;
    private static final String DELETE_REJECTED_AMENITIES_SQL = "DELETE FROM rejected_amenities";
    private static final String INSERT_REJECTED_AMENITY_SQL = """
            INSERT INTO rejected_amenities (existence_number, amenity, rejected_at_night, reason)
            VALUES (?, ?, ?, ?)
            """;

    private final SQLiteDatabase database;

    public SQLiteRejectedAmenitiesPersistence(SQLiteDatabase database) {
        this.database = database;
    }

    public RejectedAmenities load() {
        return new RejectedAmenities(database.query(SELECT_REJECTED_AMENITIES_SQL, this::readRejectedAmenity));
    }

    public void save(RejectedAmenities rejectedAmenities) {
        database.update(DELETE_REJECTED_AMENITIES_SQL);
        rejectedAmenities.getAll().forEach(this::saveRejectedAmenity);
    }

    private RejectedAmenity readRejectedAmenity(ResultSet resultSet) throws SQLException {
        return new RejectedAmenity(new ExistenceNumber(resultSet.getString("existence_number")),
                AmenityType.valueOf(resultSet.getString("amenity")), resultSet.getInt("rejected_at_night"),
                AmenityRefusal.valueOf(resultSet.getString("reason")));
    }

    private void saveRejectedAmenity(RejectedAmenity rejectedAmenity) {
        database.update(INSERT_REJECTED_AMENITY_SQL, rejectedAmenity.existenceNumber().value(),
                rejectedAmenity.amenity(), rejectedAmenity.rejectedAtNight(), rejectedAmenity.reason());
    }
}

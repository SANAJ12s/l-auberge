package ca.ulaval.glo4002.inn.infrastructure.sqlite.travellers;

import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.infrastructure.sqlite.SQLiteConnectionFactory;

public class SQLiteTravellersPersistence {

    private final SQLiteConnectionFactory connectionFactory;

    public SQLiteTravellersPersistence(SQLiteConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public Travellers load() {
        // TODO: Load travellers and stays
        return new Travellers();
    }

    public void save(Travellers travellers) {
        // TODO: Save travellers and stays
    }
}

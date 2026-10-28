package ca.ulaval.glo4002.consulate.infrastructure.sqlite;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.Set;

import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateStatus;
import ca.ulaval.glo4002.consulate.domain.DepartureFact;
import ca.ulaval.glo4002.consulate.domain.Fact;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.hearing.CrossingReport;
import ca.ulaval.glo4002.consulate.domain.hearing.HearingReport;

import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.setMoney;
import static ca.ulaval.glo4002.consulate.infrastructure.sqlite.SQLiteColumns.setNullableInteger;

class SQLiteConsulateWriter {

    static final String EFFECTIVE_RULES = "EFFECTIVE";
    static final String PENDING_RULES = "PENDING";

    private static final List<String> TABLES_IN_DELETION_ORDER = List.of(
            "last_crossing_traveller",
            "last_crossing",
            "last_hearing_night",
            "last_hearing",
            "lane_rule",
            "pending_submission",
            "passage_file",
            "night_fact",
            "night_log",
            "consulate");

    private static final String INSERT_CONSULATE_SQL = """
            INSERT INTO consulate (id, current_hearing, last_received_night, last_read_night)
            VALUES (1, ?, ?, ?)
            """;
    private static final String INSERT_NIGHT_LOG_SQL = "INSERT INTO night_log (position, night) VALUES (?, ?)";
    private static final String INSERT_NIGHT_FACT_SQL = """
            INSERT INTO night_fact (night, position, type, existence_number, dimension, mass_kg, species)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String INSERT_PASSAGE_FILE_SQL = """
            INSERT INTO passage_file (existence_number, visit, dimension, mass_kg, species, opened_at_hearing,
                status, boarded_at_hearing, fee_paid)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String INSERT_LANE_RULE_SQL = """
            INSERT INTO lane_rule (kind, dimension, lane, status, entry_quota, crossing_fee, waiting_travellers,
                departure_threshold)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String INSERT_PENDING_SUBMISSION_SQL = "INSERT INTO pending_submission (dimension) VALUES (?)";
    private static final String INSERT_LAST_HEARING_SQL = "INSERT INTO last_hearing (id, number) VALUES (1, ?)";
    private static final String INSERT_LAST_HEARING_NIGHT_SQL = """
            INSERT INTO last_hearing_night (position, night) VALUES (?, ?)
            """;
    private static final String INSERT_LAST_CROSSING_SQL = """
            INSERT INTO last_crossing (position, dimension, lane, entry_quota, quota_used, quota_lost, crossing_fee,
                fee_unit, fee_per_unit, collected)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String INSERT_LAST_CROSSING_TRAVELLER_SQL = """
            INSERT INTO last_crossing_traveller (crossing_position, position, existence_number) VALUES (?, ?, ?)
            """;

    private final Connection connection;

    SQLiteConsulateWriter(Connection connection) {
        this.connection = connection;
    }

    void write(Consulate consulate) throws SQLException {
        deleteAll();
        writeStatus(consulate.getStatus());
        writeNightLogs(consulate.getNightLogs());
        writePassageFiles(consulate.getPassageFiles());
        writeLaneRules(EFFECTIVE_RULES, consulate.getEffectiveRules());
        writeLaneRules(PENDING_RULES, consulate.getPendingRules());
        writePendingSubmissions(consulate.getPendingRules().keySet());
        if (consulate.findLastHearingReport().isPresent()) {
            writeLastHearing(consulate.findLastHearingReport().get());
        }
    }

    private void deleteAll() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            for (String table : TABLES_IN_DELETION_ORDER) {
                statement.executeUpdate("DELETE FROM " + table);
            }
        }
    }

    private void writeStatus(ConsulateStatus status) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_CONSULATE_SQL)) {
            statement.setInt(1, status.currentHearing());
            statement.setInt(2, status.lastReceivedNight());
            statement.setInt(3, status.lastReadNight());
            statement.executeUpdate();
        }
    }

    private void writeNightLogs(List<NightLog> nightLogs) throws SQLException {
        try (PreparedStatement logStatement = connection.prepareStatement(INSERT_NIGHT_LOG_SQL);
                PreparedStatement factStatement = connection.prepareStatement(INSERT_NIGHT_FACT_SQL)) {
            for (int position = 0; position < nightLogs.size(); position++) {
                NightLog nightLog = nightLogs.get(position);
                logStatement.setInt(1, position);
                logStatement.setInt(2, nightLog.getNight());
                logStatement.addBatch();
                addFacts(factStatement, nightLog);
            }
            logStatement.executeBatch();
            factStatement.executeBatch();
        }
    }

    private void addFacts(PreparedStatement statement, NightLog nightLog) throws SQLException {
        List<Fact> facts = nightLog.getFacts();
        for (int position = 0; position < facts.size(); position++) {
            Fact fact = facts.get(position);
            if (fact == null) {
                continue;
            }
            statement.setInt(1, nightLog.getNight());
            statement.setInt(2, position);
            statement.setString(3, fact.getFactType().name());
            if (fact instanceof ArrivalFact arrivalFact) {
                statement.setString(4, arrivalFact.getExistenceNumber());
                statement.setString(5, arrivalFact.getHomeDimension().name());
                statement.setInt(6, arrivalFact.getMassKg());
                statement.setString(7, arrivalFact.getSpecies().name());
            } else if (fact instanceof DepartureFact departureFact) {
                statement.setString(4, departureFact.getExistenceNumber());
                statement.setString(5, null);
                setNullableInteger(statement, 6, null);
                statement.setString(7, null);
            }
            statement.addBatch();
        }
    }

    private void writePassageFiles(List<PassageFile> passageFiles) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_PASSAGE_FILE_SQL)) {
            for (PassageFile file : passageFiles) {
                statement.setString(1, file.getExistenceNumber());
                statement.setInt(2, file.getVisit());
                statement.setString(3, file.getDimension().name());
                statement.setInt(4, file.getMassKg());
                statement.setString(5, file.getSpecies().name());
                statement.setInt(6, file.getOpenedAtHearing());
                statement.setString(7, file.getStatus().name());
                setNullableInteger(statement, 8, file.getBoardedAtHearing());
                setMoney(statement, 9, file.getFeePaid());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void writeLaneRules(String kind, Map<HomeDimension, Lanes> rules) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_LANE_RULE_SQL)) {
            for (Map.Entry<HomeDimension, Lanes> dimensionRules : rules.entrySet()) {
                for (Lane lane : dimensionRules.getValue().values()) {
                    statement.setString(1, kind);
                    statement.setString(2, dimensionRules.getKey().name());
                    statement.setString(3, lane.getLaneEntryType().name());
                    statement.setString(4, lane.getLaneStatus().name());
                    setNullableInteger(statement, 5, lane.getEntryRules().getEntryQuota());
                    setMoney(statement, 6, lane.getEntryRules().getCrossingFee());
                    statement.setInt(7, lane.getWaitingTravellers());
                    setNullableInteger(statement, 8, lane.getDepartureThreshold());
                    statement.addBatch();
                }
            }
            statement.executeBatch();
        }
    }

    private void writePendingSubmissions(Set<HomeDimension> dimensions) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_PENDING_SUBMISSION_SQL)) {
            for (HomeDimension dimension : dimensions) {
                statement.setString(1, dimension.name());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void writeLastHearing(HearingReport report) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_LAST_HEARING_SQL)) {
            statement.setInt(1, report.number());
            statement.executeUpdate();
        }
        try (PreparedStatement statement = connection.prepareStatement(INSERT_LAST_HEARING_NIGHT_SQL)) {
            for (int position = 0; position < report.nightsRead().size(); position++) {
                statement.setInt(1, position);
                statement.setInt(2, report.nightsRead().get(position));
                statement.addBatch();
            }
            statement.executeBatch();
        }
        writeLastCrossings(report.crossings());
    }

    private void writeLastCrossings(List<CrossingReport> crossings) throws SQLException {
        try (PreparedStatement crossingStatement = connection.prepareStatement(INSERT_LAST_CROSSING_SQL);
                PreparedStatement travellerStatement = connection.prepareStatement(
                        INSERT_LAST_CROSSING_TRAVELLER_SQL)) {
            for (int position = 0; position < crossings.size(); position++) {
                CrossingReport crossing = crossings.get(position);
                crossingStatement.setInt(1, position);
                crossingStatement.setString(2, crossing.dimension().name());
                crossingStatement.setString(3, crossing.lane().name());
                crossingStatement.setInt(4, crossing.entryQuota());
                crossingStatement.setInt(5, crossing.quotaUsed());
                crossingStatement.setInt(6, crossing.quotaLost());
                setMoney(crossingStatement, 7, crossing.crossingFee());
                crossingStatement.setString(8, crossing.feeUnit().name());
                setMoney(crossingStatement, 9, crossing.feePerUnit());
                setMoney(crossingStatement, 10, crossing.collected());
                crossingStatement.addBatch();
                addBoardedTravellers(travellerStatement, position, crossing.boardedTravellers());
            }
            crossingStatement.executeBatch();
            travellerStatement.executeBatch();
        }
    }

    private void addBoardedTravellers(PreparedStatement statement, int crossingPosition,
            List<String> boardedTravellers) throws SQLException {
        for (int position = 0; position < boardedTravellers.size(); position++) {
            statement.setInt(1, crossingPosition);
            statement.setInt(2, position);
            statement.setString(3, boardedTravellers.get(position));
            statement.addBatch();
        }
    }
}

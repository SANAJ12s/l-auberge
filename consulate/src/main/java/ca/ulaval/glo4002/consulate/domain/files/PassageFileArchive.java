package ca.ulaval.glo4002.consulate.domain.files;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.DepartureFact;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

public class PassageFileArchive {

    private static final int FIRST_VISIT = 1;

    private final Map<String, List<PassageFile>> filesByExistenceNumber = new HashMap<>();

    public PassageFileArchive() {
    }

    public PassageFileArchive(List<PassageFile> passageFiles) {
        for (PassageFile passageFile : passageFiles) {
            filesByExistenceNumber
                    .computeIfAbsent(passageFile.getExistenceNumber(), existenceNumber -> new ArrayList<>())
                    .add(passageFile);
        }
    }

    public PassageFile getCurrentPassageFile(String existenceNumber) {
        validateFilesExistForExistenceNumber(existenceNumber);

        return filesByExistenceNumber.get(existenceNumber).stream().max(PassageFile::compareTo).orElse(null);
    }

    public PassageFile getVisitPassageFile(String existenceNumber, int visit) {
        validateFilesExistForExistenceNumber(existenceNumber);

        PassageFile passageFile = filesByExistenceNumber.get(existenceNumber)
                .stream()
                .filter(file -> file.getVisit() == visit)
                .findFirst()
                .orElse(null);
        validatePassageFileFound(passageFile, existenceNumber, visit);

        return passageFile;
    }

    private void validateFilesExistForExistenceNumber(String existenceNumber) {
        if (!filesByExistenceNumber.containsKey(existenceNumber)) {
            throw new PassageFileNotFoundException("no file for existence number " + existenceNumber);
        }
    }

    private void validatePassageFileFound(PassageFile passageFile, String existenceNumber, int visit) {
        if (passageFile == null) {
            throw new PassageFileNotFoundException(
                    "visit " + visit + " for existence number " + existenceNumber + " not found");
        }
    }

    public void processTravellerArrival(ArrivalFact arrivalFact, int currentHearing) {
        String existenceNumber = arrivalFact.getExistenceNumber();

        List<PassageFile> files = filesByExistenceNumber.computeIfAbsent(existenceNumber,
                newExistenceNumber -> new ArrayList<>());

        if (!files.isEmpty() && !files.getLast().isClosed()) {
            files.getLast()
                    .updateTravellerInformation(arrivalFact.getHomeDimension(), arrivalFact.getMassKg(),
                            arrivalFact.getSpecies());
            return;
        }

        files.add(new PassageFile(
                existenceNumber,
                nextVisit(files),
                arrivalFact.getHomeDimension(),
                arrivalFact.getMassKg(),
                arrivalFact.getSpecies(),
                currentHearing));
    }

    private int nextVisit(List<PassageFile> files) {
        if (files.isEmpty()) {
            return FIRST_VISIT;
        }
        return files.getLast().getVisit() + 1;
    }

    public PassageFileArchive copy() {
        return new PassageFileArchive(getAllPassageFiles().stream().map(PassageFile::copy).toList());
    }

    public List<PassageFile> getAllPassageFiles() {
        return filesByExistenceNumber.values()
                .stream()
                .flatMap(List::stream)
                .toList();
    }

    public void markTravellerAsReadyToBoard(DepartureFact departureFact) {
        filesByExistenceNumber.getOrDefault(departureFact.getExistenceNumber(), List.of())
                .stream()
                .max(PassageFile::compareTo)
                .ifPresent(PassageFile::markReadyToBoard);
    }

    public List<PassageFile> getPassageFilesReadyToBoard(
            HomeDimension dimension,
            LaneEntryType lane) {
        List<PassageFile> readyToBoard = new ArrayList<>();

        for (List<PassageFile> files : filesByExistenceNumber.values()) {
            for (PassageFile file : files) {
                if (file.isReadyToBoard(dimension, lane)) {
                    readyToBoard.add(file);
                }
            }
        }

        readyToBoard.sort(
                Comparator.comparingInt(PassageFile::getOpenedAtHearing)
                        .thenComparing(PassageFile::getExistenceNumber));

        return List.copyOf(readyToBoard);
    }
}

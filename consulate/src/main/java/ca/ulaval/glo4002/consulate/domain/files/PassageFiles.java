package ca.ulaval.glo4002.consulate.domain.files;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.ArrivalFact;
import ca.ulaval.glo4002.consulate.domain.DepartureFact;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

public class PassageFiles extends HashMap<String, List<PassageFile>> {

    public PassageFile getCurrentPassageFile(String existenceNumber) {
        validateFilesExistForExistenceNumber(existenceNumber);

        return this.get(existenceNumber).stream().max(PassageFile::compareTo).orElse(null);
    }

    public PassageFile getVisitPassageFile(String existenceNumber, int visit) {
        validateFilesExistForExistenceNumber(existenceNumber);

        PassageFile passageFile = this.get(existenceNumber)
                .stream()
                .filter(file -> file.getVisit() == visit)
                .findFirst()
                .orElse(null);
        validatePassageFileFound(passageFile, existenceNumber, visit);

        return passageFile;
    }

    private void validateFilesExistForExistenceNumber(String existenceNumber) {
        if (!this.containsKey(existenceNumber)) {
            throw new FileNotFoundException("no file for existence number " + existenceNumber);
        }
    }

    private void validatePassageFileFound(PassageFile passageFile, String existenceNumber, int visit) {
        if (passageFile == null) {
            throw new FileNotFoundException(
                    "visit " + visit + " for existence number " + existenceNumber + " not found");
        }
    }

    public void processTravellerArrival(ArrivalFact arrivalFact, int currentHearing) {

        String existenceNumber = arrivalFact.getExistenceNumber();

        if (!this.containsKey(existenceNumber)) {
            this.put(existenceNumber, new ArrayList<>());
        }
        List<PassageFile> files = this.get(existenceNumber);

        if (files.isEmpty()) {
            PassageFile newFile = new PassageFile(
                    existenceNumber,
                    1,
                    arrivalFact.getHomeDimension(),
                    arrivalFact.getMassKg(),
                    arrivalFact.getSpecies(),
                    currentHearing);
            files.add(newFile);
            return;
        }

        PassageFile currentFile = files.getLast();

        if (currentFile.getStatus() == FileStatus.CLOSED) {
            int nextVisit = currentFile.getVisit() + 1;
            PassageFile newFile = new PassageFile(
                    existenceNumber,
                    nextVisit,
                    arrivalFact.getHomeDimension(),
                    arrivalFact.getMassKg(),
                    arrivalFact.getSpecies(),
                    currentHearing);
            files.add(newFile);
            return;
        }
        currentFile.updateTravellerInformation(arrivalFact.getHomeDimension(), arrivalFact.getMassKg(),
                arrivalFact.getSpecies());
    }

    public List<PassageFile> getAllPassageFiles() {
        return values().stream()
                .flatMap(List::stream)
                .toList();
    }

    public void markTravellerAsReadyToBoard(DepartureFact departureFact) {
        PassageFile currentFile = getCurrentPassageFile(departureFact.getExistenceNumber());

        currentFile.changeStatus(FileStatus.TO_BOARD);
    }

    public List<PassageFile> getPassageFilesReadyToBoard(
            HomeDimension dimension,
            LaneEntryType lane) {

        List<PassageFile> readyToBoard = new ArrayList<>();

        for (List<PassageFile> files : this.values()) {
            for (PassageFile file : files) {
                if (file.getStatus() == FileStatus.TO_BOARD && file.getDimension() == dimension
                        && file.getLaneEntryType() == lane) {
                    readyToBoard.add(file);
                }
            }
        }

        readyToBoard.sort(
                Comparator.comparingInt(PassageFile::getOpenedAtHearing)
                        .thenComparing(PassageFile::getExistenceNumber));

        return readyToBoard;
    }
}

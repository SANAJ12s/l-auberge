package ca.ulaval.glo4002.consulate.domain.files;

import java.util.HashMap;
import java.util.List;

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
}

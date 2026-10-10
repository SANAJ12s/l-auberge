package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.HashMap;

public class Travellers extends HashMap<ExistanceNumber, Traveller> {

    public Traveller findTraveller(ExistanceNumber existanceNumber) {
        return this.get(existanceNumber);
    }

    public void createTraveller(Traveller traveller) {
        this.put(traveller.getExistanceNumber(), traveller);
    }

    public Traveller findOrCreateTraveller(Traveller traveller) {
        if (!this.containsKey(traveller.getExistanceNumber())) {
            createTraveller(traveller);
        }

        return findTraveller(traveller.getExistanceNumber());
    }
}

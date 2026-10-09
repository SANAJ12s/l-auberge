package ca.ulaval.glo4002.inn.domain.travellers;

public class Traveller {

    private final ExistanceNumber existanceNumber;
    private final String travellerNamee;
    private final Species specie;
    private final int massKg;
    private final HomeDimension homeDimension;
    // private final List<Stay> stays;

    public Traveller(
            ExistanceNumber existanceNumber,
            String travellerNamee,
            Species specie,
            int massKg,
            HomeDimension homeDimension) {
        this.existanceNumber = existanceNumber;
        this.travellerNamee = travellerNamee;
        this.specie = specie;
        this.massKg = massKg;
        this.homeDimension = homeDimension;
        // this.stays = new ArrayList<>();
    }

    public ExistanceNumber getExistanceNumber() {
        return existanceNumber;
    }

    public String getTravellerNamee() {
        return travellerNamee;
    }

    public Species getSpecie() {
        return specie;
    }

    public int getMassKg() {
        return massKg;
    }

    public HomeDimension getHomeDimension() {
        return homeDimension;
    }
}

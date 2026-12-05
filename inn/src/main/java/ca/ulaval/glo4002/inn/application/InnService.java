package ca.ulaval.glo4002.inn.application;

import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.Inn;
import ca.ulaval.glo4002.inn.domain.InnRepository;
import ca.ulaval.glo4002.inn.domain.NoNightExecutedException;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.nightLog.ConsulateGateway;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.pantry.ProcessedOrder;
import ca.ulaval.glo4002.inn.domain.pantry.Subscription;
import ca.ulaval.glo4002.inn.domain.rooms.Dormitory;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyFactory;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyTypes;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingStrategy;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayBreakdown;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;
import jakarta.inject.Inject;

public class InnService {

    private final InnRepository repository;
    private final ConsulateGateway consulateGateway;
    private final StaffingPolicyFactory factory;

    @Inject
    public InnService(InnRepository repository, ConsulateGateway consulateGateway, StaffingPolicyFactory factory) {
        this.repository = repository;
        this.consulateGateway = consulateGateway;
        this.factory = factory;
    }

    public int executeNight(StaffingPolicyTypes policy) {
        Inn inn = repository.getInn();
        StaffingStrategy staffingStrategy = factory.createStaffingStrategy(policy);
        int newCurrentNight = inn.executeNight(staffingStrategy);
        repository.save(inn);
        consulateGateway.transmitNightLog(inn.getLastNightLog());

        return newCurrentNight;
    }

    public int getInnState() {
        Inn inn = repository.getInn();
        return inn.getCurrentNight();
    }

    public List<ProcessedOrder> getOrders() {
        return repository.getInn().getOrders();
    }

    public Pantry getPantry() {
        Inn inn = repository.getInn();
        return inn.getPantry();
    }

    public List<Subscription> getSubscriptions() {
        return repository.getInn().getSubscriptions();
    }

    public Dormitory getDormitory() {
        Inn inn = repository.getInn();
        return inn.getDormitory();
    }

    public RejectedRooms getRejectedRooms() {
        Inn inn = repository.getInn();
        return inn.getRejectedRooms();
    }

    public RejectedAmenities getRejectedAmenities() {
        Inn inn = repository.getInn();
        return inn.getRejectedAmenities();
    }

    public Traveller getTraveller(String existenceNumber) {
        Inn inn = repository.getInn();
        ExistenceNumber number = new ExistenceNumber(existenceNumber);
        return inn.getTraveller(number);
    }

    public StayBreakdown getStayBreakdown(String existenceNumber) {
        Inn inn = repository.getInn();
        return inn.breakdownStay(new ExistenceNumber(existenceNumber));
    }

    public List<Traveller> getPresentTravellers() {
        Inn inn = repository.getInn();
        return inn.getPresentTravellers();
    }

    public Map<Traveller, Metamorph> getPresentMetamorphs() {
        Inn inn = repository.getInn();
        return inn.findPresentMetamorphs();
    }

    public LastNightSummary getLastNight() {
        Inn inn = repository.getInn();
        if (inn.getCurrentNight() == 0) {
            throw new NoNightExecutedException();
        }
        return inn.getLastNightSummary();
    }
}

package ca.ulaval.glo4002.inn.domain.travellers.diet;

public interface Servable {

    PortionWidthdrawal withdrawPlantPortions(int portions);

    PortionWidthdrawal withdrawMeatPortions(int portions);

    PortionWidthdrawal withdrawMineralPortions(int portions);
}

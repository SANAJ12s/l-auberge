package ca.ulaval.glo4002.inn.domain.staff;

import java.util.List;

public enum StaffingPolicy {

    HOUSEKEEPING_FIRST {

        @Override
        public List<Dispatch> order(Dispatch housekeeping, Dispatch kitchen) {
            return List.of(housekeeping, kitchen);
        }
    },
    KITCHEN_FIRST {

        @Override
        public List<Dispatch> order(Dispatch housekeeping, Dispatch kitchen) {
            return List.of(kitchen, housekeeping);
        }
    },
    INVALID {

        @Override
        public List<Dispatch> order(Dispatch housekeeping, Dispatch kitchen) {
            return List.of();
        }
    };

    public static StaffingPolicy fromString(String value) {
        for (StaffingPolicy policy : StaffingPolicy.values()) {
            if (policy.toString().equalsIgnoreCase(value)) {
                return policy;
            }
        }
        return StaffingPolicy.INVALID;
    }

    public abstract List<Dispatch> order(Dispatch housekeeping, Dispatch kitchen);
}

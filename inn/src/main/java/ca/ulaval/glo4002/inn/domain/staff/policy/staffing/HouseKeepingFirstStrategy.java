package ca.ulaval.glo4002.inn.domain.staff.policy.staffing;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.Post;

public class HouseKeepingFirstStrategy implements StaffingStrategy {

    @Override
    public List<Post> postOrder() {
        return List.of(Post.HOUSEKEEPING, Post.KITCHEN);
    }

    @Override
    public StaffingPolicyTypes getStaffingPolicy() {
        return StaffingPolicyTypes.HOUSEKEEPING_FIRST;
    }
}

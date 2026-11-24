package ca.ulaval.glo4002.inn.domain.staff.policy.staffing;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.Post;

public class KitchenFirstStrategy implements StaffingStrategy {

    @Override
    public List<Post> postOrder() {
        return List.of(Post.KITCHEN, Post.HOUSEKEEPING);
    }

    @Override
    public StaffingPolicyTypes getStaffingPolicy() {
        return StaffingPolicyTypes.KITCHEN_FIRST;
    }
}

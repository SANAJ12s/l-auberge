package ca.ulaval.glo4002.inn.domain.staff;

public enum Post {

    KITCHEN,
    FRESHNESS,
    HOUSEKEEPING,
    INVALID;

    public static Post fromString(String value) {
        for (Post post : Post.values()) {
            if (post.toString().equalsIgnoreCase(value)) {
                return post;
            }
        }
        return Post.INVALID;
    }
}

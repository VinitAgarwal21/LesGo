package com.citycompanion.kafka;

public final class KafkaTopics {

    private KafkaTopics() {}

    public static final String ACTIVITY_CREATED = "activity.created";
    public static final String ACTIVITY_UPDATED = "activity.updated";
    public static final String ACTIVITY_CANCELLED = "activity.cancelled";

    public static final String JOIN_REQUESTED = "join.requested";
    public static final String JOIN_APPROVED = "join.approved";
    public static final String JOIN_REJECTED = "join.rejected";

    public static final String NOTIFICATION_REQUESTED = "notification.requested";

    public static final String USER_PROFILE_UPDATED = "user.profile.updated";
    public static final String USER_LOCATION_UPDATED = "user.location.updated";

    public static final String ANALYTICS_ACTIVITY_EVENTS = "analytics.activity.events";
}

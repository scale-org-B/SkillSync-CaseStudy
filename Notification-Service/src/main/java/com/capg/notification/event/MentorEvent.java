package com.capg.notification.event;

public class MentorEvent {

    private Long mentorId;
    private String eventType;

    public MentorEvent() {
    }

    public MentorEvent(Long mentorId, String eventType) {
        this.mentorId = mentorId;
        this.eventType = eventType;
    }

    public Long getMentorId() {
        return mentorId;
    }

    public void setMentorId(Long mentorId) {
        this.mentorId = mentorId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }
}

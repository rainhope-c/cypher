package com.example.Cypher.model;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.util.List;

@Data
@Document(collection = "timelines")
@NoArgsConstructor
@AllArgsConstructor
@JsonPropertyOrder({
        "_id",
        "title",
        "events"
})
public class Timeline {

    @Id
    private ObjectId id;

    @Field("title")
    private String title;

    @Field("events")
    private List<Event> events;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Event {
        @Field("stage")
        private String stage;

        @Field("summary")
        private String summary;

        @Field("time")
        private String time;
    }

    public Timeline(String id, String title, List<Event> events) {
        this.id = isValidObjectId(id) ? new ObjectId(id) : new ObjectId();
        this.title = title;
        this.events = events;
    }

    private boolean isValidObjectId(String id) {
        return id != null && ObjectId.isValid(id);
    }
}
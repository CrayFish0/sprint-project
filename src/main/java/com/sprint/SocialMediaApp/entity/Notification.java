package com.sprint.SocialMediaApp.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    private Integer notificationID;

    private String content;

    private java.sql.Timestamp timestamp;

    private boolean read;

    @ManyToOne
    @JoinColumn(name = "userID")
    private User user;
}

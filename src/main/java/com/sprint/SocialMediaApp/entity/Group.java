package com.sprint.SocialMediaApp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "Groups")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Group {

    @Id
    private Integer groupID;

    private String groupName;

    @ManyToOne
    @JoinColumn(name = "adminID")
    private User admin;

    @ManyToMany
    @JoinTable(name = "GroupMembers", joinColumns = @JoinColumn(name = "groupID"), inverseJoinColumns = @JoinColumn(name = "userID"))
    @Builder.Default
    @JsonIgnore
    private Set<User> members = new HashSet<>();
}

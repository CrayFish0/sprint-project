package com.sprint.SocialMediaApp.controller;

import com.sprint.SocialMediaApp.entity.Group;
import com.sprint.SocialMediaApp.entity.User;
import com.sprint.SocialMediaApp.repository.GroupRepository;
import com.sprint.SocialMediaApp.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/groups")
public class GroupController {

    private final GroupRepository groupRepository;
    private final UserRepository userRepository;

    public GroupController(GroupRepository groupRepository, UserRepository userRepository) {
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
    }

    @PostMapping
    public ResponseEntity<?> createGroup(@RequestBody CreateGroupRequest request) {
        if (request.groupName() == null || request.adminId() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "groupName and adminId are required"));
        }

        Optional<User> admin = userRepository.findById(request.adminId());
        if (admin.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Admin user not found"));
        }

        Group group = new Group();
        group.setGroupID(nextGroupId());
        group.setGroupName(request.groupName());
        group.setAdmin(admin.get());
        group.getMembers().add(admin.get());

        return ResponseEntity.status(HttpStatus.CREATED).body(groupRepository.save(group));
    }

    @GetMapping
    public Object getAllGroups() {
        return groupRepository.findAll();
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<?> getGroupById(@PathVariable Integer groupId) {
        return groupRepository.findById(groupId)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(
                        () -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Group not found")));
    }

    @PutMapping("/{groupId}")
    public ResponseEntity<?> updateGroup(@PathVariable Integer groupId, @RequestBody UpdateGroupRequest request) {
        Optional<Group> optionalGroup = groupRepository.findById(groupId);
        if (optionalGroup.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Group not found"));
        }

        Group group = optionalGroup.get();
        if (request.groupName() != null) {
            group.setGroupName(request.groupName());
        }

        return ResponseEntity.ok(groupRepository.save(group));
    }

    @DeleteMapping("/{groupId}")
    public ResponseEntity<?> deleteGroup(@PathVariable Integer groupId) {
        if (!groupRepository.existsById(groupId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Group not found"));
        }

        groupRepository.deleteById(groupId);
        return ResponseEntity.ok(Map.of("message", "Group deleted"));
    }

    @PostMapping("/{groupId}/members")
    public ResponseEntity<?> addMember(@PathVariable Integer groupId, @RequestBody GroupMemberRequest request) {
        Optional<Group> optionalGroup = groupRepository.findById(groupId);
        if (optionalGroup.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Group not found"));
        }

        if (request.userId() == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "userId is required"));
        }

        Optional<User> user = userRepository.findById(request.userId());
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "User not found"));
        }

        Group group = optionalGroup.get();
        group.getMembers().add(user.get());
        return ResponseEntity.ok(groupRepository.save(group));
    }

    @DeleteMapping("/{groupId}/members/{userId}")
    public ResponseEntity<?> removeMember(@PathVariable Integer groupId, @PathVariable Integer userId) {
        Optional<Group> optionalGroup = groupRepository.findById(groupId);
        if (optionalGroup.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Group not found"));
        }

        Group group = optionalGroup.get();
        group.getMembers().removeIf(member -> member.getUserID().equals(userId));
        return ResponseEntity.ok(groupRepository.save(group));
    }

    private Integer nextGroupId() {
        return groupRepository.findTopByOrderByGroupIDDesc().map(group -> group.getGroupID() + 1).orElse(1);
    }

    public record CreateGroupRequest(String groupName, Integer adminId) {
    }

    public record UpdateGroupRequest(String groupName) {
    }

    public record GroupMemberRequest(Integer userId) {
    }
}

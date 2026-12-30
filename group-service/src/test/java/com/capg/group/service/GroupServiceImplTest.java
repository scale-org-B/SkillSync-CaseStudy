package com.capg.group.service;

import com.capg.group.dto.ApiResponse;
import com.capg.group.dto.CreateGroupRequest;
import com.capg.group.dto.GroupResponse;
import com.capg.group.entity.Group;
import com.capg.group.entity.GroupMember;
import com.capg.group.exception.ResourceNotFoundException;
import com.capg.group.repository.GroupMemberRepository;
import com.capg.group.repository.GroupRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class GroupServiceImplTest {

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private GroupMemberRepository memberRepository;

    @InjectMocks
    private GroupServiceImpl groupService;

    private Group group;
    private GroupMember adminMember;
    private GroupMember regularMember;

    @BeforeEach
    void setUp() {
        group = new Group();
        group.setId(1L);
        group.setName("Java Study Group");
        group.setDescription("Group for Java learners");
        group.setCreatedBy("admin@test.com");

        adminMember = new GroupMember();
        adminMember.setId(10L);
        adminMember.setGroupId(1L);
        adminMember.setUserEmail("admin@test.com");
        adminMember.setRole("ADMIN");

        regularMember = new GroupMember();
        regularMember.setId(11L);
        regularMember.setGroupId(1L);
        regularMember.setUserEmail("user@test.com");
        regularMember.setRole("MEMBER");
    }

    @Test
    void testCreateGroup_Success() {
        CreateGroupRequest request = new CreateGroupRequest();
        request.setName("Java Study Group");
        request.setDescription("Group for Java learners");

        when(groupRepository.save(any(Group.class))).thenReturn(group);
        when(memberRepository.save(any(GroupMember.class))).thenReturn(adminMember);

        Group createdGroup = groupService.createGroup("admin@test.com", request);

        assertNotNull(createdGroup);
        assertEquals(1L, createdGroup.getId());
        assertEquals("admin@test.com", createdGroup.getCreatedBy());

        verify(groupRepository, times(1)).save(any(Group.class));
        verify(memberRepository, times(1)).save(any(GroupMember.class));
    }

    @Test
    void testJoinGroup_Success() {
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(memberRepository.findByGroupIdAndUserEmail(1L, "new@test.com")).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> groupService.joinGroup("new@test.com", 1L));

        verify(memberRepository, times(1)).save(any(GroupMember.class));
    }

    @Test
    void testJoinGroup_GroupNotFound() {
        when(groupRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> groupService.joinGroup("new@test.com", 1L));
    }

    @Test
    void testJoinGroup_AlreadyMember() {
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(memberRepository.findByGroupIdAndUserEmail(1L, "admin@test.com")).thenReturn(Optional.of(adminMember));

        assertThrows(RuntimeException.class, () -> groupService.joinGroup("admin@test.com", 1L));
    }

    @Test
    void testGetGroup_Success() {
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(memberRepository.findByGroupId(1L)).thenReturn(List.of(adminMember, regularMember));

        GroupResponse response = groupService.getGroup(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(2, response.getMembers().size());
        assertEquals("admin@test.com", response.getMembers().get(0).getEmail());
    }

    @Test
    void testGetGroup_NotFound() {
        when(groupRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> groupService.getGroup(1L));
    }

    @Test
    void testLeaveGroup_Success() {
        when(memberRepository.findByGroupIdAndUserEmail(1L, "user@test.com")).thenReturn(Optional.of(regularMember));

        assertDoesNotThrow(() -> groupService.leaveGroup("user@test.com", 1L));

        verify(memberRepository, times(1)).delete(regularMember);
    }

    @Test
    void testLeaveGroup_OnlyAdmin() {
        when(memberRepository.findByGroupIdAndUserEmail(1L, "admin@test.com")).thenReturn(Optional.of(adminMember));
        when(memberRepository.countByGroupIdAndRole(1L, "ADMIN")).thenReturn(1L);

        assertThrows(RuntimeException.class, () -> groupService.leaveGroup("admin@test.com", 1L));
        verify(memberRepository, never()).delete(any(GroupMember.class));
    }

    @Test
    void testLeaveGroup_NotMember() {
        when(memberRepository.findByGroupIdAndUserEmail(1L, "user@test.com")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> groupService.leaveGroup("user@test.com", 1L));
    }

    @Test
    void testRemoveMember_Success() {
        when(memberRepository.findByGroupIdAndUserEmail(1L, "admin@test.com")).thenReturn(Optional.of(adminMember));
        when(memberRepository.findByGroupIdAndUserEmail(1L, "user@test.com")).thenReturn(Optional.of(regularMember));

        ApiResponse<String> response = groupService.removeMember("admin@test.com", 1L, "user@test.com");

        assertTrue(response.isSuccess());
        verify(memberRepository, times(1)).delete(regularMember);
    }

    @Test
    void testRemoveMember_NotAdmin() {
        when(memberRepository.findByGroupIdAndUserEmail(1L, "user@test.com")).thenReturn(Optional.of(regularMember));

        ApiResponse<String> response = groupService.removeMember("user@test.com", 1L, "other@test.com");

        assertTrue(response.isSuccess());
        assertEquals("Only admin can remove members", response.getMessage());
        verify(memberRepository, never()).delete(any(GroupMember.class));
    }

    @Test
    void testGetMyGroups() {
        when(memberRepository.findByUserEmail("admin@test.com")).thenReturn(List.of(adminMember));
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));

        List<GroupResponse> responses = groupService.getMyGroups("admin@test.com");

        assertFalse(responses.isEmpty());
        assertEquals(1, responses.size());
        assertEquals("Java Study Group", responses.get(0).getName());
    }

    @Test
    void testGetAllGroups() {
        when(groupRepository.findAll()).thenReturn(List.of(group));

        List<GroupResponse> responses = groupService.getAllGroups();

        assertFalse(responses.isEmpty());
        assertEquals(1, responses.size());
    }

    @Test
    void testGetGroupMembers() {
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(memberRepository.findByGroupId(1L)).thenReturn(List.of(adminMember, regularMember));

        List<GroupMember> members = groupService.getGroupMembers(1L);

        assertEquals(2, members.size());
    }
}

package com.capg.mentor.service;

import com.capg.mentor.client.SkillClient;
import com.capg.mentor.client.UserClient;
import com.capg.mentor.dto.SkillDto;
import com.capg.mentor.dto.UserDto;
import com.capg.mentor.dto.request.AvailabilityRequest;
import com.capg.mentor.dto.request.MentorRequest;
import com.capg.mentor.dto.response.ApprovedMentorResponse;
import com.capg.mentor.dto.response.MentorResponse;
import com.capg.mentor.entity.Availability;
import com.capg.mentor.entity.Mentor;
import com.capg.mentor.entity.MentorSkill;
import com.capg.mentor.enums.MentorStatus;
import com.capg.mentor.exception.BadRequestException;
import com.capg.mentor.exception.ResourceNotFoundException;
import com.capg.mentor.repository.AvailabilityRepository;
import com.capg.mentor.repository.MentorRepository;
import com.capg.mentor.repository.MentorSkillRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MentorServiceImplTest {

    @Mock
    private MentorRepository mentorRepository;
    @Mock
    private MentorSkillRepository mentorSkillRepository;
    @Mock
    private AvailabilityRepository availabilityRepository;
    @Mock
    private UserClient userClient;
    @Mock
    private SkillClient skillClient;

    @InjectMocks
    private MentorServiceImpl mentorService;

    private Mentor mentor;
    private MentorRequest mentorRequest;
    private UserDto userDto;
    private SkillDto skillDto;

    @BeforeEach
    void setUp() {
        mentor = new Mentor();
        mentor.setMentorId(1L);
        mentor.setUserId(10L);
        mentor.setStatus(MentorStatus.PENDING);
        mentor.setRating(0.0);

        mentorRequest = new MentorRequest();
        mentorRequest.setUserId(10L);
        //mentorRequest.setReason("Passionate about teaching.");
        mentorRequest.setSkillIds(List.of(100L));

        userDto = new UserDto();
        userDto.setId(10L);
        userDto.setEmail("user@test.com");
        userDto.setRole("USER");

        skillDto = new SkillDto();
        skillDto.setId(100L);
        skillDto.setName("Java");
    }

    @Test
    void testApplyForMentor_Success() {
        when(mentorRepository.countByUserId(10L)).thenReturn(0L);
        when(userClient.getUserById(10L)).thenReturn(userDto);
        when(skillClient.getSkillById(100L)).thenReturn(skillDto);
        when(mentorRepository.save(any(Mentor.class))).thenReturn(mentor);
        MentorSkill mentorSkill = new MentorSkill(1L, 1L, 100L);
        when(mentorSkillRepository.saveAll(anyList())).thenReturn(List.of(mentorSkill));

        MentorResponse response = mentorService.applyForMentor(mentorRequest);
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(10L, response.getUserId());
        //assertEquals(MentorStatus.PENDING.name(), response.getStatus());
        verify(mentorRepository, times(1)).save(any(Mentor.class));
        verify(mentorSkillRepository, times(1)).saveAll(anyList());
    }

    @Test
    void testApplyForMentor_AlreadyApplied() {
        when(mentorRepository.countByUserId(10L)).thenReturn(1L);

        assertThrows(BadRequestException.class, () -> mentorService.applyForMentor(mentorRequest));
        verify(mentorRepository, never()).save(any(Mentor.class));
    }

    @Test
    void testApplyForMentor_UserNotFound() {
        when(mentorRepository.countByUserId(10L)).thenReturn(0L);
        when(userClient.getUserById(10L)).thenReturn(null);

        assertThrows(ResourceNotFoundException.class, () -> mentorService.applyForMentor(mentorRequest));
    }

    @Test
    void testGetMentorById_Success() {
        when(mentorRepository.findById(1L)).thenReturn(Optional.of(mentor));
        when(mentorSkillRepository.findByMentorId(1L)).thenReturn(List.of(new MentorSkill(1L, 1L, 100L)));
        when(skillClient.getSkillById(100L)).thenReturn(skillDto);

        MentorResponse response = mentorService.getMentorById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(10L, response.getUserId());
    }

    @Test
    void testGetMentorById_NotFound() {
        when(mentorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> mentorService.getMentorById(1L));
    }

    @Test
    void testGetAllMentors() {
        when(mentorRepository.findAll()).thenReturn(List.of(mentor));
        when(mentorSkillRepository.findByMentorId(1L)).thenReturn(List.of(new MentorSkill(1L, 1L, 100L)));
        when(skillClient.getSkillById(100L)).thenReturn(skillDto);

        List<MentorResponse> responses = mentorService.getAllMentors();

        assertFalse(responses.isEmpty());
        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).getId());
    }

    @Test
    void testAddAvailability_Success() {
        when(mentorRepository.findById(1L)).thenReturn(Optional.of(mentor));
        AvailabilityRequest req = new AvailabilityRequest();
        req.setMentorId(1L);
        req.setStartTime(LocalDateTime.now().plusDays(1));
        req.setEndTime(LocalDateTime.now().plusDays(1).plusHours(1));

        assertDoesNotThrow(() -> mentorService.addAvailability(req));
        verify(availabilityRepository, times(1)).save(any(Availability.class));
    }

    @Test
    void testAddAvailability_InvalidTime() {
        when(mentorRepository.findById(1L)).thenReturn(Optional.of(mentor));
        AvailabilityRequest req = new AvailabilityRequest();
        req.setMentorId(1L);
        req.setStartTime(LocalDateTime.now().plusHours(2));
        req.setEndTime(LocalDateTime.now().plusHours(1));

        assertThrows(BadRequestException.class, () -> mentorService.addAvailability(req));
        verify(availabilityRepository, never()).save(any(Availability.class));
    }

    @Test
    void testApproveMentor_Success() {
        when(mentorRepository.findById(1L)).thenReturn(Optional.of(mentor));
        when(mentorRepository.save(any(Mentor.class))).thenReturn(mentor);

        ApprovedMentorResponse response = mentorService.approveMentor(1L);

        assertNotNull(response);
        verify(userClient, times(1)).updateUserRole(10L, "MENTOR");
        verify(mentorRepository, times(1)).save(mentor);
        assertEquals(MentorStatus.APPROVED, mentor.getStatus());
    }

    @Test
    void testDenyMentor_Success() {
        when(mentorRepository.findById(1L)).thenReturn(Optional.of(mentor));

        mentorService.denyMentor(1L);

        verify(mentorRepository, times(1)).save(mentor);
        assertEquals(MentorStatus.REJECTED, mentor.getStatus());
    }

    @Test
    void testUpdateRating_Success() {
        when(mentorRepository.findById(1L)).thenReturn(Optional.of(mentor));

        mentorService.updateRating(1L, 4.5);

        verify(mentorRepository, times(1)).save(mentor);
        assertEquals(4.5, mentor.getRating());
    }
}

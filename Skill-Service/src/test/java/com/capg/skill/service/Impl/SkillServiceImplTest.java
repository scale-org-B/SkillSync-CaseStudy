package com.capg.skill.service.Impl;

import com.capg.skill.dto.request.SkillRequest;
import com.capg.skill.dto.response.SkillResponse;
import com.capg.skill.entity.Skill;
import com.capg.skill.exceptions.BadRequestException;
import com.capg.skill.exceptions.ResourceNotFoundException;
import com.capg.skill.repository.SkillRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SkillServiceImplTest {

    @Mock
    private SkillRepository skillRepository;

    @InjectMocks
    private SkillServiceImpl skillService;

    private Skill skill;
    private SkillRequest skillRequest;

    @BeforeEach
    void setUp() {
        skill = new Skill();
        skill.setId(1L);
        skill.setName("Java");

        skillRequest = new SkillRequest();
        skillRequest.setName("Java");
    }

    @Test
    void testCreateSkill_Success() {
        when(skillRepository.findByName("Java")).thenReturn(Optional.empty());
        when(skillRepository.save(any(Skill.class))).thenReturn(skill);

        SkillResponse response = skillService.createSkill(skillRequest);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Java", response.getName());

        verify(skillRepository, times(1)).save(any(Skill.class));
    }

    @Test
    void testCreateSkill_Duplicate() {
        when(skillRepository.findByName("Java")).thenReturn(Optional.of(skill));

        assertThrows(BadRequestException.class, () -> skillService.createSkill(skillRequest));
        verify(skillRepository, never()).save(any(Skill.class));
    }

    @Test
    void testGetAllSkills() {
        when(skillRepository.findAll()).thenReturn(List.of(skill));

        List<SkillResponse> responses = skillService.getAllSkills();

        assertFalse(responses.isEmpty());
        assertEquals(1, responses.size());
        assertEquals("Java", responses.get(0).getName());
    }

    @Test
    void testGetSkillById_Success() {
        when(skillRepository.findById(1L)).thenReturn(Optional.of(skill));

        SkillResponse response = skillService.getSkillById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Java", response.getName());
    }

    @Test
    void testGetSkillById_NotFound() {
        when(skillRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> skillService.getSkillById(1L));
    }
}

package com.skillbiosis.service;

import com.skillbiosis.model.*;
import com.skillbiosis.repository.*;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class SkillServiceTest {

    SkillRepository skillRepo = mock(SkillRepository.class);
    CategoryRepository categoryRepo = mock(CategoryRepository.class);
    CurrentUserService currentUser = mock(CurrentUserService.class);

    SkillService service = new SkillService(skillRepo, categoryRepo, currentUser);

    @Test
    void approveSkill_changesStatusToApproved() {
        Skill skill = new Skill();
        skill.setId(1L);
        skill.setStatus(SkillStatus.WAITING);

        when(skillRepo.findById(1L)).thenReturn(Optional.of(skill));

        service.approveSkill(1L);

        ArgumentCaptor<Skill> captor = ArgumentCaptor.forClass(Skill.class);
        verify(skillRepo).save(captor.capture());

        assertEquals(SkillStatus.APPROVED, captor.getValue().getStatus());
    }

    @Test
    void rejectSkill_changesStatusToRejected() {
        Skill skill = new Skill();
        skill.setId(1L);
        skill.setStatus(SkillStatus.WAITING);

        when(skillRepo.findById(1L)).thenReturn(Optional.of(skill));

        service.rejectSkill(1L);

        ArgumentCaptor<Skill> captor = ArgumentCaptor.forClass(Skill.class);
        verify(skillRepo).save(captor.capture());

        assertEquals(SkillStatus.REJECTED, captor.getValue().getStatus());
    }
}

package com.skillbiosis.controller;

import com.skillbiosis.service.SkillService;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class ManagerControllerTest {

    @Test
    void approve_callsService() {
        SkillService service = mock(SkillService.class);
        ManagerController controller = new ManagerController(service);

        var response = controller.approve(1L).getBody();

        verify(service).approveSkill(1L);
        assertEquals("ok", ((Map<?,?>)response).get("status"));
    }

    @Test
    void reject_callsService() {
        SkillService service = mock(SkillService.class);
        ManagerController controller = new ManagerController(service);

        var response = controller.reject(1L, Map.of("reason", "bad")).getBody();

        verify(service).rejectSkill(1L);
        assertEquals("ok", ((Map<?,?>)response).get("status"));
    }
}

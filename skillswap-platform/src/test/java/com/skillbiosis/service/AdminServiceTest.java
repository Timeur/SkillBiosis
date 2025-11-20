package com.skillbiosis.service;

import com.skillbiosis.repository.CategoryRepository;
import com.skillbiosis.repository.SkillRepository;
import com.skillbiosis.repository.UserRepository;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class AdminServiceTest {

    @Test
    void getAllUsers_callsRepository() {
        UserRepository ur = mock(UserRepository.class);
        CategoryRepository cr = mock(CategoryRepository.class);
        SkillRepository sr = mock(SkillRepository.class);
        CurrentUserService cus = mock(CurrentUserService.class); // <- важный мок

        // Передаём все четыре зависимости
        AdminService service = new AdminService(ur, cr, sr, cus);

        service.getAllUsers();

        verify(ur).findAll();
    }
}

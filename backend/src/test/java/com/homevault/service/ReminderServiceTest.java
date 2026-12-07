package com.homevault.service;

import com.homevault.dto.ReminderDto;
import com.homevault.entity.Household;
import com.homevault.entity.Reminder;
import com.homevault.entity.User;
import com.homevault.exception.ForbiddenException;
import com.homevault.repository.HouseholdRepository;
import com.homevault.repository.ReminderRepository;
import com.homevault.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReminderServiceTest {

    @Mock private ReminderRepository reminderRepository;
    @Mock private UserRepository userRepository;
    @Mock private HouseholdRepository householdRepository;

    @InjectMocks
    private ReminderService reminderService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("Sagarika", "sagarika@example.com", "password123");
        user.setId(1L);
    }

    @Test
    void createReminder_rejectsHouseholdUserIsNotIn() {
        User stranger = new User("Stranger", "stranger@example.com", "pass1234");
        stranger.setId(2L);
        Household household = new Household("Smith Family", stranger);
        household.setId(5L);

        ReminderDto dto = new ReminderDto();
        dto.setTitle("Pay rent");
        dto.setHouseholdId(5L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(householdRepository.findById(5L)).thenReturn(Optional.of(household));

        assertThrows(ForbiddenException.class, () -> reminderService.createReminder(dto, 1L));
        verify(reminderRepository, never()).save(any());
    }

    @Test
    void createReminder_addsToHouseholdWhenUserIsMember() {
        Household household = new Household("Pandey Family", user);
        household.setId(5L);

        ReminderDto dto = new ReminderDto();
        dto.setTitle("Pay rent");
        dto.setHouseholdId(5L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(householdRepository.findById(5L)).thenReturn(Optional.of(household));
        when(reminderRepository.save(any(Reminder.class))).thenAnswer(inv -> inv.getArgument(0));

        ReminderDto result = reminderService.createReminder(dto, 1L);

        assertEquals(5L, result.getHouseholdId());
    }
}

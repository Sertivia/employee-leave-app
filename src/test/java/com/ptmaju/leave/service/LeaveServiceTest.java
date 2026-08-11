package com.ptmaju.leave.service;

import com.ptmaju.leave.exception.LeaveRequestNotFoundException;
import com.ptmaju.leave.model.LeaveRequest;
import com.ptmaju.leave.repository.LeaveRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class LeaveServiceTest {

    private LeaveRequestRepository repository;
    private LeaveService leaveService;

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(LeaveRequestRepository.class);
        leaveService = new LeaveService(repository);
    }

    @Test
    void submitRequest_shouldSaveWithPendingStatus() {
        LeaveRequest request = sampleRequest();
        when(repository.save(any(LeaveRequest.class))).thenReturn(request);

        LeaveRequest result = leaveService.submitRequest(request);

        assertEquals(LeaveRequest.LeaveStatus.PENDING, result.getStatus());
    }

    @Test
    void submitRequest_shouldThrow_whenStartDateAfterEndDate() {
        LeaveRequest request = sampleRequest();
        request.setStartDate(LocalDate.of(2026, 8, 20));
        request.setEndDate(LocalDate.of(2026, 8, 10));

        assertThrows(IllegalArgumentException.class, () -> leaveService.submitRequest(request));
    }

    @Test
    void approve_shouldChangeStatusToApproved() {
        LeaveRequest request = sampleRequest();
        request.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(request));
        when(repository.save(any(LeaveRequest.class))).thenReturn(request);

        LeaveRequest result = leaveService.approve(1L);

        assertEquals(LeaveRequest.LeaveStatus.APPROVED, result.getStatus());
    }

    @Test
    void getRequestById_shouldThrow_whenNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(LeaveRequestNotFoundException.class, () -> leaveService.getRequestById(99L));
    }

    @Test
    void calculateLeaveDays_shouldReturnInclusiveDayCount() {
        LeaveRequest request = sampleRequest();
        request.setStartDate(LocalDate.of(2026, 8, 10));
        request.setEndDate(LocalDate.of(2026, 8, 12));

        assertEquals(3, leaveService.calculateLeaveDays(request));
    }

    private LeaveRequest sampleRequest() {
        LeaveRequest request = new LeaveRequest();
        request.setEmployeeName("Budi Santoso");
        request.setStartDate(LocalDate.of(2026, 8, 10));
        request.setEndDate(LocalDate.of(2026, 8, 12));
        request.setReason("Annual leave");
        return request;
    }
}

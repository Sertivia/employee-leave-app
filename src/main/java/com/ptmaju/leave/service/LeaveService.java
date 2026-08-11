package com.ptmaju.leave.service;

import com.ptmaju.leave.exception.LeaveRequestNotFoundException;
import com.ptmaju.leave.model.LeaveRequest;
import com.ptmaju.leave.repository.LeaveRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LeaveService {

    private final LeaveRequestRepository repository;

    @Autowired
    public LeaveService(LeaveRequestRepository repository) {
        this.repository = repository;
    }

    public LeaveRequest submitRequest(LeaveRequest request) {
        validateDateRange(request);
        request.setStatus(LeaveRequest.LeaveStatus.PENDING);
        return repository.save(request);
    }

    public List<LeaveRequest> getAllRequests() {
        return repository.findAll();
    }

    public LeaveRequest getRequestById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new LeaveRequestNotFoundException(id));
    }

    public LeaveRequest approve(Long id) {
        LeaveRequest request = getRequestById(id);
        request.setStatus(LeaveRequest.LeaveStatus.APPROVED);
        return repository.save(request);
    }

    public LeaveRequest reject(Long id) {
        LeaveRequest request = getRequestById(id);
        request.setStatus(LeaveRequest.LeaveStatus.REJECTED);
        return repository.save(request);
    }

    public long calculateLeaveDays(LeaveRequest request) {
        return ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;
    }

    private void validateDateRange(LeaveRequest request) {
        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new IllegalArgumentException("Start date must not be after end date");
        }
    }
}

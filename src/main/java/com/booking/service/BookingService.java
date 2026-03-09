package com.booking.service;

import com.booking.dto.BookingRequest;
import com.booking.entity.Booking;
import com.booking.entity.BookingStatus;
import com.booking.entity.Resource;
import com.booking.exception.BookingNotFoundException;
import com.booking.exception.InvalidStatusTransitionException;
import com.booking.exception.ResourceNotFoundException;
import com.booking.exception.ResourceUnavailableException;
import com.booking.repository.BookingRepository;
import com.booking.repository.ResourceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ResourceRepository resourceRepository;

    public BookingService(BookingRepository bookingRepository, ResourceRepository resourceRepository) {
        this.bookingRepository = bookingRepository;
        this.resourceRepository = resourceRepository;
    }

    @Transactional
    public Booking createBooking(BookingRequest request) {
        Resource resource = resourceRepository.findWithLockById(request.getResourceId())
                .orElseThrow(() -> new ResourceNotFoundException("Resource not found"));

        List<Booking> conflicts = bookingRepository.findConflictingBookings(
                resource.getId(),
                request.getStartTime(),
                request.getEndTime(),
                BookingStatus.CANCELLED
        );

        if (!conflicts.isEmpty()) {
            throw new ResourceUnavailableException("Resource is already booked for the selected time range");
        }

        Booking booking = new Booking();
        booking.setResourceId(resource.getId());
        booking.setStartTime(request.getStartTime());
        booking.setEndTime(request.getEndTime());
        booking.setStatus(BookingStatus.PENDING);

        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking updateStatus(Long bookingId, BookingStatus newStatus) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new BookingNotFoundException("Booking not found"));

        BookingStatus currentStatus = booking.getStatus();

        if (newStatus == BookingStatus.CANCELLED) {
            if (currentStatus != BookingStatus.PENDING && currentStatus != BookingStatus.CONFIRMED) {
                throw new InvalidStatusTransitionException("Cannot cancel booking from status " + currentStatus);
            }
        }

        booking.setStatus(newStatus);
        return bookingRepository.save(booking);
    }
}

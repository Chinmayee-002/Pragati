package com.pragati.service;

import com.pragati.dto.BookingDTO;
import com.pragati.exception.BadRequestException;
import com.pragati.exception.ResourceNotFoundException;
import com.pragati.model.Booking;
import com.pragati.model.Service; // MUST map to service_offerings table
import com.pragati.model.User;
import com.pragati.repository.BookingRepository;
import com.pragati.repository.ServiceRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ServiceRepository serviceRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * ========================
     * CREATE BOOKING
     * ========================
     */
    @Transactional
    public BookingDTO createBooking(BookingDTO bookingDTO) {

        User currentUser = authService.getCurrentUser();

        Service service = ensureServiceOfferingExists(bookingDTO.getServiceId());

        if (!Boolean.TRUE.equals(service.getIsActive())) {
            throw new BadRequestException("This service is not available");
        }

        if (bookingDTO.getBookingDate().isBefore(LocalDate.now())) {
            throw new BadRequestException("Booking date must be in the future");
        }

        int hours = bookingDTO.getHours() != null ? bookingDTO.getHours() : 1;
        if (hours <= 0) {
            throw new BadRequestException("Booking hours must be at least 1");
        }

        Booking booking = new Booking();
        booking.setUser(currentUser);
        booking.setService(service);
        booking.setBookingDate(bookingDTO.getBookingDate());
        booking.setServiceAddress(bookingDTO.getServiceAddress());
        booking.setContactPhone(bookingDTO.getContactPhone());
        booking.setNotes(bookingDTO.getNotes());
        booking.setPrice(service.getPrice());
        booking.setHours(hours);
        booking.setTotalAmount(service.getPrice() * hours);
        booking.setStatus("PENDING");

        return convertToDTO(bookingRepository.save(booking));
    }

    /**
     * ========================
     * ENSURE SERVICE EXISTS
     * ========================
     */
    private Service ensureServiceOfferingExists(Long serviceId) {

        // 1️⃣ Try JPA (service_offerings)
        Service service = serviceRepository.findById(serviceId).orElse(null);
        if (service != null) {
            return service;
        }

        // 2️⃣ Check legacy services table
        Boolean legacyExists = jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM services WHERE id = ?)",
                Boolean.class,
                serviceId
        );

        if (Boolean.FALSE.equals(legacyExists)) {
            throw new ResourceNotFoundException("Service", "id", serviceId);
        }

        logger.info("Migrating legacy service {} into service_offerings", serviceId);

        // 3️⃣ Copy legacy → service_offerings (FIXED: includes `name`)
        jdbcTemplate.update(
        		"""
        	    INSERT INTO service_offerings
        	    (id,
        	     name,
        	     service_name,
        	     price,
        	     price_per_hour,
        	     description,
        	     category,
        	     duration_hours,
        	     image_url,
        	     provider_id,
        	     is_active,
        	     created_at,
        	     updated_at)
        	    SELECT
        	        s.id,
        	        s.name,
        	        s.name,
        	        s.price,        -- 👈 REQUIRED (NOT NULL)
        	        s.price,        -- legacy compatibility
        	        s.description,
        	        s.category,
        	        s.duration_hours,
        	        s.image_url,
        	        s.provider_id,
        	        s.is_active,
        	        s.created_at,
        	        s.updated_at
        	    FROM services s
        	    WHERE s.id = ?
        	      AND NOT EXISTS (
        	          SELECT 1 FROM service_offerings so WHERE so.id = s.id
        	      )
        	    """,
                serviceId
        );

        // 4️⃣ Clear persistence context and reload as MANAGED entity
        entityManager.clear();

        return serviceRepository.findById(serviceId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Service", "id", serviceId));
    }

    /**
     * ========================
     * READ OPERATIONS
     * ========================
     */
    @Transactional(readOnly = true)
    public List<BookingDTO> getUserBookings() {
        User currentUser = authService.getCurrentUser();

        return bookingRepository.findByUserOrderByCreatedAtDesc(currentUser)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BookingDTO getBookingById(Long id) {

        User currentUser = authService.getCurrentUser();

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", id));

        if (!booking.getUser().getId().equals(currentUser.getId())) {
            throw new BadRequestException("You can only view your own bookings");
        }

        return convertToDTO(booking);
    }

    @Transactional(readOnly = true)
    public List<BookingDTO> getProviderBookings() {

        User currentUser = authService.getCurrentUser();

        return bookingRepository.findBookingsByProviderId(currentUser.getId())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * ========================
     * UPDATE / CANCEL
     * ========================
     */
    @Transactional
    public BookingDTO updateBookingStatus(Long id, String status) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", id));

        List<String> validStatuses =
                List.of("PENDING", "CONFIRMED", "COMPLETED", "CANCELLED");

        if (!validStatuses.contains(status)) {
            throw new BadRequestException("Invalid status: " + status);
        }

        booking.setStatus(status);
        return convertToDTO(bookingRepository.save(booking));
    }

    @Transactional
    public void cancelBooking(Long id) {

        User currentUser = authService.getCurrentUser();

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", "id", id));

        if (!booking.getUser().getId().equals(currentUser.getId())) {
            throw new BadRequestException("You can only cancel your own bookings");
        }

        if ("COMPLETED".equals(booking.getStatus())) {
            throw new BadRequestException("Cannot cancel completed bookings");
        }

        booking.setStatus("CANCELLED");
        bookingRepository.save(booking);
    }

    /**
     * ========================
     * DTO MAPPING
     * ========================
     */
    private BookingDTO convertToDTO(Booking booking) {

        BookingDTO dto = new BookingDTO();
        dto.setId(booking.getId());
        dto.setServiceId(booking.getService().getId());
        dto.setBookingDate(booking.getBookingDate());
        dto.setServiceAddress(booking.getServiceAddress());
        dto.setContactPhone(booking.getContactPhone());
        dto.setNotes(booking.getNotes());
        dto.setServiceName(booking.getService().getName());
        dto.setProviderName(booking.getService().getProvider().getName());
        dto.setPrice(booking.getPrice());
        dto.setStatus(booking.getStatus());
        dto.setHours(booking.getHours());
        dto.setTotalAmount(booking.getTotalAmount());

        return dto;
    }
}

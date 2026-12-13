
package com.skillexchange.controller;

import com.skillexchange.entity.ServiceListing;
import com.skillexchange.repository.BookingRepository;
import com.skillexchange.repository.ServiceListingRepository;
import com.skillexchange.repository.UserRepository;
import com.skillexchange.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final UserRepository userRepository;
    private final ServiceListingRepository serviceListingRepository;
    private final BookingRepository bookingRepository;

    public AdminController(
            AdminService adminService,
            UserRepository userRepository,
            ServiceListingRepository serviceListingRepository,
            BookingRepository bookingRepository) {
        this.adminService = adminService;
        this.userRepository = userRepository;
        this.serviceListingRepository = serviceListingRepository;
        this.bookingRepository = bookingRepository;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboardStatistics());
    }

    @GetMapping("/users")
    public ResponseEntity<?> getUsers() {
        List<Map<String, Object>> users = userRepository.findAll()
                .stream()
                .map(user -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", user.getId());
                    item.put("fullName", user.getFullName());
                    item.put("email", user.getEmail());
                    item.put("role", user.getRole().name());
                    item.put("createdAt", user.getCreatedAt());
                    return item;
                })
                .toList();

        return ResponseEntity.ok(users);
    }

    @GetMapping("/services")
    public ResponseEntity<?> getServices() {
        List<Map<String, Object>> services = serviceListingRepository.findAll()
                .stream()
                .map(service -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", service.getId());
                    item.put("title", service.getTitle());
                    item.put("category", service.getCategory());
                    item.put("price", service.getPrice());
                    item.put("active", service.isActive());
                    item.put("providerId", service.getProvider().getId());
                    item.put("providerName", service.getProvider().getFullName());
                    item.put("createdAt", service.getCreatedAt());
                    return item;
                })
                .toList();

        return ResponseEntity.ok(services);
    }

    @GetMapping("/bookings")
    public ResponseEntity<?> getBookings() {
        List<Map<String, Object>> bookings = bookingRepository.findAll()
                .stream()
                .map(booking -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("bookingId", booking.getId());
                    item.put("customerName", booking.getCustomer().getFullName());
                    item.put("serviceTitle", booking.getServiceListing().getTitle());
                    item.put("providerName",
                            booking.getServiceListing().getProvider().getFullName());
                    item.put("price", booking.getServiceListing().getPrice());
                    item.put("status", booking.getStatus().name());
                    item.put("createdAt", booking.getCreatedAt());
                    return item;
                })
                .toList();

        return ResponseEntity.ok(bookings);
    }

    @PatchMapping("/services/{serviceId}/status")
    @Transactional
    public ResponseEntity<?> updateServiceStatus(
            @PathVariable Long serviceId,
            @RequestBody Map<String, Boolean> request) {

        Boolean active = request.get("active");

        if (active == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "The active field is required"));
        }

        ServiceListing service = serviceListingRepository.findById(serviceId)
                .orElse(null);

        if (service == null) {
            return ResponseEntity.notFound().build();
        }

        service.setActive(active);
        serviceListingRepository.save(service);

        return ResponseEntity.ok(Map.of(
                "message", active
                        ? "Service activated successfully"
                        : "Service deactivated successfully",
                "id", service.getId(),
                "active", service.isActive()));
    }
}

package com.example.library.controller;

import com.example.library.entity.Borrow;
import com.example.library.service.BorrowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/borrows")
@CrossOrigin(origins = "*")
@Tag(name = "Borrows", description = "Borrow management endpoints (borrow and return books)")
@SecurityRequirement(name = "bearerAuth")
public class BorrowController {

    @Autowired
    private BorrowService borrowService;

    // ================= GET ALL BORROWS (ADMIN) =================

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all borrow records", description = "Accessible by ADMIN only")
    public List<Borrow> getAllBorrows() {
        return borrowService.getAllBorrows();
    }

    // ================= GET BORROW BY ID (ADMIN, USER) =================

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Get borrow record by ID", description = "Accessible by ADMIN and USER roles")
    public ResponseEntity<?> getBorrowById(@PathVariable Long id) {
        return borrowService.getBorrowById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ================= CREATE BORROW (USER, ADMIN) =================

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(
        summary = "Borrow a book",
        description = "Pass userId and bookId in request body. Decrements available copy count."
    )
    public ResponseEntity<?> createBorrow(@RequestBody Map<String, Long> request) {
        Long userId = request.get("userId");
        Long bookId = request.get("bookId");

        if (userId == null || bookId == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "userId and bookId are required"));
        }

        try {
            Borrow borrow = borrowService.createBorrow(userId, bookId);
            return ResponseEntity.ok(borrow);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================= UPDATE BORROW (ADMIN) =================

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a borrow record", description = "Accessible by ADMIN only")
    public ResponseEntity<?> updateBorrow(@PathVariable Long id, @RequestBody Borrow borrow) {
        try {
            return ResponseEntity.ok(borrowService.updateBorrow(id, borrow));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ================= RETURN BOOK (USER, ADMIN) =================

    @PutMapping("/{id}/return")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(
        summary = "Return a borrowed book",
        description = "Marks the borrow as returned and increments available copy count."
    )
    public ResponseEntity<?> returnBook(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(borrowService.returnBook(id));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ================= DELETE BORROW (ADMIN) =================

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a borrow record", description = "Accessible by ADMIN only. Restores copy count if not yet returned.")
    public ResponseEntity<String> deleteBorrow(@PathVariable Long id) {
        try {
            borrowService.deleteBorrow(id);
            return ResponseEntity.ok("Borrow record deleted successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    // ================= GET BORROWS BY USER (ADMIN, USER) =================

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @Operation(summary = "Get all borrows for a specific user", description = "Accessible by ADMIN and USER roles")
    public List<Borrow> getBorrowsByUser(@PathVariable Long userId) {
        return borrowService.getBorrowsByUser(userId);
    }
}

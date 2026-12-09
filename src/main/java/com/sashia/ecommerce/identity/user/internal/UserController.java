package com.sashia.ecommerce.identity.user.internal;

import com.sashia.ecommerce.identity.user.UserService;
import com.sashia.ecommerce.identity.user.dto.UserDTO;
import com.sashia.shared.util.SecurityUtils;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/users")
class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<UserDTO> me() {
        return ResponseEntity.of(userService.readProfile(SecurityUtils.getCurrentUserId()));
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    ResponseEntity<Void> updateMe(@RequestBody @Valid UserDTO user) {
        userService.update(SecurityUtils.getCurrentUserId(), user);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('READ_USER')")
    ResponseEntity<UserDTO> read(@PathVariable Long id) {
        return ResponseEntity.of(userService.read(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('UPDATE_USER')")
    ResponseEntity<Void> update(@PathVariable Long id, @RequestBody @Valid UserDTO user) {
        userService.update(id, user);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('DELETE_USER')")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

}

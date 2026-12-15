package org.example.notesbackend;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth")
class AdminController {

    private final AdminCredentials credentials;

    AdminController(AdminCredentials credentials) {
        this.credentials = credentials;
    }

    @GetMapping("/login")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void login() {}

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void changePassword(@RequestBody PasswordChange input) throws IOException {
        if (input.newPassword() == null || input.newPassword().isBlank() || input.newPassword().length() > 128) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a password of 1 to 128 characters");
        }
        if (!credentials.change(input.currentPassword(), input.newPassword())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Current password is incorrect");
        }
    }

    record PasswordChange(String currentPassword, String newPassword) {}
}

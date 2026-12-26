package com.example.uberprojectauthservice.services;

import com.example.uberprojectauthservice.dto.PassengerSignupRequestDto;
import com.example.uberprojectauthservice.exceptions.EmailAlreadyUsedException;
import com.example.uberprojectauthservice.repositories.PassengerRepository;
import org.example.uberprojectentityservice.models.Passenger;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    private static final String EMAIL = "asha@example.com";

    private final PassengerRepository passengerRepository = mock(PassengerRepository.class);
    private final AuthService authService = new AuthService(passengerRepository, new BCryptPasswordEncoder());

    private final PassengerSignupRequestDto request = PassengerSignupRequestDto.builder()
            .email(EMAIL).password("test123").name("Asha").phoneNumber("9999999999").build();

    @Test
    void savesPassengerWhenEmailIsNew() {
        when(passengerRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(passengerRepository.save(any(Passenger.class))).thenAnswer(call -> {
            Passenger passenger = call.getArgument(0);
            passenger.setId(1L);
            return passenger;
        });

        assertEquals(EMAIL, authService.signupPassenger(request).getEmail());
    }

    @Test
    void rejectsEmailThatIsAlreadyUsed() {
        when(passengerRepository.existsByEmail(EMAIL)).thenReturn(true);

        assertThrows(EmailAlreadyUsedException.class, () -> authService.signupPassenger(request));
        verify(passengerRepository, never()).save(any(Passenger.class));
    }

    @Test
    void rejectsSecondSignupWhenTwoArriveTogether() {
        // The email is free at the first check, but the other request saves it before us
        when(passengerRepository.existsByEmail(EMAIL)).thenReturn(false, true);
        when(passengerRepository.save(any(Passenger.class))).thenThrow(new DataIntegrityViolationException("duplicate"));

        assertThrows(EmailAlreadyUsedException.class, () -> authService.signupPassenger(request));
    }

    @Test
    void keepsOtherDatabaseErrors() {
        when(passengerRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(passengerRepository.save(any(Passenger.class))).thenThrow(new DataIntegrityViolationException("name is null"));

        assertThrows(DataIntegrityViolationException.class, () -> authService.signupPassenger(request));
    }
}

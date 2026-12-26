package com.example.uberprojectauthservice.services;

import com.example.uberprojectauthservice.dto.PassengerDto;
import com.example.uberprojectauthservice.dto.PassengerSignupRequestDto;

import com.example.uberprojectauthservice.exceptions.EmailAlreadyUsedException;
import com.example.uberprojectauthservice.repositories.PassengerRepository;
import org.example.uberprojectentityservice.models.Passenger;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final PassengerRepository passengerRepository;

    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    public AuthService(PassengerRepository passengerRepository, BCryptPasswordEncoder bCryptPasswordEncoder) {
        this.passengerRepository = passengerRepository;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
    }

    public PassengerDto signupPassenger(PassengerSignupRequestDto passengerSignupRequestDto) {
        String email = passengerSignupRequestDto.getEmail();
        if (passengerRepository.existsByEmail(email)) {
            throw new EmailAlreadyUsedException();
        }

        Passenger passenger = Passenger.builder()
                .email(email)
                .name(passengerSignupRequestDto.getName())
                .password(bCryptPasswordEncoder.encode(passengerSignupRequestDto.getPassword())) // TODO: Encrypt the password
                .phoneNumber(passengerSignupRequestDto.getPhoneNumber())
                .build();

        try {
            return PassengerDto.from(passengerRepository.save(passenger));
        } catch (DataIntegrityViolationException e) {
            // Two sign-ups can pass the check above at the same time.
            // The unique constraint on email then lets only one of them save.
            if (passengerRepository.existsByEmail(email)) {
                throw new EmailAlreadyUsedException();
            }
            throw e;
        }
    }
}

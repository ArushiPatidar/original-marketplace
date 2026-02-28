package com.marketplace.controllers;

import com.marketplace.entity.Authentication;
import com.marketplace.repository.AuthenticationRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.Optional;


@RestController
public class VerifyOtp {

    @Autowired
    private AuthenticationRepo authenticationRepo;


    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam String email,
                            @RequestParam String otp) {


        Optional<Authentication> auth_rec = authenticationRepo.findByEmail(email);

        if (auth_rec.isPresent()) {
            Authentication auth = auth_rec.get();
                Optional<Boolean> otpDeleteFlag = Optional.ofNullable(auth.getOtpDelete());
                if (otpDeleteFlag.orElse(false)) {
                    return "OTP has already been used or expired";
                } else if (auth.getLatestOtpCreatedAt() == null || auth.getLatestOtpCreatedAt().getTime() + 10 * 60 * 1000 < System.currentTimeMillis()) {
                    auth.setOtpDelete();
                    authenticationRepo.save(auth);
                    return "OTP has expired";

                }else if(auth.getOtpVerificationCount() != null && auth.getOtpVerificationCount() >= 5){
                    auth.setBlockedAt();
                    authenticationRepo.save(auth);
                    return "Too many failed attempts. Your account has been blocked for 15 minutes.";

                } else if (auth.getBlockedAt() != null && auth.getBlockedAt().getTime() + 60 * 60 * 1000 > System.currentTimeMillis()) {
                    return "Your account is currently blocked. Please try again later.";

                } else{

                    if (auth.getOtp().equals(otp)){
                        Integer count = auth.getOtpVerificationCount();
                        auth.setOtpVerificationCount(count == null ? 1 : count + 1);
                        auth.setOtpDelete();
                        authenticationRepo.save(auth);
                    return "OTP verified successfully";}
                     else {
                        return "Invalid OTP";
                    }
                }


        } else {
            return "No OTP found for the provided email";
        }


    }
}

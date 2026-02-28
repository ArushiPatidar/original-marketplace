package com.marketplace.entity;

import jakarta.persistence.*;

import java.sql.Timestamp;

@Entity
@Table(name = "authentication")
public class Authentication {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "s_no")
    private Integer sNo;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "otp", nullable = false)
    private String otp;

    @Column(name = "latest_OTP_created_at", nullable = false)
    private Timestamp latestOtpCreatedAt;



    @Column(name = "otp_delete")
    private Boolean otpDelete;

    @Column(name = "blocked_at")
    private Timestamp blockedAt;

    @Column(name = "otp_generated_count")
    private Integer otpGeneratedCount;

    @Column(name = "otp_verification_count")
    private Integer otpVerificationCount;

    // Constructors
    public Authentication() {
    }
    public Authentication(String email){
        this.email = email;
    }

    public Authentication(Integer sNo, String email, String otp, Timestamp latestOtpCreatedAt, Timestamp lastOtpCreatedAt, Boolean otpDelete, Timestamp blockedAt, Integer otpGeneratedCount, Integer otpVerificationCount) {
        this.sNo = sNo;
        this.email = email;
        this.otp = otp;
        this.latestOtpCreatedAt = latestOtpCreatedAt;

        this.otpDelete = otpDelete;
        this.blockedAt = blockedAt;
        this.otpGeneratedCount = otpGeneratedCount;
        this.otpVerificationCount = otpVerificationCount;
    }

    // Getters and Setters
    public Integer getSNo() {
        return sNo;
    }

    public void setSNo(Integer sNo) {
        this.sNo = sNo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getOtp() {
        return otp;
    }

    public void setOtp(String otp) {
        this.otp = otp;
    }

    public Timestamp getLatestOtpCreatedAt() {
        return latestOtpCreatedAt;
    }

    public void setLatestOtpCreatedAt(Timestamp latestOtpCreatedAt) {
        this.latestOtpCreatedAt = latestOtpCreatedAt;
    }

    public void setLatestOtpCreatedAtNow() {
        this.latestOtpCreatedAt = new Timestamp(System.currentTimeMillis());
    }






    public Boolean getOtpDelete() {
        return otpDelete;
    }

    public void setOtpDelete() {
        this.otpDelete = Boolean.TRUE;
    }

    public void setOtpDeleteNull() {
        this.otpDelete = null;
    }

    public Timestamp getBlockedAt() {
        return blockedAt;
    }

    public void setBlockedAt() {
        this.blockedAt = new Timestamp(System.currentTimeMillis());;
    }

    public void setBlockedAtNull() {
        this.blockedAt = null;
    }



    public Integer getOtpGeneratedCount() {
        return otpGeneratedCount;
    }

    public void setOtpGeneratedCount(Integer otpGeneratedCount) {
        this.otpGeneratedCount = otpGeneratedCount;
    }

    public Integer getOtpVerificationCount() {
        return otpVerificationCount;
    }

    public void setOtpVerificationCount(Integer otpVerificationCount) {
        this.otpVerificationCount = otpVerificationCount;
    }

}

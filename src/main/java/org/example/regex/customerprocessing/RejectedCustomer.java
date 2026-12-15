package org.example.regex.customerprocessing;

public class RejectedCustomer extends Customer {
    private String rejectionReason;

    public RejectedCustomer(String fullName, String email, String phone, String rejectionReason) {
        super(fullName, email, phone);
        this.rejectionReason = rejectionReason;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
}

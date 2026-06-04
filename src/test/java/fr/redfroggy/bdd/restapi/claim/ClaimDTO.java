package fr.redfroggy.bdd.restapi.claim;

public final class ClaimDTO extends PartialClaimDTO {

    private String id;

    private String claimantName;

    private String policyNumber;

    private String claimType;

    private double amount;

    private String dateOfLoss;

    private String description;

    private double settlementAmount;

    private String rejectionReason;

    private PolicyDetailsDTO policyDetails;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getClaimantName() {
        return claimantName;
    }

    public void setClaimantName(String claimantName) {
        this.claimantName = claimantName;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public void setPolicyNumber(String policyNumber) {
        this.policyNumber = policyNumber;
    }

    public String getClaimType() {
        return claimType;
    }

    public void setClaimType(String claimType) {
        this.claimType = claimType;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDateOfLoss() {
        return dateOfLoss;
    }

    public void setDateOfLoss(String dateOfLoss) {
        this.dateOfLoss = dateOfLoss;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getSettlementAmount() {
        return settlementAmount;
    }

    public void setSettlementAmount(double settlementAmount) {
        this.settlementAmount = settlementAmount;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

    public PolicyDetailsDTO getPolicyDetails() {
        return policyDetails;
    }

    public void setPolicyDetails(PolicyDetailsDTO policyDetails) {
        this.policyDetails = policyDetails;
    }
}

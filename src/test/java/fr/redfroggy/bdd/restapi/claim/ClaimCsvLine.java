package fr.redfroggy.bdd.restapi.claim;

import com.opencsv.bean.CsvBindByName;

public class ClaimCsvLine {

    @CsvBindByName(column = "id")
    private String id;

    @CsvBindByName(column = "Claimant name")
    private String claimantName;

    @CsvBindByName(column = "Policy number")
    private String policyNumber;

    @CsvBindByName(column = "Claim type")
    private String claimType;

    @CsvBindByName(column = "Amount")
    private double amount;

    @CsvBindByName(column = "Date of loss")
    private String dateOfLoss;

    @CsvBindByName(column = "Status")
    private String status;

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

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

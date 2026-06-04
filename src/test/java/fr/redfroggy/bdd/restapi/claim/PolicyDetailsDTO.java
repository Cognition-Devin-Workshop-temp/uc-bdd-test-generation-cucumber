package fr.redfroggy.bdd.restapi.claim;

import java.util.List;

public class PolicyDetailsDTO {

    private String policyNumber;

    private String holderName;

    private boolean active;

    private List<String> coverageTypes;

    private double maxCoverage;

    public String getPolicyNumber() {
        return policyNumber;
    }

    public void setPolicyNumber(String policyNumber) {
        this.policyNumber = policyNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<String> getCoverageTypes() {
        return coverageTypes;
    }

    public void setCoverageTypes(List<String> coverageTypes) {
        this.coverageTypes = coverageTypes;
    }

    public double getMaxCoverage() {
        return maxCoverage;
    }

    public void setMaxCoverage(double maxCoverage) {
        this.maxCoverage = maxCoverage;
    }
}

package com.freelance.model;

import com.freelance.exception.InvalidInputException;

public class MilestoneProject extends Project {
    private static final long serialVersionUID = 1L;

    private int totalMilestones;
    private int completedMilestones;
    private double ratePerMilestone;

    public MilestoneProject(String projectId, String title, String clientId, String status,
                            int totalMilestones, int completedMilestones, double ratePerMilestone) throws InvalidInputException {
        super(projectId, title, clientId, status);
        setTotalMilestones(totalMilestones);
        setCompletedMilestones(completedMilestones);
        setRatePerMilestone(ratePerMilestone);
    }

    public int getTotalMilestones() {
        return totalMilestones;
    }

    public void setTotalMilestones(int totalMilestones) throws InvalidInputException {
        if (totalMilestones <= 0) {
            throw new InvalidInputException("Total milestones must be at least 1.");
        }
        this.totalMilestones = totalMilestones;
    }

    public int getCompletedMilestones() {
        return completedMilestones;
    }

    public void setCompletedMilestones(int completedMilestones) throws InvalidInputException {
        if (completedMilestones < 0 || completedMilestones > totalMilestones) {
            throw new InvalidInputException("Completed milestones must be between 0 and " + totalMilestones + ".");
        }
        this.completedMilestones = completedMilestones;
    }

    public double getRatePerMilestone() {
        return ratePerMilestone;
    }

    public void setRatePerMilestone(double ratePerMilestone) throws InvalidInputException {
        if (ratePerMilestone <= 0) {
            throw new InvalidInputException("Rate per milestone must be greater than 0.");
        }
        this.ratePerMilestone = ratePerMilestone;
    }

    @Override
    public String getProjectType() {
        return "Milestone";
    }

    @Override
    public double calculateInvoiceAmount() {
        return completedMilestones * ratePerMilestone;
    }

    @Override
    public String getBillingDetails() {
        return String.format("%d/%d milestones @ $%.2f each", completedMilestones, totalMilestones, ratePerMilestone);
    }
}

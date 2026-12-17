package com.lostfound.model;

/**
 * MatchResult represents a potential pairing between a LostItem and a FoundItem.
 * Encapsulates the match score, confidence level, and match reasoning.
 * Implements Comparable to enable sorting matches by confidence score.
 */
public class MatchResult implements Comparable<MatchResult> {
    private LostItem lostItem;
    private FoundItem foundItem;
    private int matchScore; // 0 - 100%
    private String matchReason;
    private String confidenceLevel; // High, Medium, Low

    public MatchResult(LostItem lostItem, FoundItem foundItem, int matchScore, String matchReason) {
        this.lostItem = lostItem;
        this.foundItem = foundItem;
        this.matchScore = Math.max(0, Math.min(100, matchScore));
        this.matchReason = matchReason;

        if (this.matchScore >= 80) {
            this.confidenceLevel = "High Match";
        } else if (this.matchScore >= 60) {
            this.confidenceLevel = "Medium Match";
        } else {
            this.confidenceLevel = "Potential Match";
        }
    }

    public LostItem getLostItem() {
        return lostItem;
    }

    public void setLostItem(LostItem lostItem) {
        this.lostItem = lostItem;
    }

    public FoundItem getFoundItem() {
        return foundItem;
    }

    public void setFoundItem(FoundItem foundItem) {
        this.foundItem = foundItem;
    }

    public int getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(int matchScore) {
        this.matchScore = Math.max(0, Math.min(100, matchScore));
    }

    public String getMatchReason() {
        return matchReason;
    }

    public void setMatchReason(String matchReason) {
        this.matchReason = matchReason;
    }

    public String getConfidenceLevel() {
        return confidenceLevel;
    }

    @Override
    public int compareTo(MatchResult other) {
        // Sort in descending order of matchScore
        return Integer.compare(other.matchScore, this.matchScore);
    }

    @Override
    public String toString() {
        return String.format("[%d%% - %s] Lost: %s <--> Found: %s", 
                matchScore, confidenceLevel, lostItem.getItemName(), foundItem.getItemName());
    }
}


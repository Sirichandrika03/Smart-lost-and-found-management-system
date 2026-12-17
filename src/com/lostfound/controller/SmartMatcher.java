package com.lostfound.controller;

import com.lostfound.model.FoundItem;
import com.lostfound.model.LostItem;
import com.lostfound.model.MatchResult;
import java.util.List;

/**
 * SmartMatcher Interface.
 * 
 * Demonstrates Abstraction: Declares the contract for smart algorithmic matching
 * between lost and found items.
 */
public interface SmartMatcher {
    /**
     * Scans all active lost and found items and returns identified matches.
     */
    List<MatchResult> findMatches();

    /**
     * Overloaded method to find matches with a specified minimum similarity score.
     */
    List<MatchResult> findMatches(int minScoreThreshold);

    /**
     * Calculates the similarity percentage (0 - 100) between a lost and found item.
     */
    int calculateMatchScore(LostItem lost, FoundItem found);

    /**
     * Generates a descriptive explanation of why two items matched.
     */
    String generateMatchReason(LostItem lost, FoundItem found, int score);
}


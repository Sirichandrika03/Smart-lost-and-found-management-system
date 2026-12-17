package com.lostfound.controller;

import com.lostfound.model.FoundItem;
import com.lostfound.model.LostItem;
import com.lostfound.model.MatchResult;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * SmartMatchController implements intelligent automated matching between
 * reported Lost Items and reported Found Items.
 * 
 * Demonstrates:
 * 1. Abstraction - Implements the SmartMatcher interface.
 * 2. Polymorphism - Overloaded findMatches() methods.
 * 3. Encapsulation - Returns self-contained MatchResult objects.
 */
public class SmartMatchController implements SmartMatcher {

    private final ItemOperations itemOperations;

    public SmartMatchController() {
        this.itemOperations = new ItemController();
    }

    public SmartMatchController(ItemOperations itemOperations) {
        this.itemOperations = itemOperations;
    }

    @Override
    public List<MatchResult> findMatches() {
        return findMatches(40); // Default minimum confidence threshold is 40%
    }

    @Override
    public List<MatchResult> findMatches(int minScoreThreshold) {
        List<MatchResult> results = new ArrayList<>();
        List<LostItem> lostItems = itemOperations.getAllLostItems();
        List<FoundItem> foundItems = itemOperations.getAllFoundItems();

        for (LostItem lost : lostItems) {
            // Skip closed items
            if ("Returned".equalsIgnoreCase(lost.getStatus()) || "Cancelled".equalsIgnoreCase(lost.getStatus())) {
                continue;
            }

            for (FoundItem found : foundItems) {
                // Skip closed items
                if ("Returned".equalsIgnoreCase(found.getStatus()) || "Disposed".equalsIgnoreCase(found.getStatus())) {
                    continue;
                }

                int score = calculateMatchScore(lost, found);
                if (score >= minScoreThreshold) {
                    String reason = generateMatchReason(lost, found, score);
                    results.add(new MatchResult(lost, found, score, reason));
                }
            }
        }

        // Sort from highest match score to lowest
        Collections.sort(results);
        return results;
    }

    @Override
    public int calculateMatchScore(LostItem lost, FoundItem found) {
        if (lost == null || found == null) return 0;

        int score = 0;

        // 1. Category Match (Weight: 35%)
        boolean categoryMatches = false;
        if (lost.getCategory() != null && found.getCategory() != null) {
            if (lost.getCategory().trim().equalsIgnoreCase(found.getCategory().trim())) {
                score += 35;
                categoryMatches = true;
            }
        }

        // 2. Name & Title Similarity (Weight: 35%)
        int nameScore = computeTextSimilarity(lost.getItemName(), found.getItemName());
        score += (int) (nameScore * 0.35);

        // 3. Location Proximity (Weight: 20%)
        int locScore = computeTextSimilarity(lost.getLocation(), found.getLocation());
        score += (int) (locScore * 0.20);

        // 4. Date Proximity (Weight: 10%)
        if (lost.getItemDate() != null && found.getItemDate() != null) {
            long diffMillis = found.getItemDate().getTime() - lost.getItemDate().getTime();
            long diffDays = diffMillis / (1000 * 60 * 60 * 24);

            // Item found on the same day or within 14 days after being lost
            if (diffDays >= 0 && diffDays <= 14) {
                score += 10;
            } else if (diffDays >= -1 && diffDays < 0) {
                // Small reporting timezone / recollection margin
                score += 5;
            }
        }

        // Penalty if categories are completely different
        if (!categoryMatches && score > 45) {
            score -= 20;
        }

        return Math.max(0, Math.min(100, score));
    }

    @Override
    public String generateMatchReason(LostItem lost, FoundItem found, int score) {
        StringBuilder sb = new StringBuilder();
        if (lost.getCategory() != null && lost.getCategory().equalsIgnoreCase(found.getCategory())) {
            sb.append("Identical category (").append(lost.getCategory()).append("); ");
        }

        Set<String> commonWords = getCommonWords(lost.getItemName(), found.getItemName());
        if (!commonWords.isEmpty()) {
            sb.append("Keywords matched: ").append(String.join(", ", commonWords)).append("; ");
        }

        if (computeTextSimilarity(lost.getLocation(), found.getLocation()) > 50) {
            sb.append("Same or nearby location: ").append(found.getLocation()).append("; ");
        }

        if (sb.length() == 0) {
            sb.append("Potential profile overlap");
        }
        return sb.toString();
    }

    /**
     * Computes similarity between two text strings using token overlap Jaccard index
     * combined with substring containment. Returns 0 - 100.
     */
    private int computeTextSimilarity(String s1, String s2) {
        if (s1 == null || s2 == null) return 0;
        String t1 = s1.trim().toLowerCase();
        String t2 = s2.trim().toLowerCase();

        if (t1.isEmpty() || t2.isEmpty()) return 0;
        if (t1.equals(t2)) return 100;
        if (t1.contains(t2) || t2.contains(t1)) return 85;

        String[] words1 = t1.split("[\\s,;:.\\-_()]+");
        String[] words2 = t2.split("[\\s,;:.\\-_()]+");

        Set<String> set1 = new HashSet<>();
        for (String w : words1) {
            if (w.length() > 2) set1.add(w);
        }

        Set<String> set2 = new HashSet<>();
        for (String w : words2) {
            if (w.length() > 2) set2.add(w);
        }

        if (set1.isEmpty() || set2.isEmpty()) return 0;

        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);

        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);

        double jaccard = (double) intersection.size() / union.size();
        return (int) (jaccard * 100);
    }

    private Set<String> getCommonWords(String s1, String s2) {
        Set<String> set1 = new HashSet<>();
        Set<String> matches = new HashSet<>();
        if (s1 == null || s2 == null) return matches;

        for (String w : s1.toLowerCase().split("[\\s,;:.\\-_()]+")) {
            if (w.length() > 2) set1.add(w);
        }
        for (String w : s2.toLowerCase().split("[\\s,;:.\\-_()]+")) {
            if (w.length() > 2 && set1.contains(w)) {
                matches.add(w);
            }
        }
        return matches;
    }
}


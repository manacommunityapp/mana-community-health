package com.manacommunity.health.engine;

import java.util.*;

public class AiHealthTriageEngine {
    public static class TriageResult {
        public boolean isEmergency;
        public String recommendedSpecialty;
        public String guidanceText;
        public List<String> redFlags = new ArrayList<>();
        public List<String> questionsForDoctor = new ArrayList<>();
    }

    public TriageResult triageSymptom(String symptomQuery) {
        String q = symptomQuery == null ? "" : symptomQuery.toLowerCase();
        TriageResult res = new TriageResult();

        // Emergency detection (Chest pain, breathing difficulty, sudden stroke signs)
        if (q.contains("chest pain") || q.contains("heart attack") || q.contains("severe breathless") || q.contains("unconscious")) {
            res.isEmergency = true;
            res.recommendedSpecialty = "Emergency Medicine / Cardiology";
            res.guidanceText = "WARNING: These symptoms may indicate a medical emergency. Immediate emergency care or ambulance dispatch is recommended.";
            res.redFlags.add("Acute chest pain or severe respiratory distress");
            return res;
        }

        res.isEmergency = false;
        if (q.contains("cough") || q.contains("cold") || q.contains("fever") || q.contains("throat")) {
            res.recommendedSpecialty = "General Physician / Pulmonologist";
            res.guidanceText = "Symptoms suggest an upper respiratory or viral infection. A consultation with a General Physician is recommended.";
            res.questionsForDoctor.add("How long has the cough/fever persisted?");
            res.questionsForDoctor.add("Are there any associated chills, sputum, or wheezing?");
        } else if (q.contains("skin") || q.contains("rash") || q.contains("itching") || q.contains("acne")) {
            res.recommendedSpecialty = "Dermatologist";
            res.guidanceText = "Dermatological symptoms detected. Consult a verified Dermatologist for visual skin examination.";
        } else if (q.contains("child") || q.contains("infant") || q.contains("baby") || q.contains("pediatric")) {
            res.recommendedSpecialty = "Pediatrician";
            res.guidanceText = "Pediatric consultation recommended for child health and developmental assessments.";
        } else if (q.contains("joint") || q.contains("bone") || q.contains("knee") || q.contains("back pain")) {
            res.recommendedSpecialty = "Orthopedic Surgeon / Physiotherapist";
            res.guidanceText = "Musculoskeletal discomfort reported. Consult an Orthopedist or physiotherapist.";
        } else {
            res.recommendedSpecialty = "General Physician";
            res.guidanceText = "Consult a General Physician for comprehensive initial evaluation and necessary diagnostic testing.";
        }
        return res;
    }
}
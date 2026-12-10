package com.supptic.spamguard.model;

import com.google.gson.annotations.SerializedName;

public class ReponseAnalyse {
    private boolean spam;
    private String label;
    @SerializedName("probabilite_spam")
    private double probabiliteSpam;

    private long dureeMs;

    public boolean isSpam() { return spam; }
    public String getLabel() { return label; }
    public double getProbabiliteSpam() { return probabiliteSpam; }

    public long getDureeMs() { return dureeMs; }
    public void setDureeMs(long dureeMs) { this.dureeMs = dureeMs; }

    public int getConfiance() {
        double p = spam ? probabiliteSpam : 1 - probabiliteSpam;
        return (int) Math.round(p * 100);
    }
}

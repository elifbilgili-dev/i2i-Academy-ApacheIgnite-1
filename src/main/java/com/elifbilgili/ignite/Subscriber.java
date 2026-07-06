package com.elifbilgili.ignite;

public class Subscriber {
    private final int customerId;
    private final double dataUsage;
    private final int smsUsage;
    private final int callUsage;

    public Subscriber(int customerId, double dataUsage, int smsUsage, int callUsage) {
        this.customerId = customerId;
        this.dataUsage = dataUsage;
        this.smsUsage = smsUsage;
        this.callUsage = callUsage;
    }

    public int getCustomerId() {
        return customerId;
    }

    public double getDataUsage() {
        return dataUsage;
    }

    public int getSmsUsage() {
        return smsUsage;
    }

    public int getCallUsage() {
        return callUsage;
    }
}
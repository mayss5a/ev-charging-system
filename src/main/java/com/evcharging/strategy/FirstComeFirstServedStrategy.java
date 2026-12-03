package com.evcharging.strategy;

import com.evcharging.model.Reservation;
import java.util.Comparator;
import java.util.List;

public class FirstComeFirstServedStrategy implements ChargingStrategy {
    @Override
    public Reservation selectNext(List<Reservation> waitingReservations) {
        if (waitingReservations == null || waitingReservations.isEmpty()) return null;
        return waitingReservations.stream().min(Comparator.comparingLong(Reservation::getCreatedAt)).orElse(null);
    }

    @Override
    public String getStrategyName() { return "First-Come-First-Served"; }
}
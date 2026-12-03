package com.evcharging.strategy;

import com.evcharging.model.Reservation;
import java.util.List;

public interface ChargingStrategy {
    Reservation selectNext(List<Reservation> waitingReservations);
    String getStrategyName();
}
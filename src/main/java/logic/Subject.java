package logic;

import logic.enums.StateChange;

public interface Subject {
    void registerObserver(StateChange stateChange, Observer observer);
}

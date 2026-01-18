package logic;

import logic.enums.StateChange;

@Deprecated
public interface Subject {
    void registerObserver(StateChange stateChange, Observer observer);
}

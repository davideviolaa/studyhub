package it.studyhub.boundary.view;

/**
 * Interfaccia radice comune a tutte le viste di StudyHub (JavaFX e CLI),
 * parte del Design Pattern Abstract Factory View (DP2).
 */
public interface StudyHubView {

    void display();

    void close();

    void showError(String message);
}

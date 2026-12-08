Feature: AIS predmety (nácvik)
  Celý scenár v Cucumber. Vyhľadávanie cez Zápis predmetov je vynechané
  (pozri zakomentovaný príklad v AisSubjectsSteps / AisSubjectsSeleniumTest).

  Scenario: Prihlásenie, predmet, detail a odhlásenie
    Given the AIS application is open
    When the user logs in with configured credentials
    Then the displayed user name matches the configured display name
    When the user opens the subject list
    Then the subject list has at least 2 subjects
    When the user saves the name of the first subject
    And the user opens the detail of the first subject
    Then the detail subject name matches the saved name
    When the user closes the subject detail
    # Voliteľne: Zápis predmetov -> Vyhľadaj predmet -> prvých 6 znakov názvu
    And the user logs out
    Then the login form is visible

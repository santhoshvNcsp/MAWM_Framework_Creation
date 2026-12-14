Feature: Substitute Location for System Directed Putaway
  Scenario Outline: Substitute location for an ILPN
    Given user logged into P09 Facility
#    Given user navigates to WM Mobile
    When user completes the Substitute Location process with ILPN "<ILPN>", Location "<Location>" and ReasonCode "<ReasonCode>"
    Then user validates the ILPN Location

    Examples:
      | ILPN       | Location | ReasonCode |
      |LPN000105119960|190B2011|190 reason code|
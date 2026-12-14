Feature: Suggested Putaway

  Scenario Outline: Perform Suggested Putaway
    Given user logged into P09 Facility
#    Given user navigates to WM Mobile
    When user performs Suggested Putaway for item "<Item>" with reason code "<ReasonCode>" and destination location "<DestinationLocation>"
#    Then user navigates to "ILPNs" ui
#    Then user verifies all created ILPNs and their locations in the UI

    Examples:
      | Item   | ReasonCode | DestinationLocation |
      |190_Coffee_maker_2Kg |190 reason code    |190B2011              |
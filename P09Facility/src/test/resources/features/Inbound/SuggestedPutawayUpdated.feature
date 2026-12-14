Feature: Suggested Putaway

  Scenario Outline: Perform Suggested Putaway

    Given user logged into P09 Facility

    When user performs Suggested Putaway for item "<Item>" with reason code "<ReasonCode>" and destination location "<DestinationLocation>" using whole batch "<ProcessWholeBatch>" and count "<HowManyIlpnsToProcess>"

    Then user verifies all Suggested Putaway ILPNs and their locations in the UI

    Examples:

      | Item                 | ReasonCode      | DestinationLocation | ProcessWholeBatch | HowManyIlpnsToProcess |
      | 190_Coffee_maker_2Kg | 190 reason code | 190B2011             | false             | 5                     |
      | 190_Coffee_maker_2Kg | 190 reason code | 190B2011             | true              | 0                     |
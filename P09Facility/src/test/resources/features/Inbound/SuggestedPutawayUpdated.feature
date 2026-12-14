Feature: Suggested Putaway
  Scenario Outline: Perform Suggested Putaway
    Given user logged into P09 Facility
    When user executes ILPN Search API for item "<Item>" using whole batch "<ProcessWholeBatch>" and count "<HowManyIlpnsToProcess>"
    Then user reads totalCount from the Suggested Putaway search response
    And user fetches the first Suggested Putaway ILPN batch
    And user processes the current Suggested Putaway ILPN batch with reason code "<ReasonCode>" and destination location "<DestinationLocation>"
    When user executes the Suggested Putaway ILPN Search API again
    And user fetches the next eligible Suggested Putaway ILPN batch
    And user repeats Suggested Putaway batch processing until the processing condition is met
    Then user verifies all Suggested Putaway ILPNs and their locations in the UI
    Examples:
      | Item                 | ReasonCode      | DestinationLocation | ProcessWholeBatch | HowManyIlpnsToProcess |
      | 190_Coffee_maker_2Kg | 190 reason code | 190B2011            | false             | 5                     |
      | 190_Coffee_maker_2Kg | 190 reason code | 190B2011            | true              | 0                     |
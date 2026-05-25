Feature: EaseMyTrip End-to-End Workflows
   @regression
  Scenario: Verify outstation cab booking and log pricing metrics
    Given the user is on the EaseMyTrip homepage
    When the user books an outstation cab from "Delhi" to "Manali" for "May 2026" on day "28"
    And filters by "suv" type and extracts the lowest price to Excel
   @sanity
  Scenario: Validate gift card submissions and error handling state
    Given the user is on the EaseMyTrip homepage
    When the user navigates to Gift Cards and updates submission forms
    Then captures validation screenshot on failure
   @regression
  Scenario: Extract hotel guest metrics based on timeline settings
    Given the user is on the EaseMyTrip homepage
    When the user switches to Hotels, searches for "Manali" for May "29" to "30"
    Then extracts the default adult guest count configuration to Excel
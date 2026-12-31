Feature: Healthcare microservice API verification

  Background:
    * url baseUrl

  Scenario: Unauthenticated health calls fail and verified doctors + privacy endpoints enforce auth
    * configure headers = null
    Given path '/api/health/doctors/verified'
    When method GET
    Then match [401, 403] contains responseStatus

    Given path '/api/health/doctors/verified'
    And header Authorization = 'Bearer ' + residentToken
    When method GET
    Then status 200

    Given path '/api/health/appointments/patient', residentId
    And header Authorization = 'Bearer ' + residentToken
    When method GET
    Then match [200, 403] contains responseStatus

@user-edge-cases
Feature: Users API edge case tests

  Background:
    Given http baseUri is /api/
    And I set http headers to:
      | Accept        | application/json  |
      | Content-Type  | application/json  |

  Scenario Outline: Create user with missing required fields
    When I set http body to <body>
    And I POST /users
    Then http response code should be 400

    Examples:
      | body                                                          |
      | {"firstName":"John","lastName":"Doe","age":"30"}              |
      | {"id":"99","lastName":"Doe","age":"30"}                       |
      | {"id":"99","firstName":"John","age":"30"}                     |

  Scenario: Create user with duplicate ID
    When I set http body to {"id":"dup1","firstName":"Alice","lastName":"Smith","age":"25"}
    And I POST /users
    Then http response code should be 201
    When I set http body to {"id":"dup1","firstName":"Bob","lastName":"Jones","age":"30"}
    And I POST /users
    Then http response code should be 409

  Scenario Outline: Create user with invalid email
    When I set http body to {"id":"<id>","firstName":"Test","lastName":"User","age":"25","email":"<email>"}
    And I POST /users
    Then http response code should be 400

    Examples:
      | id   | email              |
      | e1   | not-an-email       |
      | e2   | @missing-local     |
      | e3   | missing@           |

  Scenario Outline: Create user with too-long name
    When I set http body to {"id":"<id>","firstName":"<firstName>","lastName":"<lastName>","age":"25"}
    And I POST /users
    Then http response code should be 400

    Examples:
      | id  | firstName                                                                                                       | lastName                                                                                                        |
      | ln1 | ValidFirst                                                                                                      | AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA |
      | fn1 | AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA | ValidLast                                                                                                       |

  @pagination-setup
  Scenario: Pagination - setup users then paginate
    When I set http body to {"id":"p1","firstName":"Page","lastName":"One","age":"20"}
    And I POST /users
    Then http response code should be 201
    When I set http body to {"id":"p2","firstName":"Page","lastName":"Two","age":"21"}
    And I POST /users
    Then http response code should be 201
    When I set http body to {"id":"p3","firstName":"Page","lastName":"Three","age":"22"}
    And I POST /users
    Then http response code should be 201
    And I set http query parameter page to 0
    And I set http query parameter size to 2
    When I GET /users
    Then http response code should be 200
    And http response body is typed as array using path $ with length 2
    And I set http query parameter page to 1
    And I set http query parameter size to 2
    When I GET /users
    Then http response code should be 200
    And http response body is typed as array using path $ with length 1

  Scenario: Sorting users by firstName ascending
    And I set http query parameter sort to firstName
    And I set http query parameter direction to asc
    When I GET /users
    Then http response code should be 200
    And http response body path $.[0].firstName should be Page

  @user-edge-cases-cleanup
  Scenario: Sorting users by age descending
    And I set http query parameter sort to age
    And I set http query parameter direction to desc
    When I GET /users
    Then http response code should be 200
    And http response body path $.[0].age should be 22

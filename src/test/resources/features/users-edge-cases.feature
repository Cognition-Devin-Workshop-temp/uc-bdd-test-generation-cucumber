Feature: Users API edge cases

  Background:
    Given http baseUri is /api/
    And I set http headers to:
      | Accept        | application/json  |
      | Content-Type  | application/json  |

  Scenario Outline: Creating a user with missing required fields should return 400
    When I set http body to <body>
    And I POST /users
    Then http response code should be 400

    Examples:
      | body                                                          |
      | {"firstName":"Tony","lastName":"Stark","age":"40"}            |
      | {"id":"99","lastName":"Stark","age":"40"}                     |
      | {"id":"99","firstName":"Tony","age":"40"}                     |

  Scenario: Creating a user with duplicate ID should return 409
    When I set http body to {"id":"dup1","firstName":"First","lastName":"User","age":"30"}
    And I POST /users
    Then http response code should be 201
    When I set http body to {"id":"dup1","firstName":"Second","lastName":"User","age":"25"}
    And I POST /users
    Then http response code should be 409

  Scenario Outline: Input validation - invalid email and too-long names
    When I set http body to <body>
    And I POST /users
    Then http response code should be 400

    Examples:
      | body                                                                                          |
      | {"id":"v1","firstName":"Tony","lastName":"Stark","age":"40","email":"not-an-email"}            |
      | {"id":"v2","firstName":"AAAAAAAAAABBBBBBBBBBCCCCCCCCCCDDDDDDDDDDEEEEEEEEEEFFFFFFFFF0GGGGGGGGGGHHHHHHHHHHIIIIIIIIIIJJJJJJJJJJK","lastName":"Stark","age":"40"} |
      | {"id":"v3","firstName":"Tony","lastName":"AAAAAAAAAABBBBBBBBBBCCCCCCCCCCDDDDDDDDDDEEEEEEEEEEFFFFFFFFF0GGGGGGGGGGHHHHHHHHHHIIIIIIIIIIJJJJJJJJJJK","age":"40"} |

  Scenario: Pagination - get users with page and size
    When I set http body to {"id":"p1","firstName":"Alice","lastName":"Anderson","age":"30"}
    And I POST /users
    Then http response code should be 201
    When I set http body to {"id":"p2","firstName":"Bob","lastName":"Brown","age":"25"}
    And I POST /users
    Then http response code should be 201
    When I set http body to {"id":"p3","firstName":"Charlie","lastName":"Clark","age":"35"}
    And I POST /users
    Then http response code should be 201
    And I set http query parameter page to 0
    And I set http query parameter size to 2
    When I GET /users
    Then http response code should be 200
    And http response body is typed as array using path $ with length 2

  Scenario: Sorting - get users sorted by firstName
    And I set http query parameter sort to firstName
    When I GET /users
    Then http response code should be 200
    And http response body should be valid json

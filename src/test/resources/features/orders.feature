Feature: Orders API tests

  Background:
    Given http baseUri is /api/
    And I set http headers to:
      | Accept        | application/json  |
      | Content-Type  | application/json  |

  Scenario Outline: Create orders with valid data
    When I set http body to {"id":"<id>","userId":"<userId>","product":"<product>","quantity":<quantity>,"price":<price>}
    And I POST /orders
    Then http response code should be 201
    And http response body path $.id should be <id>
    And http response body path $.product should be <product>
    And http response body path $.status should be PENDING

    Examples:
      | id  | userId | product       | quantity | price  |
      | o1  | u1     | Laptop        | 1        | 999.99 |
      | o2  | u1     | Mouse         | 2        | 29.99  |
      | o3  | u2     | Keyboard      | 1        | 79.99  |

  Scenario: Get order by ID
    When I GET /orders/o1
    Then http response code should be 200
    And http response body path $.id should be o1
    And http response body path $.product should be Laptop

  Scenario: Get non-existent order returns 404
    When I GET /orders/nonexistent
    Then http response code should be 404

  Scenario: Create order with duplicate ID returns 409
    When I set http body to {"id":"o1","userId":"u1","product":"Duplicate","quantity":1,"price":10.00}
    And I POST /orders
    Then http response code should be 409

  Scenario Outline: Create order with invalid data returns 400
    When I set http body to <body>
    And I POST /orders
    Then http response code should be 400

    Examples:
      | body                                                                         |
      | {"id":"bad1","userId":"","product":"Laptop","quantity":1,"price":999.99}      |
      | {"id":"bad2","userId":"u1","product":"Laptop","quantity":0,"price":999.99}    |
      | {"id":"bad3","userId":"u1","product":"Laptop","quantity":1,"price":0}         |
      | {"id":"bad4","userId":"u1","product":"","quantity":1,"price":999.99}          |

  Scenario: Update an order
    When I set http body to {"id":"o1","userId":"u1","product":"Gaming Laptop","quantity":1,"price":1499.99,"status":"CONFIRMED"}
    And I PUT /orders/o1
    Then http response code should be 200
    And http response body path $.product should be Gaming Laptop
    And http response body path $.status should be CONFIRMED

  Scenario: Update non-existent order returns 404
    When I set http body to {"id":"xxx","userId":"u1","product":"Nothing","quantity":1,"price":10.00,"status":"PENDING"}
    And I PUT /orders/xxx
    Then http response code should be 404

  Scenario: Delete an order
    When I DELETE /orders/o3
    Then http response code should be 200
    When I GET /orders/o3
    Then http response code should be 404

  Scenario: Delete non-existent order returns 404
    When I DELETE /orders/nonexistent
    Then http response code should be 404

  Scenario: Filter orders by userId
    And I set http query parameter userId to u1
    When I GET /orders
    Then http response code should be 200
    And http response body should be valid json

  Scenario Outline: Pagination of orders
    And I set http query parameter page to <page>
    And I set http query parameter size to <size>
    When I GET /orders
    Then http response code should be 200
    And http response body should be valid json

    Examples:
      | page | size |
      | 0    | 1    |
      | 0    | 10   |
      | 1    | 1    |

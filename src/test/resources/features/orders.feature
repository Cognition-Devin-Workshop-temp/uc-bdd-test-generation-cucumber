@orders
Feature: Orders API tests

  Background:
    Given http baseUri is /api/
    And I set http headers to:
      | Accept        | application/json  |
      | Content-Type  | application/json  |

  Scenario Outline: Create valid orders
    When I set http body to {"id":"<id>","userId":"<userId>","product":"<product>","quantity":<quantity>,"price":<price>,"status":"PENDING"}
    And I POST /orders
    Then http response code should be 201
    And http response body path $.id should be <id>
    And http response body path $.product should be <product>
    And http response body path $.status should be PENDING

    Examples:
      | id  | userId | product       | quantity | price  |
      | o1  | u1     | Laptop        | 1        | 999.99 |
      | o2  | u1     | Mouse         | 2        | 25.50  |
      | o3  | u2     | Keyboard      | 1        | 75.00  |

  Scenario: Create order with duplicate ID
    When I set http body to {"id":"o1","userId":"u1","product":"Duplicate","quantity":1,"price":10.00,"status":"PENDING"}
    And I POST /orders
    Then http response code should be 409

  Scenario Outline: Create order with missing required fields
    When I set http body to <body>
    And I POST /orders
    Then http response code should be 400

    Examples:
      | body                                                                     |
      | {"userId":"u1","product":"NoId","quantity":1,"price":10.00}              |
      | {"id":"bad1","product":"NoUser","quantity":1,"price":10.00}              |
      | {"id":"bad2","userId":"u1","quantity":1,"price":10.00}                   |

  Scenario Outline: Create order with invalid values
    When I set http body to <body>
    And I POST /orders
    Then http response code should be 400

    Examples:
      | body                                                                                     |
      | {"id":"iv1","userId":"u1","product":"Test","quantity":0,"price":10.00}                   |
      | {"id":"iv2","userId":"u1","product":"Test","quantity":1,"price":0.00}                    |

  Scenario: Get order by ID
    When I GET /orders/o1
    Then http response code should be 200
    And http response body path $.id should be o1
    And http response body path $.product should be Laptop

  Scenario: Get non-existent order
    When I GET /orders/nonexistent
    Then http response code should be 404

  Scenario: Get all orders
    When I GET /orders
    Then http response code should be 200
    And http response body is typed as array using path $ with length 3

  Scenario: Filter orders by userId
    And I set http query parameter userId to u1
    When I GET /orders
    Then http response code should be 200
    And http response body is typed as array using path $ with length 2

  Scenario: Paginate orders
    And I set http query parameter page to 0
    And I set http query parameter size to 2
    When I GET /orders
    Then http response code should be 200
    And http response body is typed as array using path $ with length 2

  Scenario Outline: Update order status
    When I set http body to {"status":"<newStatus>"}
    And I PATCH /orders/<orderId>/status
    Then http response code should be 200
    And http response body path $.status should be <newStatus>

    Examples:
      | orderId | newStatus  |
      | o1      | CONFIRMED  |
      | o2      | SHIPPED    |
      | o3      | DELIVERED  |

  Scenario: Update status with invalid value
    When I set http body to {"status":"INVALID_STATUS"}
    And I PATCH /orders/o1/status
    Then http response code should be 400

  Scenario: Update non-existent order status
    When I set http body to {"status":"CONFIRMED"}
    And I PATCH /orders/nonexistent/status
    Then http response code should be 404

  Scenario: Update order
    When I set http body to {"id":"o1","userId":"u1","product":"Gaming Laptop","quantity":1,"price":1499.99,"status":"CONFIRMED"}
    And I PUT /orders/o1
    Then http response code should be 200
    And http response body path $.product should be Gaming Laptop

  Scenario: Update non-existent order
    When I set http body to {"id":"nope","userId":"u1","product":"Nothing","quantity":1,"price":1.00,"status":"PENDING"}
    And I PUT /orders/nope
    Then http response code should be 404

  Scenario Outline: Delete orders
    When I DELETE /orders/<orderId>
    Then http response code should be 200

    Examples:
      | orderId |
      | o1      |
      | o2      |
      | o3      |

  Scenario: Delete non-existent order
    When I DELETE /orders/nonexistent
    Then http response code should be 404

  @orders-cleanup
  Scenario: Verify all orders deleted
    When I GET /orders
    Then http response code should be 200
    And http response body is typed as array using path $ with length 0

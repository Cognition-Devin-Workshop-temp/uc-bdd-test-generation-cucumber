@order
Feature: Order management api tests

  Background:
    Given http baseUri is /api/
    And I set http headers to:
    | Accept        | application/json  |
    | Content-Type  | application/json  |

  Scenario: Create a new order
    When I set http body to {"id":"1","customerName":"John Doe","product":"Laptop","quantity":2,"status":"PENDING","totalPrice":2499.98}
    And I POST /orders
    Then http response code should be 201
    And http response body path $.id should be 1
    And http response body path $.customerName should be John Doe
    And http response body path $.product should be Laptop
    And http response body path $.quantity should be 2
    And http response body path $.status should be PENDING
    And http response body path $.totalPrice should be 2499.98

  Scenario: Create a second order
    When I set http body to {"id":"2","customerName":"Jane Smith","product":"Phone","quantity":1,"status":"PENDING","totalPrice":999.99}
    And I POST /orders
    Then http response code should be 201
    And http response body path $.id should be 2
    And http response body path $.customerName should be Jane Smith
    And http response body path $.product should be Phone
    And http response body path $.status should be PENDING

  Scenario: Should not create duplicate order
    When I set http body to {"id":"1","customerName":"John Doe","product":"Laptop","quantity":2,"status":"PENDING","totalPrice":2499.98}
    And I POST /orders
    Then http response code should be 400

  Scenario: List all orders
    When I GET /orders
    Then http response code should be 200
    And http response body should be valid json
    And http response body is typed as array for path $
    And http response body is typed as array using path $ with length 2
    And http response body path $.[0].id should be 1
    And http response body path $.[0].customerName should be John Doe
    And http response body path $.[1].id should be 2
    And http response body path $.[1].customerName should be Jane Smith

  Scenario: Get order by ID
    When I GET /orders/1
    Then http response code should be 200
    And http response body path $.id should be 1
    And http response body path $.customerName should be John Doe
    And http response body path $.product should be Laptop
    And http response body path $.quantity should be 2
    And http response body path $.status should be PENDING
    And http response body path $.totalPrice should be 2499.98

  Scenario: Get non-existing order
    When I GET /orders/999
    Then http response code should be 404

  Scenario: Update order status
    When I set http body to {"id":"1","customerName":"John Doe","product":"Laptop","quantity":2,"status":"SHIPPED","totalPrice":2499.98}
    And I PUT /orders/1
    Then http response code should be 200
    And http response body path $.status should be SHIPPED
    When I GET /orders/1
    Then http response code should be 200
    And http response body path $.status should be SHIPPED

  Scenario: Update non-existing order
    When I set http body to {"id":"999","customerName":"Nobody","product":"Nothing","quantity":0,"status":"SHIPPED","totalPrice":0}
    And I PUT /orders/999
    Then http response code should be 404

  Scenario: Delete order
    When I DELETE /orders/1
    Then http response code should be 200
    When I GET /orders/1
    Then http response code should be 404

  Scenario: Delete non-existing order
    When I DELETE /orders/999
    Then http response code should be 404

  Scenario: Cleanup remaining orders
    When I DELETE /orders/2
    Then http response code should be 200
    When I GET /orders
    And http response body is typed as array using path $ with length 0
    And http response body path $ should not have content

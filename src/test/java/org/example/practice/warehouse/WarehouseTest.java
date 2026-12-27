package org.example.practice.warehouse;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WarehouseTest {
    private final Inventory inventory = Inventory.getInstance();
    private final List<Product> initialStock = inventory.getInventory();
    private final OrderService service = new OrderService();

    @AfterEach
    void restoreSharedInventory() {
        for (Product original : initialStock) {
            Product live = product(original.getName());
            live.setStock(original.getQuantity());
            live.increaseTotalSold(original.getTotalSold() - live.getTotalSold());
        }
    }

    private Product product(String name) {
        return inventory.findByName(name).orElseThrow();
    }

    private void assertUnchanged() {
        for (Product original : initialStock) {
            Product live = product(original.getName());
            assertEquals(original.getQuantity(), live.getQuantity(), original.getName());
            assertEquals(original.getTotalSold(), live.getTotalSold(), original.getName());
        }
    }

    @Test
    void acceptsMultipleProductsAndUpdatesStockAndSales() {
        Order order = new Order(List.of(new Product("Laptop", 2), new Product("Mouse", 4)));
        service.process(order);

        assertAll(
                () -> assertEquals(List.of(order.getId()), service.getAcceptedOrderIds()),
                () -> assertTrue(service.getRejectedOrderIdsAndReasons().isEmpty()),
                () -> assertEquals(3, product("Laptop").getQuantity()),
                () -> assertEquals(2, product("Laptop").getTotalSold()),
                () -> assertEquals(8, product("Mouse").getQuantity()),
                () -> assertEquals(4, product("Mouse").getTotalSold())
        );
    }

    @ParameterizedTest
    @CsvSource({"Printer, 1, inventory", "Mouse, 0, quantity",
            "Keyboard, -1, quantity", "Monitor, 4, stock"})
    void rejectsInvalidRequests(String name, int quantity, String reasonKeyword) {
        Order order = new Order(List.of(new Product(name, quantity)));
        service.process(order);

        assertTrue(service.getAcceptedOrderIds().isEmpty());
        List<RejectedOrderDTO> rejected = service.getRejectedOrderIdsAndReasons();
        assertEquals(1, rejected.size());
        assertEquals(order.getId(), rejected.getFirst().id());
        assertUnchanged();
        assertTrue(rejected.getFirst().reason().contains(reasonKeyword), rejected.getFirst().reason());
    }

    @Test
    void rejectedOrderLeavesEarlierItemsUntouched() {
        Order order = new Order(List.of(new Product("Mouse", 2), new Product("Printer", 1)));
        service.process(order);

        assertEquals(order.getId(), service.getRejectedOrderIdsAndReasons().getFirst().id());
        assertUnchanged();
    }

    @Test
    void acceptsExactStockThenRejectsNextRequest() {
        Order first = new Order(List.of(new Product("Monitor", 3)));
        Order next = new Order(List.of(new Product("Monitor", 1)));
        service.process(first);
        service.process(next);

        assertEquals(List.of(first.getId()), service.getAcceptedOrderIds());
        assertEquals(0, product("Monitor").getQuantity());
        assertEquals(next.getId(), service.getRejectedOrderIdsAndReasons().getFirst().id());
    }

    @ParameterizedTest
    @CsvSource({"Mouse, 1", "Printer, 0"})
    void preventsReprocessingById(String name, int acceptedCount) {
        Order order = new Order(List.of(new Product(name, 1)));
        service.process(order);

        assertThrows(IllegalArgumentException.class, () -> service.process(order));
        assertThrows(IllegalArgumentException.class, () -> service.process(new Order(order)));
        assertEquals(acceptedCount, service.getAcceptedOrderIds().size());
        assertEquals(1 - acceptedCount, service.getRejectedOrderIdsAndReasons().size());
    }

    @Test
    void totalsIncludeRepeatedItemsAndExcludeRejectedOrders() {
        service.process(new Order(List.of(new Product("Mouse", 2), new Product("Mouse", 3))));
        service.process(new Order(List.of(new Product("Mouse", 1), new Product("Keyboard", 2))));
        service.process(new Order(List.of(new Product("Keyboard", 100))));

        var totals = inventory.getTotalQuantitiesSoldForEachProduct();
        assertEquals(6, totals.get("Mouse"));
        assertEquals(2, totals.get("Keyboard"));
        assertEquals(0, totals.get("Laptop"));
        assertEquals(0, totals.get("Monitor"));
    }

    @Test
    void orderCopiesInputAndReturnedProducts() {
        var items = new ArrayList<>(List.of(new Product("Mouse", 2)));
        Order order = new Order(items);
        items.getFirst().setStock(99);
        items.clear();
        var returned = order.getRequest();
        returned.getFirst().setName("Printer");
        returned.clear();

        assertEquals(1, order.getRequest().size());
        assertEquals("Mouse", order.getRequest().getFirst().getName());
        assertEquals(2, order.getRequest().getFirst().getQuantity());
    }

    @Test
    void inventoryReturnsIndependentProductCopies() {
        assertSame(inventory, Inventory.getInstance());
        var copy = inventory.getInventory();
        copy.getFirst().setStock(999);
        copy.clear();

        assertEquals(4, inventory.getInventory().size());
        assertUnchanged();
    }
}

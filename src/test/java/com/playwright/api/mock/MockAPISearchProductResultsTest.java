package com.playwright.api.mock;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.junit.UsePlaywright;
import com.playwright.api.mock.response.MockSearchResponses;
import com.playwright.fixtures.HeadlessChromeOptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

@DisplayName("Playwright allows us to mock out API responses")
@UsePlaywright(HeadlessChromeOptions.class)
public class MockAPISearchProductResultsTest {

    private void searchFor(Page page, String text) {
        Locator searchBox = page.getByPlaceholder("Search");
        searchBox.fill(text);
        searchBox.press("Enter");
    }

    @BeforeEach
    public void openUrl(Page page) {
        page.navigate("https://practicesoftwaretesting.com");
        page.getByPlaceholder("Search").waitFor();
    }

    @Test
    @DisplayName("When a search returns a single product")
    void whenASingleItemIsFound(Page page) {

        page.route("**/products/search?**",
                route -> route.fulfill(new Route.FulfillOptions()
                        .setStatus(200)
                        .setContentType("application/json")
                        .setBody(MockSearchResponses.RESPONSE_WITH_A_SINGLE_ENTRY))
        );

        searchFor(page, "pliers");

        Locator product = page.getByTestId("product-name")
                .filter(new Locator.FilterOptions().setHasText("Super Pliers"));

        assertThat(product).hasCount(1);
        assertThat(product).isVisible();
    }

    @Test
    @DisplayName("When a search returns no products")
    void whenNoItemsAreFound(Page page) {
        page.route("**/products/search?**", route -> {

            route.fulfill(new Route.FulfillOptions()
                    .setStatus(200)
                    .setContentType("application/json")
                    .setBody(MockSearchResponses.RESPONSE_WITH_NO_ENTRIES));
        });

        searchFor(page, "pliers");

        assertThat(page.getByTestId("search_completed")).isVisible();
        assertThat(page.getByTestId("search_completed")).hasText("There are no products found.");
    }
}

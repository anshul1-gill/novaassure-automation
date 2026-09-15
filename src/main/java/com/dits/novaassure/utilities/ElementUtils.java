package com.dits.novaassure.utilities;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.dits.novaassure.constants.Constants;

public class ElementUtils {

    private WebDriver driver;
    private WebDriverWait wait;
    private static final Random RANDOM = new Random();
    private static final String NO_RESULTS_FRAGMENT = "no result";
    private By activeDropdownPanel = By.xpath(
            "//div[contains(@class,'p-dropdown-panel') and not(contains(@style,'display: none'))]");
    private By activeMultiSelectPanel = By.xpath(
            "//div[(contains(@class,'p-multiselect-panel') or contains(@class,'p-multiselect-overlay'))"
                    + " and not(contains(@style,'display: none'))]"
                    + " | //ul[@role='listbox' and @aria-multiselectable='true'"
                    + " and contains(@class,'p-multiselect-items')"
                    + " and not(contains(@style,'display: none'))]");

    public ElementUtils(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(Constants.DEFAULT_WAIT));
    }

    // Click with explicit wait
    public void safeClick(By locator) {
        try {
            WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
            scrollToElement(element);
            element.click();
        } catch (Exception e) {
            // Fallback: JS click
            try {
                WebElement element = driver.findElement(locator);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
            } catch (Exception ex) {
                System.out.println("safeClick failed for: " + locator + " — " + ex.getMessage());
            }
        }
    }

    // Clear field and type text
    public void doSendKeysWithClear(By locator, String text) {
        try {
            WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            scrollToElement(element);
            element.clear();
            if (text != null && !text.isEmpty()) {
                element.sendKeys(text);
            }
        } catch (Exception e) {
            System.out.println("doSendKeysWithClear failed for: " + locator + " — " + e.getMessage());
        }
    }

    // Send keys (no clear)
    public void doSendKeys(By locator, String text) {
        if (text == null || text.isEmpty()) return;
        try {
            WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            element.sendKeys(text);
        } catch (Exception e) {
            System.out.println("doSendKeys failed for: " + locator + " — " + e.getMessage());
        }
    }

    // Send keys with Enter
    public void sendKeysWithEnter(By locator, String text) {
        if (text == null) return;
        try {
            WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            element.clear();
            element.sendKeys(text);
            element.sendKeys(Keys.ENTER);
        } catch (Exception e) {
            System.out.println("sendKeysWithEnter failed for: " + locator + " — " + e.getMessage());
        }
    }

    // Get text from element
    public String doGetText(By locator) {
        try {
            WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            return element.getText().trim();
        } catch (Exception e) {
            System.out.println("doGetText failed for: " + locator + " — " + e.getMessage());
            return "";
        }
    }

    // Check if element is displayed
    public boolean isElementDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void waitForDocumentReady() {
        wait.until(driver -> {
            try {
                Object state = ((JavascriptExecutor) driver).executeScript("return document.readyState");
                return "complete".equals(String.valueOf(state));
            } catch (Exception e) {
                return false;
            }
        });
    }

    public void waitForPrimeNGPanelsToClose() {
        wait.until(driver -> isAllPanelsClosed(activeDropdownPanel) && isAllPanelsClosed(activeMultiSelectPanel));
    }

    // Wait for element visibility
    public WebElement waitForVisibility(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    // Wait for element to be clickable
    public WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    // Scroll to element
    public void scrollToElement(WebElement element) {
        try {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block:'center'});", element);
        } catch (Exception e) {
            // ignore
        }
    }

    // Scroll to element by locator
    public void scrollToElement(By locator) {
        try {
            WebElement element = driver.findElement(locator);
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block:'center'});", element);
        } catch (Exception e) {
            System.out.println("scrollToElement failed: " + e.getMessage());
        }
    }

    // Click a WebElement directly
    public void doClickWeBElement(WebElement element) {
        try {
            scrollToElement(element);
            element.click();
        } catch (Exception e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }

    public void setInputValueWithFallback(By locator, String value, String fieldName) {
        if (value == null || value.isBlank()) return;

        try {
            WebElement input = wait.until(driver -> {
                List<WebElement> matches = driver.findElements(locator);
                for (WebElement match : matches) {
                    if (match.isDisplayed() && match.isEnabled()) {
                        return match;
                    }
                }
                return null;
            });

            scrollToElement(input);
            input.click();
            input.sendKeys(Keys.chord(Keys.COMMAND, "a"));
            input.sendKeys(Keys.DELETE);
            input.sendKeys(value);

            String currentValue = input.getAttribute("value");
            if (currentValue == null || !currentValue.trim().equals(value)) {
                ((JavascriptExecutor) driver).executeScript(
                        "arguments[0].value = arguments[1];"
                                + "arguments[0].dispatchEvent(new Event('input', {bubbles:true}));"
                                + "arguments[0].dispatchEvent(new Event('change', {bubbles:true}));",
                        input, value);
            }

            System.out.println("Filled " + fieldName + " with value: " + value);
        } catch (Exception e) {
            System.out.println("setInputValueWithFallback failed for " + fieldName + ": " + e.getMessage());
        }
    }

    public void clearAndTypeFilter(WebElement input, String value) throws InterruptedException {
        wait.until(ExpectedConditions.visibilityOf(input));
        input.click();
        input.sendKeys(Keys.chord(Keys.COMMAND, "a"));
        input.sendKeys(Keys.DELETE);
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].value=''; arguments[0].dispatchEvent(new Event('input', {bubbles:true}));", input);
        input.sendKeys(value);
        Thread.sleep(500);
    }

    public void selectPrimeNGDropdownOption(By dropdownLocator, String optionText) throws InterruptedException {
        if (optionText == null || optionText.isBlank()) return;

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                WebElement panel = openDropdownPanel(dropdownLocator);
                WebElement emptyMessage = findPrimeNGDropdownEmptyMessage(panel);
                if (isPrimeNGNoResultsMessage(emptyMessage)) {
                    closePrimeNGDropdownAndMoveNext();
                    System.out.println("Dropdown shows 'No results found' — skipping selection and moving to next field.");
                    return;
                }
                WebElement option = wait.until(driver -> {
                    WebElement livePanel = getVisibleDropdownPanel();
                    if (livePanel == null) {
                        return null;
                    }
                    WebElement liveEmptyMessage = findPrimeNGDropdownEmptyMessage(livePanel);
                    if (isPrimeNGNoResultsMessage(liveEmptyMessage)) {
                        return liveEmptyMessage;
                    }
                    return findMatchingDropdownOption(livePanel, optionText);
                });
                if (isPrimeNGNoResultsMessage(option)) {
                    closePrimeNGDropdownAndMoveNext();
                    System.out.println("Dropdown shows 'No results found' — skipping selection and moving to next field.");
                    return;
                }

                clickElementWithFallback(option);
                wait.until(driver -> isAllPanelsClosed(activeDropdownPanel)
                        || getPrimeNGDropdownSelectedText(dropdownLocator).equalsIgnoreCase(optionText));

                String selectedText = getPrimeNGDropdownSelectedText(dropdownLocator);
                if (selectedText.equalsIgnoreCase(optionText)) {
                    System.out.println("Selected option: '" + optionText + "'");
                    Thread.sleep(500);
                    return;
                }

                System.out.println("Dropdown selection attempt " + attempt + " did not stick for '"
                        + optionText + "'. Current: '" + selectedText + "'");
            } catch (Exception e) {
                System.out.println("Could not select option '" + optionText + "' on attempt "
                        + attempt + ". Error: " + e.getMessage());
            }

            // Fallback: reopen and force a JS click on the matching option (some PrimeNG templates
            // swallow normal WebDriver clicks).
            try {
                WebElement panel = openDropdownPanel(dropdownLocator);
                WebElement option = findMatchingDropdownOption(panel, optionText);
                if (option != null) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
                    wait.until(driver -> isAllPanelsClosed(activeDropdownPanel)
                            || getPrimeNGDropdownSelectedText(dropdownLocator).equalsIgnoreCase(optionText));
                    String selectedText = getPrimeNGDropdownSelectedText(dropdownLocator);
                    if (selectedText.equalsIgnoreCase(optionText)) {
                        System.out.println("Selected option (JS fallback): '" + optionText + "'");
                        Thread.sleep(500);
                        return;
                    }
                }
            } catch (Exception ignored) {
            }

            pressEscapeKey();
            Thread.sleep(300);
        }

        throw new IllegalStateException("Unable to select dropdown option: " + optionText);
    }

    public String selectFirstAvailableSearchablePrimeNGDropdownOption(By dropdownLocator, String... preferredOptions)
            throws InterruptedException {
        if (preferredOptions != null) {
            for (String preferredOption : preferredOptions) {
                if (preferredOption == null || preferredOption.isBlank()) {
                    continue;
                }
                try {
                    selectSearchablePrimeNGDropdownOption(dropdownLocator, preferredOption, preferredOption);
                    return preferredOption;
                } catch (Exception e) {
                    System.out.println("Dropdown option not available: '" + preferredOption + "'. Trying next option.");
                }
            }
        }

        WebElement option = getFirstVisibleDropdownOption(dropdownLocator, null);
        if (isPrimeNGNoResultsMessage(option)) {
            closePrimeNGDropdownAndMoveNext();
            System.out.println("Dropdown shows 'No results found' — skipping selection and moving to next field.");
            return "";
        }
        String optionText = getOptionText(option);
        clickElementWithFallback(option);
        wait.until(driver -> isAllPanelsClosed(activeDropdownPanel));
        System.out.println("Selected first available dropdown option: '" + optionText + "'");
        Thread.sleep(500);
        return optionText;
    }

    public String selectFirstAvailableSearchablePrimeNGDropdownOption(By openDropdownLocator,
            By selectedValueLocator, String... preferredOptions) throws InterruptedException {
        if (preferredOptions != null) {
            for (String preferredOption : preferredOptions) {
                if (preferredOption == null || preferredOption.isBlank()) {
                    continue;
                }
                try {
                    selectSearchablePrimeNGDropdownOption(openDropdownLocator, selectedValueLocator,
                            preferredOption, preferredOption);
                    return preferredOption;
                } catch (Exception e) {
                    System.out.println("Dropdown option not available: '" + preferredOption + "'. Trying next option.");
                }
            }
        }

        WebElement option = getFirstVisibleDropdownOption(openDropdownLocator, selectedValueLocator, null);
        if (isPrimeNGNoResultsMessage(option)) {
            closePrimeNGDropdownAndMoveNext();
            System.out.println("Dropdown shows 'No results found' — skipping selection and moving to next field.");
            return "";
        }
        String optionText = getOptionText(option);
        clickElementWithFallback(option);
        wait.until(driver -> isAllPanelsClosed(activeDropdownPanel));

        String selectedText = getPrimeNGDropdownSelectedText(selectedValueLocator);
        if (!selectedText.equalsIgnoreCase(optionText)) {
            throw new IllegalStateException("Dropdown did not retain first available option. Expected '"
                    + optionText + "', actual '" + selectedText + "'");
        }

        System.out.println("Selected first available searchable dropdown option: '" + optionText + "'");
        Thread.sleep(500);
        return optionText;
    }

    public String selectFirstAvailablePrimeNGDropdownOption(By dropdownLocator, String... preferredOptions)
            throws InterruptedException {
        if (preferredOptions != null) {
            for (String preferredOption : preferredOptions) {
                if (preferredOption == null || preferredOption.isBlank()) {
                    continue;
                }
                try {
                    selectPrimeNGDropdownOption(dropdownLocator, preferredOption);
                    return preferredOption;
                } catch (Exception e) {
                    System.out.println("Dropdown option not available: '" + preferredOption + "'. Trying next option.");
                }
            }
        }

        WebElement option = getFirstVisibleDropdownOption(dropdownLocator, null);
        if (isPrimeNGNoResultsMessage(option)) {
            closePrimeNGDropdownAndMoveNext();
            System.out.println("Dropdown shows 'No results found' — skipping selection and moving to next field.");
            return "";
        }
        String optionText = getOptionText(option);
        clickElementWithFallback(option);
        wait.until(driver -> isAllPanelsClosed(activeDropdownPanel));
        String selectedText = getPrimeNGDropdownSelectedText(dropdownLocator);
        if (!selectedText.equalsIgnoreCase(optionText)) {
            throw new IllegalStateException("Dropdown did not retain first available option. Expected '"
                    + optionText + "', actual '" + selectedText + "'");
        }
        System.out.println("Selected first available dropdown option: '" + optionText + "'");
        Thread.sleep(500);
        return optionText;
    }

    public String selectRandomPrimeNGDropdownOption(By dropdownLocator, String... excludedOptions)
            throws InterruptedException {
        safeClick(dropdownLocator);
        WebElement panel = wait.until(ExpectedConditions.visibilityOfElementLocated(activeDropdownPanel));

        List<WebElement> options = panel.findElements(By.xpath(
                ".//li[contains(@class,'p-dropdown-item') and not(contains(@class,'p-disabled'))]"));
        List<String> selectableOptions = new ArrayList<>();

        for (WebElement option : options) {
            if (!option.isDisplayed() || !option.isEnabled()) {
                continue;
            }

            String optionText = getOptionText(option);
            if (optionText == null || optionText.isBlank() || isExcludedOption(optionText, excludedOptions)) {
                continue;
            }

            selectableOptions.add(optionText);
        }

        pressEscapeKey();
        Thread.sleep(300);
        wait.until(driver -> isAllPanelsClosed(activeDropdownPanel));

        if (selectableOptions.isEmpty()) {
            throw new IllegalStateException("No selectable dropdown options available");
        }

        while (!selectableOptions.isEmpty()) {
            String optionText = selectableOptions.remove(RANDOM.nextInt(selectableOptions.size()));
            try {
                selectPrimeNGDropdownOption(dropdownLocator, optionText);
                System.out.println("Selected random dropdown option: '" + optionText + "'");
                return optionText;
            } catch (Exception e) {
                System.out.println("Random dropdown option '" + optionText + "' did not stick. Trying another option.");
            }
        }

        throw new IllegalStateException("Unable to select any random dropdown option");
    }

    public void selectSearchablePrimeNGDropdownOption(By dropdownLocator, String searchText, String preferredText)
            throws InterruptedException {
        if (preferredText == null || preferredText.isBlank()) {
            return;
        }

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                safeClick(dropdownLocator);
                WebElement panel = wait.until(ExpectedConditions.visibilityOfElementLocated(activeDropdownPanel));
                WebElement filterInput = null;
                List<WebElement> filterInputs = panel.findElements(By.xpath(".//input[contains(@class,'p-dropdown-filter')]"));
                if (!filterInputs.isEmpty() && filterInputs.get(0).isDisplayed()) {
                    filterInput = filterInputs.get(0);
                    if (searchText != null && !searchText.isBlank()) {
                        clearAndTypeFilter(filterInput, searchText);
                        System.out.println("Searching dropdown with value: '" + searchText + "'");
                    }
                }

                WebElement option = waitForDropdownOptionOrEmptyMessage(searchText);
                if (option == null) {
                    throw new IllegalStateException("No dropdown option became visible for search: " + searchText);
                }
                if (isPrimeNGNoResultsMessage(option)) {
                    closePrimeNGDropdownAndMoveNext(filterInput);
                    System.out.println("Dropdown shows 'No results found' — skipping selection and moving to next field.");
                    return;
                }
                String optionText = getOptionText(option);

                if (filterInput != null) {
                    try {
                        filterInput.click();
                        filterInput.sendKeys(Keys.ARROW_DOWN);
                        Thread.sleep(200);
                        filterInput.sendKeys(Keys.ENTER);
                        wait.until(driver -> isAllPanelsClosed(activeDropdownPanel));
                    } catch (Exception ignored) {
                        clickElementWithFallback(option);
                        wait.until(driver -> isAllPanelsClosed(activeDropdownPanel));
                    }
                } else {
                    clickElementWithFallback(option);
                    wait.until(driver -> isAllPanelsClosed(activeDropdownPanel));
                }

                String selectedText = getPrimeNGDropdownSelectedText(dropdownLocator);
                if (selectedText.equalsIgnoreCase(preferredText) || selectedText.equalsIgnoreCase(optionText)) {
                    System.out.println("Selected searchable dropdown option: '" + selectedText + "'");
                    Thread.sleep(500);
                    return;
                }

                System.out.println("Searchable dropdown selection attempt " + attempt
                        + " did not stick for '" + preferredText + "'. Current: '" + selectedText + "'");
            } catch (Exception e) {
                System.out.println("Could not select searchable dropdown option '" + preferredText
                        + "' on attempt " + attempt + ". Error: " + e.getMessage());
            }

            pressEscapeKey();
            Thread.sleep(300);
        }

        throw new IllegalStateException("Unable to select searchable dropdown option: " + preferredText);
    }

    public void selectSearchablePrimeNGDropdownOption(By openDropdownLocator, By selectedValueLocator,
            String searchText, String preferredText) throws InterruptedException {
        if (preferredText == null || preferredText.isBlank()) {
            return;
        }

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                WebElement panel = openDropdownPanel(openDropdownLocator, selectedValueLocator);
                WebElement filterInput = null;
                List<WebElement> filterInputs = panel
                        .findElements(By.xpath(".//input[contains(@class,'p-dropdown-filter')]"));
                if (!filterInputs.isEmpty() && filterInputs.get(0).isDisplayed()) {
                    filterInput = filterInputs.get(0);
                    if (searchText != null && !searchText.isBlank()) {
                        clearAndTypeFilter(filterInput, searchText);
                        System.out.println("Searching dropdown with value: '" + searchText + "'");
                    }
                }

                WebElement option = waitForDropdownOptionOrEmptyMessage(searchText);
                if (option == null) {
                    throw new IllegalStateException("No dropdown option became visible for search: " + searchText);
                }
                if (isPrimeNGNoResultsMessage(option)) {
                    closePrimeNGDropdownAndMoveNext(filterInput);
                    System.out.println("Dropdown shows 'No results found' — skipping selection and moving to next field.");
                    return;
                }
                String optionText = getOptionText(option);

                if (filterInput != null) {
                    try {
                        filterInput.click();
                        filterInput.sendKeys(Keys.ARROW_DOWN);
                        Thread.sleep(200);
                        filterInput.sendKeys(Keys.ENTER);
                        wait.until(driver -> isAllPanelsClosed(activeDropdownPanel));
                    } catch (Exception ignored) {
                        clickElementWithFallback(option);
                        wait.until(driver -> isAllPanelsClosed(activeDropdownPanel));
                    }
                } else {
                    clickElementWithFallback(option);
                    wait.until(driver -> isAllPanelsClosed(activeDropdownPanel));
                }

                String selectedText = getPrimeNGDropdownSelectedText(selectedValueLocator);
                if (selectedText.equalsIgnoreCase(preferredText) || selectedText.equalsIgnoreCase(optionText)) {
                    System.out.println("Selected searchable dropdown option: '" + selectedText + "'");
                    Thread.sleep(500);
                    return;
                }

                System.out.println("Searchable dropdown selection attempt " + attempt
                        + " did not stick for '" + preferredText + "'. Current: '" + selectedText + "'");
            } catch (Exception e) {
                System.out.println("Could not select searchable dropdown option '" + preferredText
                        + "' on attempt " + attempt + ". Error: " + e.getMessage());
            }

            pressEscapeKey();
            Thread.sleep(300);
        }

        throw new IllegalStateException("Unable to select searchable dropdown option: " + preferredText);
    }

    public String selectFirstAvailablePrimeNGMultiSelectOption(By multiSelectLocator, String... preferredOptions)
            throws InterruptedException {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                WebElement panel = openMultiSelectPanel(multiSelectLocator);
                if (isPrimeNGNoResultsMessage(findPrimeNGMultiSelectEmptyMessage(panel))) {
                    closePrimeNGMultiSelectAndMoveNext();
                    System.out.println("Multiselect shows 'No results found' — skipping selection and moving to next field.");
                    return "";
                }

                WebElement resolvedOption = findFirstMatchingMultiSelectOption(panel, preferredOptions);
                if (resolvedOption == null) {
                    resolvedOption = wait.until(driver -> {
                        WebElement livePanel = getActiveMultiSelectPanel();
                        return livePanel == null ? null : findFirstVisibleMultiSelectOption(livePanel, null);
                    });
                }

                String optionText = getOptionText(resolvedOption);

                if (isMultiSelectOptionSelected(resolvedOption)) {
                    closeMultiSelectPanel();
                    System.out.println("Multiselect option already selected: '" + optionText + "'");
                    Thread.sleep(500);
                    return optionText;
                }

                clickMultiSelectOption(resolvedOption);
                if (waitForMultiSelectOptionSelection(optionText)) {
                    closeMultiSelectPanel();
                    System.out.println("Selected first available multiselect option: '" + optionText + "'");
                    Thread.sleep(500);
                    return optionText;
                }

                closeMultiSelectPanel();
                System.out.println("Multiselect selection attempt " + attempt + " did not stick for '"
                        + optionText + "'.");
            } catch (Exception e) {
                System.out.println("Could not select first available multiselect option on attempt "
                        + attempt + ". Error: " + e.getMessage());
            }

            pressEscapeKey();
            Thread.sleep(300);
        }

        throw new IllegalStateException("Unable to select first available multiselect option");
    }

    public List<String> selectFirstNAvailablePrimeNGMultiSelectOptions(By multiSelectLocator, int count)
            throws InterruptedException {
        List<String> selected = new ArrayList<>();
        if (count <= 0) {
            return selected;
        }

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                String beforeText = "";
                try {
                    beforeText = getPrimeNGMultiSelectSelectedText(multiSelectLocator);
                } catch (Exception ignored) {
                }
                WebElement panel = openMultiSelectPanel(multiSelectLocator);
                if (isPrimeNGNoResultsMessage(findPrimeNGMultiSelectEmptyMessage(panel))) {
                    closePrimeNGMultiSelectAndMoveNext();
                    return selected;
                }

                while (selected.size() < count) {
                    WebElement livePanel = getActiveMultiSelectPanel();
                    if (livePanel == null) {
                        livePanel = panel;
                    }

                    List<WebElement> options = livePanel.findElements(By.xpath(
                            ".//*[ (self::li or self::div)"
                                    + " and contains(concat(' ', normalize-space(@class), ' '), ' p-multiselect-item ')"
                                    + " and not(contains(concat(' ', normalize-space(@class), ' '), ' p-disabled ')) ]"));

                    WebElement candidate = null;
                    for (WebElement option : options) {
                        try {
                            if (!option.isDisplayed()) {
                                continue;
                            }
                            if (!isMultiSelectOptionSelected(option)) {
                                candidate = option;
                                break;
                            }
                        } catch (Exception ignored) {
                        }
                    }

                    if (candidate == null) {
                        break;
                    }

                    String optionText = getOptionText(candidate);
                    clickMultiSelectOption(candidate);
                    if (!waitForMultiSelectOptionSelection(optionText)) {
                        // Fallback: click the entire option row (some templates don't toggle via checkbox click).
                        try {
                            doClickWeBElement(candidate);
                        } catch (Exception ignored) {
                        }
                        if (!waitForMultiSelectOptionSelection(optionText)) {
                            break;
                        }
                    }

                    selected.add(optionText);
                }

                closeMultiSelectPanel();
                Thread.sleep(500);
                try {
                    String afterText = getPrimeNGMultiSelectSelectedText(multiSelectLocator);
                    System.out.println("MultiSelect selection: before='" + beforeText + "' after='" + afterText
                            + "' picked=" + selected);
                } catch (Exception ignored) {
                }
                return selected;
            } catch (Exception e) {
                try {
                    closeMultiSelectPanel();
                } catch (Exception ignored) {
                }
                pressEscapeKey();
                Thread.sleep(300);
            }
        }

        throw new IllegalStateException("Unable to select " + count + " multiselect option(s)");
    }

    public void selectPrimeNGMultiSelectOption(By multiSelectLocator, String optionText) throws InterruptedException {
        if (optionText == null || optionText.isBlank()) {
            return;
        }

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                WebElement panel = openMultiSelectPanel(multiSelectLocator);
                typeIntoMultiSelectFilterIfPresent(panel, optionText);
                if (isPrimeNGNoResultsMessage(findPrimeNGMultiSelectEmptyMessage(panel))) {
                    closePrimeNGMultiSelectAndMoveNext();
                    System.out.println("Multiselect shows 'No results found' — skipping selection and moving to next field.");
                    return;
                }
                WebElement option = wait.until(driver -> {
                    WebElement livePanel = getActiveMultiSelectPanel();
                    return livePanel == null ? null : findMatchingMultiSelectOption(livePanel, optionText);
                });
                String resolvedText = getOptionText(option);

                if (isMultiSelectOptionSelected(option)) {
                    closeMultiSelectPanel();
                    System.out.println("Multiselect option already selected: '" + resolvedText + "'");
                    Thread.sleep(500);
                    return;
                }

                clickMultiSelectOption(option);
                if (waitForMultiSelectOptionSelection(resolvedText)) {
                    closeMultiSelectPanel();
                    System.out.println("Selected multiselect option: '" + resolvedText + "'");
                    Thread.sleep(500);
                    return;
                }

                closeMultiSelectPanel();
                System.out.println("Multiselect selection attempt " + attempt + " did not stick for '"
                        + resolvedText + "'.");
            } catch (Exception e) {
                System.out.println("Could not select multiselect option '" + optionText + "' on attempt "
                        + attempt + ". Error: " + e.getMessage());
            }

            pressEscapeKey();
            Thread.sleep(300);
        }

        throw new IllegalStateException("Unable to select multiselect option: " + optionText);
    }

    public void selectSearchablePrimeNGMultiSelectOption(By multiSelectLocator, String searchText, String preferredText)
            throws InterruptedException {
        if (preferredText == null || preferredText.isBlank()) {
            return;
        }

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                WebElement panel = openMultiSelectPanel(multiSelectLocator);

                List<WebElement> filterInputs = panel
                        .findElements(By.xpath(".//input[contains(@class,'p-multiselect-filter')]"));
                if (!filterInputs.isEmpty() && filterInputs.get(0).isDisplayed() && searchText != null
                        && !searchText.isBlank()) {
                    clearAndTypeFilter(filterInputs.get(0), searchText);
                    System.out.println("Searching multiselect with value: '" + searchText + "'");
                }

                WebElement emptyMessage = findPrimeNGMultiSelectEmptyMessage(panel);
                if (isPrimeNGNoResultsMessage(emptyMessage)) {
                    closePrimeNGMultiSelectAndMoveNext();
                    System.out.println("Multiselect shows 'No results found' — skipping selection and moving to next field.");
                    return;
                }

                WebElement option = wait.until(driver -> {
                    WebElement livePanel = getActiveMultiSelectPanel();
                    if (livePanel == null) {
                        return null;
                    }
                    WebElement matched = findMatchingMultiSelectOption(livePanel, preferredText);
                    if (matched != null) {
                        return matched;
                    }
                    return findFirstVisibleMultiSelectOption(livePanel, searchText);
                });

                String optionText = getOptionText(option);
                clickMultiSelectOption(option);

                if (waitForMultiSelectOptionSelection(optionText)) {
                    closeMultiSelectPanel();
                    System.out.println("Selected multiselect option: '" + optionText + "'");
                    Thread.sleep(500);
                    return;
                }

                closeMultiSelectPanel();
                System.out.println("Multiselect selection attempt " + attempt + " did not stick for '"
                        + preferredText + "'.");
            } catch (Exception e) {
                closeMultiSelectPanel();
                System.out.println("Could not select multiselect option '" + preferredText + "' on attempt "
                        + attempt + ". Error: " + e.getMessage());
            }

            pressEscapeKey();
            Thread.sleep(300);
        }

        throw new IllegalStateException("Unable to select multiselect option: " + preferredText);
    }

    public String getPrimeNGDropdownSelectedText(By dropdownLocator) {
        try {
            WebElement dropdown = wait.until(ExpectedConditions.visibilityOfElementLocated(dropdownLocator));
            WebElement label = dropdown.findElement(By.xpath(".//span[contains(@class,'p-dropdown-label')]"));
            String selectedText = label.getText() == null ? "" : label.getText().trim();
            return selectedText;
        } catch (Exception e) {
            return "";
        }
    }

    public String getPrimeNGMultiSelectSelectedText(By multiSelectLocator) {
        try {
            WebElement multiSelect = wait.until(ExpectedConditions.visibilityOfElementLocated(multiSelectLocator));
            List<WebElement> labels = multiSelect.findElements(By.xpath(
                    ".//*[contains(@class,'p-multiselect-token-label') or contains(@class,'p-multiselect-label')]"));

            StringBuilder selectedText = new StringBuilder();
            for (WebElement label : labels) {
                if (!label.isDisplayed()) {
                    continue;
                }

                String labelText = label.getText();
                if (labelText == null || labelText.trim().isEmpty()) {
                    continue;
                }

                if (selectedText.length() > 0) {
                    selectedText.append(", ");
                }
                selectedText.append(labelText.trim());
            }

            if (selectedText.length() > 0) {
                return selectedText.toString();
            }

            String fallbackText = multiSelect.getText();
            return fallbackText == null ? "" : fallbackText.trim();
        } catch (Exception e) {
            return "";
        }
    }

    // Press Escape key
    public void pressEscapeKey() {
        try {
            new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        } catch (Exception e) {
            System.out.println("pressEscapeKey failed: " + e.getMessage());
        }
    }

    // Press Tab key
    public void pressTabKey() {
        try {
            new Actions(driver).sendKeys(Keys.TAB).perform();
        } catch (Exception e) {
            System.out.println("pressTabKey failed: " + e.getMessage());
        }
    }

    // Select date in Ant Design DatePicker
    public void selectDateInAntPicker(By pickerLocator, String dateMMddYYYY) {
        try {
            WebElement picker = wait.until(ExpectedConditions.elementToBeClickable(pickerLocator));
            picker.click();
            picker.clear();
            picker.sendKeys(dateMMddYYYY);
            picker.sendKeys(Keys.ENTER);
            Thread.sleep(500);
        } catch (Exception e) {
            System.out.println("selectDateInAntPicker failed: " + e.getMessage());
        }
    }

    // Find all elements
    public List<WebElement> findElements(By locator) {
        return driver.findElements(locator);
    }

    private WebElement getFirstVisibleDropdownOption(By dropdownLocator, String searchText) throws InterruptedException {
        WebElement panel = openDropdownPanel(dropdownLocator);

        List<WebElement> filterInputs = panel.findElements(By.xpath(".//input[contains(@class,'p-dropdown-filter')]"));
        if (!filterInputs.isEmpty() && filterInputs.get(0).isDisplayed() && searchText != null
                && !searchText.isBlank()) {
            clearAndTypeFilter(filterInputs.get(0), searchText);
            System.out.println("Searching dropdown with value: '" + searchText + "'");
        }

        return wait.until(driver -> {
            WebElement livePanel = getVisibleDropdownPanel();
            if (livePanel == null) {
                return null;
            }
            WebElement emptyMessage = findPrimeNGDropdownEmptyMessage(livePanel);
            if (isPrimeNGNoResultsMessage(emptyMessage)) {
                return emptyMessage;
            }
            return findFirstVisibleDropdownOption(livePanel, searchText);
        });
    }

    private WebElement getFirstVisibleDropdownOption(By openDropdownLocator, By fallbackDropdownLocator,
            String searchText) throws InterruptedException {
        WebElement panel = openDropdownPanel(openDropdownLocator, fallbackDropdownLocator);

        List<WebElement> filterInputs = panel.findElements(By.xpath(".//input[contains(@class,'p-dropdown-filter')]"));
        if (!filterInputs.isEmpty() && filterInputs.get(0).isDisplayed() && searchText != null
                && !searchText.isBlank()) {
            clearAndTypeFilter(filterInputs.get(0), searchText);
            System.out.println("Searching dropdown with value: '" + searchText + "'");
        }

        return wait.until(driver -> {
            WebElement livePanel = getVisibleDropdownPanel();
            if (livePanel == null) {
                return null;
            }
            WebElement emptyMessage = findPrimeNGDropdownEmptyMessage(livePanel);
            if (isPrimeNGNoResultsMessage(emptyMessage)) {
                return emptyMessage;
            }
            return findFirstVisibleDropdownOption(livePanel, searchText);
        });
    }

    private WebElement waitForDropdownOptionOrEmptyMessage(String searchText) {
        WebDriverWait quickWait = new WebDriverWait(driver, Duration.ofSeconds(Constants.SHORT_WAIT));
        try {
            return quickWait.until(driver -> {
                WebElement livePanel = getVisibleDropdownPanel();
                if (livePanel == null) {
                    return null;
                }
                WebElement emptyMessage = findPrimeNGDropdownEmptyMessage(livePanel);
                if (isPrimeNGNoResultsMessage(emptyMessage)) {
                    return emptyMessage;
                }
                return findFirstVisibleDropdownOption(livePanel, searchText);
            });
        } catch (Exception e) {
            return null;
        }
    }

    private WebElement findPrimeNGDropdownEmptyMessage(WebElement panel) {
        if (panel == null) {
            return null;
        }
        try {
            List<WebElement> messages = panel.findElements(By.xpath(".//*[contains(@class,'p-dropdown-empty-message')]"));
            for (WebElement message : messages) {
                try {
                    if (message.isDisplayed()) {
                        return message;
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private WebElement findPrimeNGMultiSelectEmptyMessage(WebElement panel) {
        if (panel == null) {
            return null;
        }
        try {
            List<WebElement> messages = panel.findElements(By.xpath(".//*[contains(@class,'p-multiselect-empty-message')]"));
            for (WebElement message : messages) {
                try {
                    if (message.isDisplayed()) {
                        return message;
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        return null;
    }

    private boolean isPrimeNGNoResultsMessage(WebElement element) {
        if (element == null) {
            return false;
        }
        try {
            String text = element.getText();
            if (text == null) {
                return false;
            }
            return text.trim().toLowerCase().contains(NO_RESULTS_FRAGMENT);
        } catch (Exception ignored) {
            return false;
        }
    }

    private void closePrimeNGDropdownAndMoveNext() throws InterruptedException {
        closePrimeNGDropdownAndMoveNext(null);
    }

    private void closePrimeNGDropdownAndMoveNext(WebElement filterInput) throws InterruptedException {
        try {
            if (filterInput != null) {
                filterInput.click();
                filterInput.sendKeys(Keys.TAB);
            } else {
                pressTabKey();
            }
        } catch (Exception ignored) {
            pressEscapeKey();
            Thread.sleep(200);
            pressTabKey();
        }
        try {
            waitForPrimeNGPanelsToClose();
        } catch (Exception ignored) {
        }
    }

    private void closePrimeNGMultiSelectAndMoveNext() throws InterruptedException {
        try {
            closeMultiSelectPanel();
        } catch (Exception ignored) {
        }
        try {
            pressTabKey();
        } catch (Exception ignored) {
        }
    }

    private WebElement findMatchingDropdownOption(WebElement panel, String optionText) {
        String normalizedOptionText = optionText.trim().toLowerCase();
        List<WebElement> options = panel.findElements(By.xpath(
                ".//li[contains(@class,'p-dropdown-item') and not(contains(@class,'p-disabled'))]"));
        WebElement partialMatch = null;

        for (WebElement candidate : options) {
            if (!candidate.isDisplayed() || !candidate.isEnabled()) {
                continue;
            }

            String candidateText = getOptionText(candidate).trim();
            String ariaLabel = getAttributeValue(candidate, "aria-label").trim();
            String normalizedCandidateText = candidateText.toLowerCase();
            String normalizedAriaLabel = ariaLabel.toLowerCase();

            if (normalizedCandidateText.equals(normalizedOptionText)
                    || normalizedAriaLabel.equals(normalizedOptionText)) {
                scrollToElement(candidate);
                return candidate;
            }

            if (partialMatch == null
                    && (normalizedCandidateText.contains(normalizedOptionText)
                            || normalizedAriaLabel.contains(normalizedOptionText))) {
                partialMatch = candidate;
            }
        }

        if (partialMatch != null) {
            scrollToElement(partialMatch);
        }

        return partialMatch;
    }

    private WebElement findFirstVisibleDropdownOption(WebElement panel, String searchText) {
        String normalizedSearch = searchText == null ? "" : searchText.trim().toLowerCase();
        List<WebElement> options = panel.findElements(By.xpath(
                ".//li[contains(@class,'p-dropdown-item') and not(contains(@class,'p-disabled'))]"));
        WebElement firstVisible = null;
        for (WebElement candidate : options) {
            if (!candidate.isDisplayed() || !candidate.isEnabled()) {
                continue;
            }

            if (firstVisible == null) {
                firstVisible = candidate;
            }

            String optionText = getOptionText(candidate).toLowerCase();
            String ariaLabel = getAttributeValue(candidate, "aria-label").toLowerCase();
            if (normalizedSearch.isBlank()
                    || optionText.contains(normalizedSearch)
                    || ariaLabel.contains(normalizedSearch)) {
                return candidate;
            }
        }
        return firstVisible;
    }

    private WebElement getFirstVisibleMultiSelectOption(By multiSelectLocator, String searchText)
            throws InterruptedException {
        WebElement panel = openMultiSelectPanel(multiSelectLocator);

        List<WebElement> filterInputs = panel
                .findElements(By.xpath(".//input[contains(@class,'p-multiselect-filter')]"));
        if (!filterInputs.isEmpty() && filterInputs.get(0).isDisplayed() && searchText != null
                && !searchText.isBlank()) {
            clearAndTypeFilter(filterInputs.get(0), searchText);
            System.out.println("Searching multiselect with value: '" + searchText + "'");
        }

        return wait.until(driver -> findFirstVisibleMultiSelectOption(panel, searchText));
    }

    private WebElement findMatchingMultiSelectOption(WebElement panel, String optionText) {
        String normalizedOptionText = optionText.trim().toLowerCase();
        List<WebElement> options = panel.findElements(By.xpath(
                ".//*[ (self::li or self::div)"
                        + " and contains(concat(' ', normalize-space(@class), ' '), ' p-multiselect-item ')"
                        + " and not(contains(concat(' ', normalize-space(@class), ' '), ' p-disabled ')) ]"));
        WebElement partialMatch = null;

        for (WebElement candidate : options) {
            try {
                if (!candidate.isDisplayed()) {
                    continue;
                }
            } catch (Exception ignored) {
                continue;
            }

            String candidateText = getOptionText(candidate).trim();
            String ariaLabel = getAttributeValue(candidate, "aria-label").trim();
            String normalizedCandidateText = candidateText.toLowerCase();
            String normalizedAriaLabel = ariaLabel.toLowerCase();

            if (normalizedCandidateText.equals(normalizedOptionText)
                    || normalizedAriaLabel.equals(normalizedOptionText)) {
                scrollToElement(candidate);
                return candidate;
            }

            if (partialMatch == null
                    && (normalizedCandidateText.contains(normalizedOptionText)
                            || normalizedAriaLabel.contains(normalizedOptionText))) {
                partialMatch = candidate;
            }
        }

        if (partialMatch != null) {
            scrollToElement(partialMatch);
        }

        return partialMatch;
    }

    private WebElement findFirstVisibleMultiSelectOption(WebElement panel, String searchText) {
        String normalizedSearch = searchText == null ? "" : searchText.trim().toLowerCase();
        List<WebElement> options = panel.findElements(By.xpath(
                ".//*[ (self::li or self::div)"
                        + " and contains(concat(' ', normalize-space(@class), ' '), ' p-multiselect-item ')"
                        + " and not(contains(concat(' ', normalize-space(@class), ' '), ' p-disabled ')) ]"));
        WebElement firstVisible = null;
        for (WebElement candidate : options) {
            if (!candidate.isDisplayed()) {
                continue;
            }

            if (firstVisible == null) {
                firstVisible = candidate;
            }

            String optionText = getOptionText(candidate).toLowerCase();
            String ariaLabel = getAttributeValue(candidate, "aria-label").toLowerCase();
            if (normalizedSearch.isBlank()
                    || optionText.contains(normalizedSearch)
                    || ariaLabel.contains(normalizedSearch)) {
                return candidate;
            }
        }
        return firstVisible;
    }

    private WebElement findFirstMatchingMultiSelectOption(WebElement panel, String... preferredOptions) {
        if (preferredOptions == null || preferredOptions.length == 0) {
            return null;
        }

        for (String preferredOption : preferredOptions) {
            if (preferredOption == null || preferredOption.isBlank()) {
                continue;
            }

            WebElement matchedOption = findMatchingMultiSelectOption(panel, preferredOption);
            if (matchedOption != null) {
                return matchedOption;
            }
        }

        return null;
    }

    private boolean isMultiSelectOptionSelected(WebElement option) {
        try {
            String ariaSelected = getAttributeValue(option, "aria-selected");
            if ("true".equalsIgnoreCase(ariaSelected)) {
                return true;
            }

            String optionClasses = getAttributeValue(option, "class").toLowerCase();
            if (optionClasses.contains("p-highlight") || optionClasses.contains("p-focus")) {
                // p-focus sometimes accompanies selection in certain PrimeNG templates
                // but we should be careful. Usually p-highlight is the key.
                if (optionClasses.contains("p-highlight")) return true;
            }

            // Check for any checked checkbox or highlighted box within the option
            List<WebElement> checkIndicators = option.findElements(By.xpath(
                    ".//*[contains(@class,'p-checkbox-box') and contains(@class,'p-highlight')]"
                            + " | .//*[@role='checkbox' and (@aria-checked='true' or @aria-checked='mixed')]"
                            + " | .//input[@type='checkbox' and (@checked or @aria-checked='true')]"
                            + " | .//*[contains(@class,'p-checkbox-icon') and (contains(@class,'pi-check') or contains(@class,'p-icon'))]"));
            for (WebElement indicator : checkIndicators) {
                try {
                    if (indicator.isDisplayed()) {
                        return true;
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    private boolean waitForMultiSelectOptionSelection(String optionText) {
        if (optionText == null || optionText.isBlank()) {
            return false;
        }

        try {
            return wait.until(driver -> {
                WebElement livePanel = getActiveMultiSelectPanel();
                if (livePanel == null) {
                    return false;
                }
                WebElement liveOption = findMatchingMultiSelectOption(livePanel, optionText);
                return liveOption != null && isMultiSelectOptionSelected(liveOption);
            });
        } catch (Exception e) {
            System.out.println("Multiselect option did not show selected state in open panel for '"
                    + optionText + "': " + e.getMessage());
            return false;
        }
    }

    private WebElement waitForActiveMultiSelectPanel() {
        return wait.until(driver -> {
            WebElement panel = getActiveMultiSelectPanel();
            if (panel != null) {
                return panel;
            }
            // Fallback: some PrimeNG versions render the live options directly in the listbox.
            List<WebElement> visibleListboxes = driver.findElements(By.xpath(
                    "//ul[@role='listbox' and @aria-multiselectable='true'"
                            + " and contains(@class,'p-multiselect-items')]"));
            for (int index = visibleListboxes.size() - 1; index >= 0; index--) {
                WebElement listbox = visibleListboxes.get(index);
                try {
                    if (!listbox.isDisplayed()) {
                        continue;
                    }
                    WebElement container = listbox.findElement(By.xpath(
                            "./ancestor::div[contains(@class,'p-multiselect-panel')"
                                    + " or contains(@class,'p-multiselect-overlay')"
                                    + " or contains(@class,'p-overlay')"
                                    + " or contains(@class,'p-overlay-content')][1]"));
                    if (container != null && container.isDisplayed()) {
                        return container;
                    }
                } catch (Exception ignored) {
                }
                return listbox;
            }
            return null;
        });
    }

    private WebElement openMultiSelectPanel(By multiSelectLocator) {
        WebElement multiSelect = waitForInteractableElement(multiSelectLocator);
        if (multiSelect == null) {
            safeClick(multiSelectLocator);
            return waitForActiveMultiSelectPanel();
        }

        if (!isMultiSelectExpanded(multiSelect)) {
            try {
                if (getActiveMultiSelectPanel() != null) {
                    closeMultiSelectPanel();
                }
            } catch (Exception ignored) {
            }
        }

        WebElement clickTarget = findMultiSelectOpenTarget(multiSelect);
        if (!isMultiSelectExpanded(multiSelect)) {
            doClickWeBElement(clickTarget != null ? clickTarget : multiSelect);
        }
        WebElement panel = waitForActiveMultiSelectPanel();
        try {
            Thread.sleep(350);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        return panel;
    }

    private WebElement openDropdownPanel(By dropdownLocator) {
        WebElement dropdown = waitForInteractableElement(dropdownLocator);
        WebElement clickTarget = findDropdownOpenTarget(dropdown);
        doClickWeBElement(clickTarget != null ? clickTarget : dropdown);
        WebElement panel = wait.until(driver -> getVisibleDropdownPanel());
        if (panel == null) {
            pressEscapeKey();
            doClickWeBElement(clickTarget != null ? clickTarget : dropdown);
            panel = wait.until(driver -> getVisibleDropdownPanel());
        }
        return panel;
    }

    private WebElement openDropdownPanel(By openDropdownLocator, By fallbackDropdownLocator) {
        By clickLocator = findVisibleLocator(openDropdownLocator, fallbackDropdownLocator);
        WebElement dropdown = waitForInteractableElement(clickLocator);
        WebElement clickTarget = findDropdownOpenTarget(dropdown);
        doClickWeBElement(clickTarget != null ? clickTarget : dropdown);
        WebElement panel = wait.until(driver -> getVisibleDropdownPanel());
        if (panel == null) {
            pressEscapeKey();
            doClickWeBElement(clickTarget != null ? clickTarget : dropdown);
            panel = wait.until(driver -> getVisibleDropdownPanel());
        }
        return panel;
    }

    private WebElement getVisibleDropdownPanel() {
        List<WebElement> panels = driver.findElements(activeDropdownPanel);
        for (int index = panels.size() - 1; index >= 0; index--) {
            WebElement panel = panels.get(index);
            try {
                if (panel.isDisplayed()) {
                    return panel;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private WebElement getActiveMultiSelectPanel() {
        List<WebElement> panels = driver.findElements(activeMultiSelectPanel);
        for (int index = panels.size() - 1; index >= 0; index--) {
            WebElement panel = panels.get(index);
            try {
                if (panel.isDisplayed()) {
                    return panel;
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private WebElement findMultiSelectOpenTarget(WebElement multiSelect) {
        try {
            List<WebElement> openTargets = multiSelect.findElements(By.xpath(
                    ".//div[contains(@class,'p-multiselect-trigger')]"
                            + " | .//div[contains(@class,'p-multiselect-label-container')]"
                            + " | .//div[contains(@class,'p-multiselect-label')]"));

            for (WebElement openTarget : openTargets) {
                try {
                    if (openTarget.isDisplayed()) {
                        return openTarget;
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }

        return multiSelect;
    }

    private WebElement findDropdownOpenTarget(WebElement dropdown) {
        if (dropdown == null) {
            return null;
        }

        try {
            String dropdownClass = getAttributeValue(dropdown, "class");
            if (dropdownClass != null && dropdownClass.contains("p-dropdown")) {
                return dropdown;
            }

            List<WebElement> openTargets = dropdown.findElements(By.xpath(
                    ".//div[contains(@class,'p-dropdown') and contains(@class,'p-component')]"
                            + " | .//*[contains(@class,'p-dropdown-trigger')]"
                            + " | .//*[contains(@class,'p-dropdown-label')]"));

            for (WebElement openTarget : openTargets) {
                try {
                    if (openTarget.isDisplayed()) {
                        return openTarget;
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }

        return dropdown;
    }

    private boolean isExcludedOption(String optionText, String... excludedOptions) {
        if (optionText == null || optionText.isBlank() || excludedOptions == null) {
            return false;
        }

        for (String excludedOption : excludedOptions) {
            if (excludedOption != null && optionText.trim().equalsIgnoreCase(excludedOption.trim())) {
                return true;
            }
        }
        return false;
    }

    private By findVisibleLocator(By primaryLocator, By fallbackLocator) {
        if (isVisible(primaryLocator)) {
            return primaryLocator;
        }
        return fallbackLocator;
    }

    private WebElement waitForInteractableElement(By locator) {
        return wait.until(driver -> {
            List<WebElement> elements = driver.findElements(locator);
            for (WebElement element : elements) {
                try {
                    if (!element.isDisplayed() || !element.isEnabled()) {
                        continue;
                    }

                    String ariaDisabled = element.getAttribute("aria-disabled");
                    if ("true".equalsIgnoreCase(ariaDisabled)) {
                        continue;
                    }

                    String elementClass = element.getAttribute("class");
                    if (elementClass != null && elementClass.contains("p-disabled")) {
                        continue;
                    }

                    return element;
                } catch (Exception ignored) {
                }
            }
            return null;
        });
    }

    private boolean isMultiSelectExpanded(WebElement multiSelect) {
        if (multiSelect == null) {
            return false;
        }

        try {
            String ariaExpanded = getAttributeValue(multiSelect, "aria-expanded");
            if ("true".equalsIgnoreCase(ariaExpanded)) {
                return true;
            }

            List<WebElement> expandableNodes = multiSelect.findElements(By.xpath(".//*[@aria-expanded]"));
            for (WebElement node : expandableNodes) {
                try {
                    if ("true".equalsIgnoreCase(node.getAttribute("aria-expanded"))) {
                        return true;
                    }
                } catch (Exception ignored) {
                }
            }
        } catch (Exception ignored) {
        }

        return false;
    }

    private void typeIntoMultiSelectFilterIfPresent(WebElement panel, String value) throws InterruptedException {
        if (panel == null || value == null || value.isBlank()) {
            return;
        }

        try {
            List<WebElement> filterInputs = panel.findElements(By.xpath(".//input[contains(@class,'p-multiselect-filter')]"));
            for (WebElement filterInput : filterInputs) {
                if (!filterInput.isDisplayed()) {
                    continue;
                }
                clearAndTypeFilter(filterInput, value);
                return;
            }
        } catch (Exception ignored) {
        }
    }

    private boolean isVisible(By locator) {
        if (locator == null) {
            return false;
        }

        try {
            List<WebElement> elements = driver.findElements(locator);
            for (WebElement element : elements) {
                if (element.isDisplayed()) {
                    return true;
                }
            }
        } catch (Exception ignored) {
        }

        return false;
    }

    private void clickElementWithFallback(WebElement option) {
        try {
            doClickWeBElement(option);
            return;
        } catch (Exception ignored) {
        }

        List<WebElement> childTargets = option.findElements(By.xpath(".//span | .//div"));
        for (WebElement childTarget : childTargets) {
            if (!childTarget.isDisplayed()) continue;
            try {
                doClickWeBElement(childTarget);
                return;
            } catch (Exception ignored) {
            }
        }

        try {
            new Actions(driver).moveToElement(option).click().perform();
            return;
        } catch (Exception ignored) {
        }

        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
    }

    private void clickMultiSelectOption(WebElement option) throws InterruptedException {
        scrollToElement(option);

        // Try clicking the checkbox box first, as it's the most reliable toggle for most PrimeNG versions
        try {
            List<WebElement> checkboxBoxes = option.findElements(By.xpath(
                    ".//*[@role='checkbox'] | .//*[contains(@class,'p-checkbox-box')]"));
            for (WebElement box : checkboxBoxes) {
                if (box.isDisplayed()) {
                    doClickWeBElement(box);
                    Thread.sleep(Constants.Waits.BRIEF);
                    if (isMultiSelectOptionSelected(option)) return;
                }
            }
        } catch (Exception ignored) {
        }

        // Fallback 1: Click the entire option element
        try {
            doClickWeBElement(option);
            Thread.sleep(Constants.Waits.BRIEF);
            if (isMultiSelectOptionSelected(option)) return;
        } catch (Exception ignored) {
        }

        // Fallback 2: JS Click
        try {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
            Thread.sleep(Constants.Waits.BRIEF);
        } catch (Exception ignored) {
        }
    }

    private void closeMultiSelectPanel() throws InterruptedException {
        // Prefer clicking outside/Tab to close; ESC can sometimes bubble and close parent sidebars.
        try {
            pressTabKey();
        } catch (Exception ignored) {
        }
        try {
            wait.until(driver -> isAllPanelsClosed(activeMultiSelectPanel));
            Thread.sleep(200);
            return;
        } catch (Exception ignored) {
        }

        pressEscapeKey();
        Thread.sleep(300);
        wait.until(driver -> isAllPanelsClosed(activeMultiSelectPanel));
    }

    private boolean isAllPanelsClosed(By panelLocator) {
        try {
            List<WebElement> panels = driver.findElements(panelLocator);
            for (WebElement panel : panels) {
                if (panel.isDisplayed()) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return true;
        }
    }

    private boolean isPanelClosed(WebElement panel) {
        try {
            return !panel.isDisplayed();
        } catch (Exception e) {
            return true;
        }
    }

    private String getOptionText(WebElement option) {
        String text = option.getText();
        if (text != null && !text.trim().isEmpty()) {
            return text.trim();
        }
        return getAttributeValue(option, "aria-label").trim();
    }

    private String getAttributeValue(WebElement element, String attribute) {
        String value = element.getAttribute(attribute);
        return value == null ? "" : value;
    }

    private String escapeXpathValue(String value) {
        if (!value.contains("'")) {
            return "'" + value + "'";
        }
        if (!value.contains("\"")) {
            return "\"" + value + "\"";
        }

        StringBuilder xpathValue = new StringBuilder("concat(");
        String[] parts = value.split("'");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                xpathValue.append(", \"'\", ");
            }
            xpathValue.append("'").append(parts[i]).append("'");
        }
        xpathValue.append(")");
        return xpathValue.toString();
    }
}

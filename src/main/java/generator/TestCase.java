package generator;

/**
 * Represents a single test step in the framework.
 * Each TestCase object encapsulates:
 * - action: The operation to perform (e.g., "click", "type", "verify").
 * - element: The target UI element for the action (e.g., a button or input field).
 * - value: The data associated with the action (e.g., text to type or expected value).
 */
public class TestCase {
    // The operation to perform in this test step
    private String action;
    // The target UI element for the action
    private String element;
    // The data or value associated with the action
    private String value;
    private String context;


    /**
     * Constructs a TestCase with the specified action, element, and value.
     * @param action the operation to perform
     * @param element the target UI element
     * @param value the data or value for the action
     */
    public TestCase(String action, String element, String value) {
        this.action = action;
        this.element = element;
        this.value = value;
    }

    public TestCase(String action, String element, String value, String context) {
        this.action = action;
        this.element = element;
        this.value = value;
        this.context = context;
    }

    // Returns the action for this test case
    public String getAction() {
        return action;
    }

    // Returns the element for this test case
    public String getElement() {
        return element;
    }

    // Returns the value for this test case
    public String getValue() {
        return value;
    }

    // Sets the action for this test case
    public void setAction(String action) {
        this.action = action;
    }

    // Sets the element for this test case
    public void setElement(String element) {
        this.element = element;
    }

    // Sets the value for this test case
    public void setValue(String value) {
        this.value = value;
    }

    public String getContext() {
        return context;
    }

    public void setContext(String context) {
        this.context = context;
    }
    /**
     * Returns a string representation of the TestCase for debugging or logging.
     */
    @Override
    public String toString() {
        return STR."TestCase{action='\{action}', element='\{element}', value='\{value}'\{context != null ? STR.", context='\{context}'" : ""}}";
    }

}
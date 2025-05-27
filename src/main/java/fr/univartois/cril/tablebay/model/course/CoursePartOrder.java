package fr.univartois.cril.tablebay.model.course;

public enum CoursePartOrder {
    // -1 means that no order are specified
    NONE(-1),
    
    FIRST(1),
    
    SECOND(2),
    
    THIRD(3);
    
    private final int value;
    
    CoursePartOrder(int value) {
        this.value = value;
    }
    
    public int getValue() {
        return value;
    }
    
    /**
     * Returns the CoursePartOrder constant that corresponds to the given integer value.
     * Searches through all enum values to find a match based on the value returned by getValue().
     *
     * @param value the integer value to match against the enum constants
     * @return the CoursePartOrder enum constant with the matching value, or NONE if no match is found
    */
    public static CoursePartOrder fromValue(int value) {
        for (CoursePartOrder order : CoursePartOrder.values()) {
            if (order.getValue() == value) {
                return order;
            }
        }
        return NONE;
    }
} 
    


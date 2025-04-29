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
     * Obtient l'ordre à partir de sa valeur entière.
     * 
     * @param value La valeur entière de l'ordre (-1, 1, 2 ou 3)
     * @return L'énumération correspondante ou NONE si aucune correspondance n'est trouvée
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
    


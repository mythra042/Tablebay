package fr.univartois.cril.tablebay.dto;

public class PromotionGroupDTO {
    private String baseName;
    private int nbTd;
    private int nbTpPerTd;

    public String getBaseName() {
        return baseName;
    }

    public void setBaseName(String baseName) {
        this.baseName = baseName;
    }

    public int getNbTd() {
        return nbTd;
    }

    public void setNbTd(int nbTd) {
        this.nbTd = nbTd;
    }

    public int getNbTpPerTd() {
        return nbTpPerTd;
    }

    public void setNbTpPerTd(int nbTpPerTd) {
        this.nbTpPerTd = nbTpPerTd;
    }
}

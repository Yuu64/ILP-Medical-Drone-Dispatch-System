package uk.ac.ed.acp.cw2.model;

public class Query {
    private String attribute;
    private String operator;
    private String value;

    public Query(String capacity, String operator, String value) {
        this.attribute = capacity;
        this.operator = operator;
        this.value = value;
    }


    public String getAttribute() {return attribute;}
    public void setAttribute(String attribute) {this.attribute = attribute;}

    public String getOperator() {return operator;}
    public void setOperator(String operator) {this.operator = operator;}

    public String getValue() {return value;}
    public void setValue(String value) {this.value = value;}
}

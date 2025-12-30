package hibernate;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

@Entity
@Table(name = "shipping_details")

public class ShippingDetails implements Serializable{
    
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    
    private int id;
    
    @Column(name = "first_name" , nullable = false , length = 50)
    private String first_name;
    
    @Column(name = "last_name" , nullable = false , length = 50)
    private String last_name;
    
    @Column(name = "mobile" , length = 10)
    private String mobile;
    
    @Column(name = "line_1" , nullable = false , length = 50)
    private String line_1;
    
    @Column(name = "line_2" , nullable = false , length = 50)
    private String line_2;
    
    @ManyToOne
    @JoinColumn(name = "city_id")
    private City city;
    
    @Column(name = "postalcode" , nullable = false , length = 10)
    private String postalcode;
    
    @ManyToOne
    @JoinColumn(name = "order_id")
    private Orders orders;
    
    @Column(name = "total" , nullable = false)
    private double total;
    
    @Column(name = "shipping_cost" , nullable = false)
    private double shipping_cost;
    
     @Column(name = "gross_amount" , nullable = false)
    private double gross_amount;

    public ShippingDetails() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFirst_name() {
        return first_name;
    }

    public void setFirst_name(String first_name) {
        this.first_name = first_name;
    }

    public String getLast_name() {
        return last_name;
    }

    public void setLast_name(String last_name) {
        this.last_name = last_name;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getLine_1() {
        return line_1;
    }

    public void setLine_1(String line_1) {
        this.line_1 = line_1;
    }

    public String getLine_2() {
        return line_2;
    }

    public void setLine_2(String line_2) {
        this.line_2 = line_2;
    }

    public City getCity() {
        return city;
    }

    public void setCity(City city) {
        this.city = city;
    }

    public String getPostalcode() {
        return postalcode;
    }

    public void setPostalcode(String postalcode) {
        this.postalcode = postalcode;
    }

    public Orders getOrders() {
        return orders;
    }

    public void setOrders(Orders orders) {
        this.orders = orders;
    }

    public double getTotal() {
        return total;
    }

    public double getShipping_cost() {
        return shipping_cost;
    }

    public double getGross_amount() {
        return gross_amount;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public void setShipping_cost(double shipping_cost) {
        this.shipping_cost = shipping_cost;
    }

    public void setGross_amount(double gross_amount) {
        this.gross_amount = gross_amount;
    }
    
    
    
}

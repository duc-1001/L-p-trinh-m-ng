package hYGH5oDW;

import java.io.Serializable;

public class Employee implements Serializable {
    private static final long serialVersionUID = 20261107L;
    private String id, name, hireDate;
    private double salary;

    public Employee(String id, String name, double salary, String hireDate) {
        this.id = id;
        this.name = name;
        this.salary = salary;
        this.hireDate = hireDate;
    }

    public String getHireDate() {
        return hireDate;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getSalary() {
        return salary;
    }

    public static long getSerialversionuid() {
        return serialVersionUID;
    }

    public void setHireDate(String hireDate) {
        this.hireDate = hireDate;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    @Override
    public String toString() {
        return "Employee [id=" + id + ", name=" + name + ", salary=" + salary + ", hireDate=" + hireDate + "]";
    }
}

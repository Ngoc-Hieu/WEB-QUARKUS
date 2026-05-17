package quarkus.haui.dto;

public class AccountStatsDto {
    private Integer employeeId;
    private String employeeName;
    private String position;
    private Long totalInvoices;
    private Long totalSales;
    private Double totalRevenue;

    public AccountStatsDto(Integer employeeId, String employeeName, String position,
            Long totalInvoices, Long totalSales, Double totalRevenue) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.position = position;
        this.totalInvoices = totalInvoices;
        this.totalSales = totalSales;
        this.totalRevenue = totalRevenue;
    }

    public Integer getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Integer employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public Long getTotalInvoices() {
        return totalInvoices;
    }

    public void setTotalInvoices(Long totalInvoices) {
        this.totalInvoices = totalInvoices;
    }

    public Long getTotalSales() {
        return totalSales;
    }

    public void setTotalSales(Long totalSales) {
        this.totalSales = totalSales;
    }

    public Double getTotalRevenue() {
        return totalRevenue;
    }

    public void setTotalRevenue(Double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
}

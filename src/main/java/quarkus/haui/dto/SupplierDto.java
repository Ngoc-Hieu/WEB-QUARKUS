package quarkus.haui.dto;

import org.jboss.resteasy.reactive.RestForm;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import jakarta.ws.rs.FormParam;

public class SupplierDto {

    @FormParam("supplierName")
    @NotBlank(message = "Tên nhà cung cấp không được để trống")
    @Size(max = 255, message = "Tên nhà cung cấp không được vượt quá 255 ký tự")
    private String supplierName;

    @FormParam("address")
    @NotBlank(message = "Địa chỉ không được để trống")
    @Size(max = 255, message = "Địa chỉ không được vượt quá 255 ký tự")
    private String address;

    @FormParam("phone")
    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^(0|\\+84)[0-9]{9}$", message = "Số điện thoại không hợp lệ (phải bắt đầu bằng 0 hoặc +84 và có 10 chữ số)")
    private String phone;

    @FormParam("email")
    @Email(message = "Email không đúng định dạng")
    private String email;

    @FormParam("contactPerson")
    @Size(max = 255, message = "Tên người liên hệ không được vượt quá 255 ký tự")
    private String contactPerson;

    @FormParam("status")
    private boolean status;

    

    public SupplierDto(
            @NotBlank(message = "Tên nhà cung cấp không được để trống") @Size(max = 255, message = "Tên nhà cung cấp không được vượt quá 255 ký tự") String supplierName,
            @NotBlank(message = "Địa chỉ không được để trống") @Size(max = 255, message = "Địa chỉ không được vượt quá 255 ký tự") String address,
            @NotBlank(message = "Số điện thoại không được để trống") @Pattern(regexp = "^(0|\\+84)[0-9]{9}$", message = "Số điện thoại không hợp lệ (phải bắt đầu bằng 0 hoặc +84 và có 10 chữ số)") String phone,
            @Email(message = "Email không đúng định dạng") String email,
            @Size(max = 255, message = "Tên người liên hệ không được vượt quá 255 ký tự") String contactPerson,
            boolean status) {
        this.supplierName = supplierName;
        this.address = address;
        this.phone = phone;
        this.email = email;
        this.contactPerson = contactPerson;
        this.status = status;
    }

    public SupplierDto() {
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }
}
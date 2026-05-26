package dto;

public class Address {
    private String peiceName;
    private String phone;
    private String province;
    private String district;
    private String detailAddress;

    public String getPeiceName() {
        return peiceName;
    }

    public void setPeiceName(String peiceName) {
        this.peiceName = peiceName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getDetailAddress() {
        return detailAddress;
    }

    public void setDetailAddress(String detailAddress) {
        this.detailAddress = detailAddress;
    }
}
